import assert from "node:assert/strict";
import test from "node:test";

import { mergeStrings } from "./merge-strings.mjs";

const xml = (entries) =>
  `<resources>\n${Object.entries(entries)
    .map(([name, text]) => `    <string name="${name}">${text}</string>\n`)
    .join("")}</resources>\n`;

test("takes upstream edits and new upstream strings", () => {
  const result = mergeStrings(xml({ a: "One" }), xml({ a: "One" }), xml({ a: "Uno", b: "New" }));
  assert.equal(result.output, xml({ a: "Uno", b: "New" }));
  assert.deepEqual(result.review, []);
});

test("keeps Kino additions and Kino edits upstream did not touch", () => {
  const result = mergeStrings(xml({ a: "White" }), xml({ a: "Kino", mine: "Mine" }), xml({ a: "White", b: "New" }));
  assert.equal(result.output, xml({ a: "Kino", b: "New", mine: "Mine" }));
  assert.deepEqual(result.added, ["mine"]);
  assert.deepEqual(result.kept, ["a"]);
});

test("a rebranded value is not a Kino edit", () => {
  const result = mergeStrings(xml({ a: "Nuvio" }), xml({ a: "Kino" }), xml({ a: "Nuvio app" }));
  assert.equal(result.output, xml({ a: "Kino app" }));
  assert.deepEqual(result.review, []);
});

test("keeps strings Kino removed out of the result", () => {
  const result = mergeStrings(xml({ a: "A", gone: "G" }), xml({ a: "A" }), xml({ a: "A", gone: "G" }));
  assert.equal(result.output, xml({ a: "A" }));
  assert.deepEqual(result.removed, ["gone"]);
});

test("reports a string both sides changed", () => {
  const result = mergeStrings(xml({ a: "A" }), xml({ a: "B" }), xml({ a: "C" }));
  assert.equal(result.output, xml({ a: "C" }));
  assert.deepEqual(
    result.review.map((item) => item.name),
    ["a"],
  );
});
