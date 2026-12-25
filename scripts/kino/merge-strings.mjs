#!/usr/bin/env node
import { execFileSync } from "node:child_process";
import { writeFileSync } from "node:fs";
import { pathToFileURL } from "node:url";

import { STRING_FILES, rebrandXml } from "./rebrand.mjs";

const ENTRY = /^[ \t]*<(string|plurals|string-array)\b[^>]*\bname="([^"]+)"[^>]*?(?:\/>|>[\s\S]*?<\/\1>)/gm;

export function parseEntries(xml) {
  const entries = new Map();
  for (const match of xml.matchAll(ENTRY)) entries.set(match[2], match[0]);
  return entries;
}

function normalise(entry) {
  return entry === undefined ? undefined : rebrandXml(entry.trim()).output.replace(/\r\n/g, "\n");
}

export function mergeStrings(base, ours, theirs) {
  const baseEntries = parseEntries(base);
  const ourEntries = parseEntries(ours);
  const theirEntries = parseEntries(theirs);
  const added = [];
  const kept = [];
  const review = [];
  let output = theirs;

  for (const [name, ourEntry] of ourEntries) {
    const baseText = normalise(baseEntries.get(name));
    const ourText = normalise(ourEntry);
    const theirText = normalise(theirEntries.get(name));
    if (ourText === baseText || ourText === theirText) continue;
    if (theirText === undefined) {
      if (baseText === undefined) added.push(name);
      else review.push({ name, reason: "upstream removed it", ours: ourText });
      continue;
    }
    if (theirText === baseText) {
      kept.push(name);
      output = output.replace(theirEntries.get(name), () => ourEntry);
    } else {
      review.push({ name, reason: "both sides changed it", ours: ourText, theirs: theirText });
    }
  }

  const removed = [];
  for (const [name, entry] of theirEntries) {
    if (!baseEntries.has(name) || ourEntries.has(name)) continue;
    removed.push(name);
    output = output.replace(new RegExp(`${entry.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}\\r?\\n?`), "");
  }

  if (added.length > 0) {
    const newline = output.includes("\r\n") ? "\r\n" : "\n";
    const block = added.map((name) => ourEntries.get(name) + newline).join("");
    const end = output.lastIndexOf("</resources>");
    if (end < 0) throw new Error("missing </resources>");
    const head = output.slice(0, end);
    output = head + (head.endsWith("\n") ? "" : newline) + block + output.slice(end);
  }

  return { output: rebrandXml(output).output, added, kept, removed, review };
}

function git(args) {
  return execFileSync("git", args, { encoding: "utf8", maxBuffer: 1 << 28 });
}

function stage(number, file) {
  try {
    return execFileSync("git", ["show", `:${number}:${file}`], {
      encoding: "utf8",
      maxBuffer: 1 << 28,
      stdio: ["ignore", "pipe", "ignore"],
    });
  } catch {
    return "<resources>\n</resources>\n";
  }
}

function main() {
  const files = [...new Set(git(["diff", "--name-only", "--diff-filter=U", "-z"]).split("\0"))].filter((file) =>
    STRING_FILES.test(file),
  );
  for (const file of files) {
    const result = mergeStrings(stage(1, file), stage(2, file), stage(3, file));
    writeFileSync(file, result.output);
    console.log(
      `${file}: added ${result.added.length}, kept ${result.kept.length}, removed ${result.removed.length}, review ${result.review.length}`,
    );
    for (const item of result.review) {
      console.log(`  ${item.name}: ${item.reason}, upstream was taken`);
      console.log(`    kino: ${item.ours}`);
      if (item.theirs) console.log(`    upstream: ${item.theirs}`);
    }
  }
  console.log(`merged ${files.length} string files`);
}

if (import.meta.url === pathToFileURL(process.argv[1] ?? "").href) main();
