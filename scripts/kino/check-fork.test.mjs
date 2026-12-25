import assert from "node:assert/strict";
import { test } from "node:test";

import { absentProblems, actualProblems, featureProblems, identityProblems } from "./check-fork.mjs";

const files = (entries) => new Map(Object.entries(entries));

test("identity rules report missing files, lost text and upstream text", () => {
  const rules = [
    { what: "Id", file: "a", has: ["kino"], lacks: ["nuvio"] },
    { what: "Gone", file: "b", has: ["kino"] },
  ];
  assert.deepEqual(
    identityProblems(rules, (file) => (file === "a" ? "id = nuvio" : undefined)),
    ["Id: a lost kino", "Id: a contains nuvio", "Gone: b is missing"],
  );
  assert.deepEqual(identityProblems([rules[0]], () => "id = kino"), []);
});

test("removed dependencies are reported when they return", () => {
  const rules = [{ what: "Sentry", pattern: "io\\.sentry" }];
  assert.deepEqual(absentProblems(rules, files({ "a.kt": "import io.sentry.Sentry" })), [
    "Sentry is back in a.kt",
  ]);
});

test("a feature needs its declaration and its call site", () => {
  const features = [{ feature: "Rail", symbol: "KinoRail", usedIn: "Tabs.kt" }];
  const rail = { "src/commonMain/Rail.kt": "fun KinoRail() {}" };
  assert.deepEqual(featureProblems(features, files({})), ["Rail: KinoRail is gone"]);
  assert.deepEqual(
    featureProblems(features, files({ ...rail, "src/commonMain/Tabs.kt": "import a.KinoRail\n" })),
    ["Rail: KinoRail is only in src/commonMain/Rail.kt"],
  );
  assert.deepEqual(
    featureProblems(features, files({ ...rail, "src/commonMain/Other.kt": "KinoRail()" })),
    ["Rail: Tabs.kt no longer uses KinoRail"],
  );
  assert.deepEqual(
    featureProblems(features, files({ ...rail, "src/commonMain/Tabs.kt": "KinoRail()" })),
    [],
  );
});

test("test sources do not count as call sites", () => {
  const sources = files({
    "src/commonMain/Rail.kt": "fun KinoRail() {}",
    "src/commonTest/RailTest.kt": "KinoRail()",
  });
  assert.equal(featureProblems([{ feature: "Rail", symbol: "KinoRail" }], sources).length, 1);
});

test("finds missing and stale actuals", () => {
  const sources = files({
    "composeApp/src/commonMain/a.kt": "package app\ninternal expect fun one(): Int\nexpect object Two\n",
    "composeApp/src/desktopMain/a.kt": "package app\ninternal actual fun one(): Int = 1\nactual object Three {}\n",
  });
  assert.deepEqual(actualProblems(sources, { desktop: ["desktopMain"] }), [
    "desktop: no actual for app.Two",
    "desktop: composeApp/src/desktopMain/a.kt has an actual app.Three nobody expects",
  ]);
});
