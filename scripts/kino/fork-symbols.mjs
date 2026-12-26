#!/usr/bin/env node
import { execFileSync, spawnSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { basename } from "node:path";
import { pathToFileURL } from "node:url";

const BUFFER = 1 << 29;
const SOURCES = ["composeApp/src", "androidApp/src"];
const DECLARATION =
  /^(?:@[^\n]*\n)*(?:(?:internal|private|public|actual|expect|suspend|data|const|sealed|enum|abstract|open|inline|override|lateinit)\s+)*(?:fun|val|var|class|object|interface)\s+(?:<[^>]*>\s*)?(?:[\w<>?.]+\.)?(\w{5,})/gm;

export function declaredSymbols(source) {
  return new Set([...source.matchAll(DECLARATION)].map((match) => match[1]));
}

export function usageIndex(tree) {
  const index = new Map();
  for (const [file, source] of tree) {
    const body = source.replace(/^import .*$/gm, "");
    for (const word of new Set(body.match(/\b[A-Za-z_]\w{4,}\b/g) ?? [])) {
      if (!index.has(word)) index.set(word, new Set());
      index.get(word).add(file);
    }
  }
  return index;
}

export function lostSymbols(before, after, upstream) {
  const upstreamSymbols = new Set();
  for (const source of upstream.values()) {
    for (const symbol of declaredSymbols(source)) upstreamSymbols.add(symbol);
  }
  const usedBefore = usageIndex(before);
  const usedAfter = usageIndex(after);
  const lost = [];
  for (const [file, source] of before) {
    for (const symbol of declaredSymbols(source)) {
      if (upstreamSymbols.has(symbol)) continue;
      const callers = [...(usedBefore.get(symbol) ?? [])].filter((user) => user !== file);
      const remaining = [...(usedAfter.get(symbol) ?? [])].filter((user) => user !== file);
      if (callers.length > 0 && remaining.length === 0) lost.push({ symbol, file, callers });
    }
  }
  return lost;
}

const isSource = (file) => file.endsWith(".kt") && !/Test[/A-Z.]|Test\/|test\//.test(file);

function git(...args) {
  return execFileSync("git", args, { encoding: "utf8", maxBuffer: BUFFER });
}

function treeAt(ref) {
  const files = git("ls-tree", "-r", "--name-only", ref, ...SOURCES).split("\n").filter(isSource);
  const input = files.map((file) => `${ref}:${file}\n`).join("");
  const { stdout } = spawnSync("git", ["cat-file", "--batch"], { input, maxBuffer: BUFFER });
  const tree = new Map();
  let offset = 0;
  for (const file of files) {
    const end = stdout.indexOf(10, offset);
    const size = Number(stdout.toString("utf8", offset, end).split(" ")[2]);
    tree.set(file, stdout.toString("utf8", end + 1, end + 1 + size));
    offset = end + size + 2;
  }
  return tree;
}

function workingTree() {
  const files = git("ls-files", "-co", "--exclude-standard", ...SOURCES).split("\n").filter(isSource);
  return new Map(
    files.flatMap((file) => {
      try {
        return [[file, readFileSync(file, "utf8")]];
      } catch {
        return [];
      }
    }),
  );
}

function main() {
  const [before, upstream] = process.argv.slice(2);
  if (!before || !upstream) {
    console.error("usage: fork-symbols.mjs <ref before the sync> <merged upstream ref>");
    process.exit(2);
  }
  const base = git("merge-base", before, upstream).trim();
  const removedUpstream = new Set();
  for (const source of treeAt(base).values()) {
    for (const symbol of declaredSymbols(source)) removedUpstream.add(symbol);
  }
  const lost = lostSymbols(treeAt(before), workingTree(), treeAt(upstream));
  const ours = lost.filter(({ symbol }) => !removedUpstream.has(symbol));
  for (const { symbol, file, callers } of ours) {
    console.log(`${symbol} (${file}) was used by ${callers.map((caller) => basename(caller)).join(", ")}`);
  }
  console.log(`${ours.length} Kino symbols lost every caller, ${lost.length - ours.length} removed by upstream`);
  if (ours.length > 0) process.exit(1);
}

if (import.meta.url === pathToFileURL(process.argv[1] ?? "").href) main();
