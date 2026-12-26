#!/usr/bin/env node
import { execFileSync } from "node:child_process";
import { existsSync, readFileSync } from "node:fs";
import { pathToFileURL } from "node:url";

const MANIFEST = new URL("./fork-manifest.json", import.meta.url);
const CODE = /\.(kt|kts|toml|swift|xml|plist|pbxproj)$/;
const TEST_SOURCE = /src\/\w*[tT]est\//;
const DECLARATION =
  /^(?:(?:internal|private|public|suspend|inline|open|abstract|data|enum|sealed|value)\s+)*(expect|actual)\s+(?:(?:internal|suspend|inline|open|abstract|data|enum|sealed|value|const)\s+)*(?:fun|val|var|class|object|interface|typealias)\s+(?:<[^>]*>\s*)?(?:[\w<>?.]+\.)?(\w+)/gm;

const TARGETS = {
  desktop: ["desktopMain", "jvmSharedMain"],
  "android full": ["androidMain", "jvmSharedMain", "androidFull", "fullCommonMain"],
  "android playstore": ["androidMain", "jvmSharedMain", "androidPlaystore"],
  "ios full": ["iosMain", "iosFull", "fullCommonMain"],
  "ios app store": ["iosMain", "iosAppStore"],
};

const contains = (source, symbol) => new RegExp(`\\b${symbol}\\b`).test(source);

export function identityProblems(rules, read) {
  return rules.flatMap(({ what, file, has = [], lacks = [] }) => {
    const source = read(file);
    if (source === undefined) return [`${what}: ${file} is missing`];
    return [
      ...has.filter((text) => !source.includes(text)).map((text) => `${what}: ${file} lost ${text}`),
      ...lacks.filter((text) => source.includes(text)).map((text) => `${what}: ${file} contains ${text}`),
    ];
  });
}

export function absentProblems(rules, sources) {
  return rules.flatMap(({ what, pattern }) =>
    [...sources]
      .filter(([, source]) => new RegExp(pattern).test(source))
      .map(([file]) => `${what} is back in ${file}`),
  );
}

export function featureProblems(features, sources) {
  const kotlin = [...sources].filter(([file]) => file.endsWith(".kt") && !TEST_SOURCE.test(file));
  return features.flatMap(({ feature, symbol, usedIn }) => {
    const users = kotlin.filter(([, source]) => contains(source.replace(/^import .*$/gm, ""), symbol));
    if (users.length === 0) return [`${feature}: ${symbol} is gone`];
    if (users.length === 1) return [`${feature}: ${symbol} is only in ${users[0][0]}`];
    if (usedIn && !users.some(([file]) => file.endsWith(`/${usedIn}`))) {
      return [`${feature}: ${usedIn} no longer uses ${symbol}`];
    }
    return [];
  });
}

function declarations(sources, sourceSets, kind) {
  const found = new Map();
  for (const [file, source] of sources) {
    if (!sourceSets.some((set) => file.startsWith(`composeApp/src/${set}/`))) continue;
    const packageName = source.match(/^package (\S+)/m)?.[1] ?? "";
    for (const match of source.matchAll(DECLARATION)) {
      if (match[1] === kind) found.set(`${packageName}.${match[2]}`, file);
    }
  }
  return found;
}

export function actualProblems(sources, targets = TARGETS) {
  const expected = declarations(sources, ["commonMain"], "expect");
  return Object.entries(targets).flatMap(([target, sourceSets]) => {
    const actual = declarations(sources, sourceSets, "actual");
    return [
      ...[...expected.keys()].filter((name) => !actual.has(name)).map((name) => `${target}: no actual for ${name}`),
      ...[...actual].filter(([name]) => !expected.has(name)).map(([name, file]) => `${target}: ${file} has an actual ${name} nobody expects`),
    ];
  });
}

export function accountStorageProblems(sources) {
  const storage = (platform, file) =>
    sources.get(`composeApp/src/${platform}/kotlin/com/nuvio/app/core/storage/${file}.kt`) ?? "";
  const shared = storage("jvmSharedMain", "AccountPreferences");
  const problems = [];
  for (const platform of ["desktop", "android"]) {
    const sourceSet = `${platform}Main`;
    const cleaner = storage(sourceSet, `PlatformLocalAccountDataCleaner.${platform}`);
    const wiped = cleaner.includes("accountPreferenceNames") ? shared + cleaner : cleaner;
    const calls = platform === "desktop" ? /DesktopPreferences\.\w+\(\s*("[^"]+"|\w+)/g : /getSharedPreferences\(\s*("[^"]+"|\w+)/g;
    for (const [file, source] of sources) {
      if (!file.startsWith(`composeApp/src/${sourceSet}/`) || !source.includes("ProfileScopedKey.of(")) continue;
      const names = new Map([...source.matchAll(/const val (\w+)\s*=\s*("[^"]+")/g)].map(([, key, value]) => [key, value]));
      const args = new Set([...source.matchAll(calls)].map(([, arg]) => arg));
      for (const arg of args) {
        const name = names.get(arg) ?? (arg.startsWith('"') ? arg : null);
        if (name && !wiped.includes(name)) problems.push(`${file}: sign-out does not clear ${name}`);
      }
    }
  }
  return problems;
}

function trackedSources() {
  const files = execFileSync("git", ["ls-files", "-co", "--exclude-standard", "-z"], {
    encoding: "utf8",
    maxBuffer: 1 << 28,
  }).split("\0");
  return new Map(
    files
      .filter((file) => CODE.test(file) && !file.startsWith("MPVKit/") && existsSync(file))
      .map((file) => [file, readFileSync(file, "utf8")]),
  );
}

function main() {
  const manifest = JSON.parse(readFileSync(MANIFEST, "utf8"));
  const sources = trackedSources();
  const read = (file) => (existsSync(file) ? readFileSync(file, "utf8") : undefined);
  const groups = {
    identity: identityProblems(manifest.identity, read),
    absent: absentProblems(manifest.absent, sources),
    features: featureProblems(manifest.features, sources),
    actuals: actualProblems(sources),
    storage: accountStorageProblems(sources),
  };
  for (const [group, problems] of Object.entries(groups)) {
    console.log(`${group}: ${problems.length === 0 ? "ok" : `${problems.length} problems`}`);
    for (const problem of problems) console.log(`  ${problem}`);
  }
  if (Object.values(groups).some((problems) => problems.length > 0)) process.exit(1);
}

if (import.meta.url === pathToFileURL(process.argv[1] ?? "").href) main();
