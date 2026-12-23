# `bake/`

Module rules: [`oracle-assay/AGENTS.md`](../../../../../../../AGENTS.md).

## The verdict ledger (`bake/`)

`just assay-bake` writes one sorted line per card — read-whole, or the decline that stopped it — to
`game-server/src/main/resources/coverage/assay-verdicts.json`. It is the one place this module
*does* bake a snapshot, and the exception is principled rather than convenient: it answers a
question for a machine that cannot run the grammar. The production `game-server` is a bare JRE with
no `~/.cache/scryfall`, so the Set Completion view's "Assay already reads this card" badge has no
live path to an answer, exactly as the coverage denominator has none and is baked by
`scripts/gen-set-totals`. **This does not weaken the explorer's rule.** The explorer must stay live
because its value is re-measuring an edited rule; the ledger is read by a server that has no grammar
on hand at all.

Three things to preserve when touching it:

- **It is also the regression ledger this file has been asking for.** "Regressions need a diff, not a
  total" describes exactly this artifact — one sorted line per card, re-blessed deliberately like the
  card goldens — so a re-bake's `git diff` *is* the list of cards whose reading changed. That is why
  `write` frames the JSON by hand instead of using `prettyPrint` (which would spread each card over
  five lines and destroy the property), and why the bake is **not** wired into the build: an
  auto-regenerated ledger erases the only signal that made it worth committing. A stale one degrades
  into an out-of-date badge, which is the cheaper failure.
- **It answers with `CardCompiler`, not with line verdicts.** "Could this be implemented using Assay"
  is that object's exact question, and it is stricter than the line verdicts: a card whose every line
  round-trips can still fail on a `*` power, a second face, or `CardValidator`. The explorer's
  "cards fully covered" is therefore legitimately a little higher than the ledger's `whole`, and the
  two are not meant to match.
- **A bulk run is the first thing that hands the compiler every card, so it finds what nothing else
  does.** The first bake crashed on a negative printed power — `CreatureStats` enforces a
  non-negative base with `require`, and `CardCompiler` handed it `-1`. Both halves of the fix are the
  module's own rules applied: negative P/T is now a `HEADER` decline naming the value (an SDK finding
  reported like every other one), and constructing the definition is guarded so any *other* model
  invariant becomes an `INVALID_CARD` decline. A compiler that throws breaks "declining is success"
  for every caller — including the Scenario Builder's paste box, which would have answered a 500.
