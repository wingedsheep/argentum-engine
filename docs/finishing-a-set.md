# Finishing a set

The unit that takes a set to 100% — `just card-status --set <CODE>` shows every card implemented — also
finishes it, **in the same PR**. Don't open the batch and leave the finish for later: the moment a set
reads 100%, `SetCoverageServiceTest` ("a set that reaches 100% is no longer flagged incomplete") fails
until `override val incomplete = true` is dropped, and dropping it turns on every check below that is
keyed on a *fully playable* set (sealed-supported and not `incomplete`).

This applies to every loop and skill that adds cards — `set-loop`, `card-loop`, `commander-loop`,
`assay-ready-sweep`, `add-card` — and to every set the unit touches, not just the one it targets: a
reprint's canonical or a `Printing` row can finish some other set too. Before gating, run
`just card-status --set <CODE>` for each set the diff adds cards or rows to.

If a set is already at 100% with the finish missing (an older PR left it), the finish is its own unit,
titled `Finish <set name>: archetypes + draftable`.

## Checklist

**Every set**

1. Drop `override val incomplete = true` from the set's `MtgSet` object. *(Guarded by
   `SetCoverageServiceTest`.)*
2. In a loop PR, run `just sdk-tail` and put its per-family table in the body, with the number of
   `[added]` lines the loop wrote to `mtg-sdk/src/test/resources/sdk-surface-baseline.txt`. More than
   about one net new SDK type per loop PR is a review flag; name any fossil candidate the loop's own
   types created.
3. Announce it in the What's new feed, unless it's already there: a `kind: 'set'` entry at the top of
   `web-client/src/components/whatsNew/announcements.ts` — `id: 'set-<code>'`, `setCode`, today's date,
   title `'<set name> is complete'`. `body` pitches in 1–2 sentences what the set is like to play (its
   world, headline mechanics, how its decks feel), drawn from the archetypes or `mechanics.md` — never
   mechanics the set lacks. `tryIf` completes "Try it if you like …". *(No test demands the entry;
   `readState.test.ts` checks its shape — unique id, newest-first dates, `setCode`, `tryIf`. The file's
   header comment has the bar.)*

**Unless the set is `sealedSupported = false`** — these are what a fully playable set needs:

4. **Set guide profile** in `web-client/src/components/setGuide/setProfiles.ts` (`SET_PROFILES`): the
   sealed/draft play summary and the power / speed / complexity ratings, relative to the sets already
   there. The file's header explains each field. *(Guarded by `SetGuideProfileCoverageTest` in
   `:mtg-sets` — the test that most often surprises a finishing PR.)*
5. **Limited archetypes**, if missing, in both files in lockstep:
   `ai/src/main/kotlin/com/wingedsheep/ai/engine/deck/SetArchetypes.kt` (`allSets`) and
   `web-client/src/components/draft/SetSynergiesOverlay.tsx` (`SET_SYNERGIES`). Derive them from the gold
   signpost uncommons (Scryfall `set:<code> rarity:uncommon c:m` — usually one per colour pair; wedge
   sets add 3-colour clans), each signpost as `keyCard`, a 1–2 sentence plan, and `creatureTypes` only
   when the archetype is tribal. No signposts (a core or supplemental set) → model the colour pairs its
   mechanics support. Add a `SetArchetypesTest` case pinning the names and colour pairs.
6. **Booster collation**, verified against the official collecting/product article (or `mtg.wtf/pack/<code>`):
   slot counts, eligible cards per slot, rarity weights, land/bonus slots, guaranteed pairings, and how often a pack
   holds a common of each color (`commonOfEachColorChance`, from the print runs at lethe.xyz/mtg/collation). Fix
   mismatches with existing or composable strategies (a land slot holding another set's cards goes
   through `MtgSet.boosterGuestCards`); printings that never open in boosters (Sample Deck, Planeswalker
   Deck, Buy-a-Box) are `inBooster = false`. Add a real-pool case to
   `game-server/.../config/GameBeansConfigBoosterPoolTest.kt` (pack shape, eligible counts per rarity
   from Scryfall `set:<code> is:booster -t:basic`), plus seeded distribution checks where odds matter.
   Record the source and any unsupported foil/treatment differences in the PR body. Never mark a set
   finished with a known collation mismatch. Basics a set supplies must have at least one
   `inBooster` variant per type (`BasicLandArtOrderTest`).
7. **AI Limited ratings**, if `ai/src/main/resources/draftai/ratings/<CODE>.json` doesn't exist: a
   first-party ratings table and removal table per
   [`limited-card-ratings.md`](limited-card-ratings.md) → "Adding or refreshing ratings" (booster pool
   from the Scryfall cache, ratings carried over from other tables, the rest rated from oracle text,
   checked against the calibration: median ≈2.2–2.6, p90 ≈3.2–3.6, a handful ≥3.9), with the code
   added to `_manifest.json`, `DraftsimData`'s first-party list and `DraftsimDataTest`'s name-join test.

## Gate

On top of the unit's own gate: `just test-ai`; in `web-client`, `npm run typecheck` and
`npx vitest run src/components/whatsNew`; and the tests named above that the diff-based `just loop-gate`
may not pick up — `just test-class SetCoverageServiceTest`, `just test-class SetGuideProfileCoverageTest`,
`just test-class GameBeansConfigBoosterPoolTest`.

After it merges, [`verify-set`](../.claude/skills/verify-set/SKILL.md) is the proof that the set is
really done and archives its backlog.
