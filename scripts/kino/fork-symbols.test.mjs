import assert from "node:assert/strict";
import { test } from "node:test";

import { declaredSymbols, lostSymbols } from "./fork-symbols.mjs";

const files = (entries) => new Map(Object.entries(entries));

test("finds functions, extension functions and types", () => {
  const symbols = declaredSymbols(
    "internal fun PlayerRuntime.openPanel() {}\nprivate data class PanelState(val id: Int)\n@Composable\nfun PanelView() {}\n",
  );
  assert.deepEqual([...symbols], ["openPanel", "PanelState", "PanelView"]);
});

test("reports a Kino symbol whose last caller disappeared", () => {
  const before = files({ "a.kt": "fun kinoPanel() {}\n", "b.kt": "fun screen() { kinoPanel() }\n" });
  const after = files({ "a.kt": "fun kinoPanel() {}\n", "b.kt": "import a.kinoPanel\nfun screen() {}\n" });
  assert.deepEqual(lostSymbols(before, after, files({})), [
    { symbol: "kinoPanel", file: "a.kt", callers: ["b.kt"] },
  ]);
});

test("accepts moved callers and symbols upstream owns", () => {
  const before = files({ "a.kt": "fun kinoPanel() {}\nfun shared() {}\n", "b.kt": "kinoPanel(); shared()" });
  const after = files({ "a.kt": "fun kinoPanel() {}\nfun shared() {}\n", "c.kt": "kinoPanel()" });
  assert.deepEqual(lostSymbols(before, after, files({ "a.kt": "fun shared() {}" })), []);
});
