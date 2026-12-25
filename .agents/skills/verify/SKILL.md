---
name: verify
description: Run the right build/test/lint gates for a change to the Argentum Engine and interpret the results — which suite to run, how to re-bless card snapshots, what a pre-existing failure means. Use before committing engine, SDK, card, or client changes, or when a build/test run needs interpreting.
argument-hint: [cards | engine | client | e2e]
---

# Verify a change

## Always go through `just`, never raw `./gradlew`

Multiple agents work in this repo in parallel, each worktree a separate Gradle root. Raw `./gradlew`
spawns its own 4g daemon + 4g Kotlin daemon + 2g test JVM and grabs every core; three concurrent runs
thrash hard enough that tests cross the 300s hang-watchdog and *every* agent times out.

The `just` recipes route through `scripts/gradle-locked`, a machine-global two-slot semaphore
(`~/.cache/argentum/gradle.lock{,.2}`, 30m timeout via `GRADLE_LOCK_TIMEOUT`) that permits two heavy
runs across all worktrees. Further runs queue instead of competing. `GRADLE_LOCK_SLOTS` overrides the
capacity when a machine needs a different limit.

Verify once at the end rather than after each edit — each run costs a lock slot the other agents are
waiting on.

## Which gate for which change

| Change | Command |
|---|---|
| Agent-loop unit, before opening its PR | `just loop-gate` (diff-based; CI runs the full suite) |
| Card using only existing effects | `just build` |
| New or changed engine behavior | `just test-suite` while working (every engine feature), then `just test` |
| Engine-only | `just test-suite` and `just test-rules` (engine tests + every card scenario; it does not run the rules suite) |
| One set's card scenarios | `just test-scenarios <era>` (`just where <SET>` gives the era) |
| Server/DTO/masking | `just test-server` |
| AI advisors / draft heuristics | `just test-ai` |
| One class (any module) | `just test-class <ClassName>` |
| Card snapshots after an intentional change | `just rebless-cards` |
| `AiReadingRatchetTest` fails: a card the AI can't read (new effect type, or a reader lost a case) | Fix the reader, or if expected, `just ai-reading-baseline` and commit the baseline ([`docs/ai/reading-audit.md`](../../../docs/ai/reading-audit.md), "The ratchet") |
| SDK types added, removed or re-documented | `just sdk-index`, then `just test-class SdkSurfaceBaselineTest` |
| Web client | `cd web-client && npm run typecheck` |
| Visual / UX mechanic | Verify manually in a browser (a `generate-scenario` board, by hand or Playwright-driven). Don't run the E2E suite (`just e2e*`) for `add-card` / `add-feature` work — it takes too long |
| Registry / executor / evaluator signature changed | the full module suite, not one class |

Benchmarks (`*Benchmark` in `:ai`) are too slow for routine validation — run `*Test` classes.

Unattended loops never write or run E2E specs either. They check player-visible flows by hand, in their
own worktree: `just ui-dev <server-port> <client-port>`, a dev scenario, a throwaway headless-Chromium
script, then screenshots they look at and fix from. The full rule is in `LOOP_PR_PROTOCOL` (`scripts/loop-lib.sh`).

## Expected: a card-snapshot diff

`CardDefinitionSnapshotTest` (in `mtg-sets`) pins every registered card's compiled JSON tree against a
committed golden per set. Any new card or SDK change fails it by design — that's the reviewable diff,
not a bug. Re-bless and commit the new golden:

```bash
just rebless-cards
```

Then read `git diff mtg-sets/src/test/resources/snapshots/cards/<SET>.json`. It should show **only**
your card's tree added. **If an unrelated card also moved, you changed shared SDK behavior** — stop and
investigate before committing. That signal is the whole point of the snapshot net.

## Expected: the SDK surface tests, after an SDK type change

Two tests in `:mtg-sdk` fail by design when the sealed SDK surface moves:

- **`SdkSurfaceBaselineTest`** — a new sealed leaf isn't listed in
  `mtg-sdk/src/test/resources/sdk-surface-baseline.txt`, or a listed one is gone. For a new leaf the
  failure prints its nearest neighbours and a paste-ready line for the `[added]` section; fill in the
  first card, the two closest types and why neither could take the axis (`docs/sdk-design-principles.md`,
  "Extend before you add"). For a deleted leaf, delete its line. It's a review prompt — the line is the
  fix, not a reason to avoid the type.
- **`SdkIndexTest`** — `docs/sdk-index.md` is stale. `just sdk-index` regenerates it; commit the result.

## Card lint

`CardLintTest` (in `mtg-sets`) runs `CardLinter` over every registered card: pipeline-variable reads
need writers in scope, `ContextTarget` / `BoundVariable` must resolve against the owning ability's
requirements, choice-slot reads need declarations.

A new SDK type that reads or writes a named pipeline variable must be classified in
`CardLinter.dataflowFields` — the hygiene check fails otherwise. See
[`card-sdk-language-reference.md`](../../../docs/card-sdk-language-reference.md) §21.

## Consistency checks (fast, no Gradle lock)

```bash
just check-card-printing "<Card Name>"   # canonical CardDefinition sits in the earliest real printing's set
just check-backlog                       # backlog/sets/*/cards.md headers match actual [x] counts
just fix-backlog                         # rewrite those headers
scripts/card-status --set BLB            # implemented vs missing (--list / --cards for detail)
```

## When something fails

**Fix only failures your change caused.** A pre-existing failure — or one in code you didn't touch — is
likely another agent's in-flight work. Report it to the user and stop. Do not revert, stash, discard, or
work around it (`AGENTS.md` → Hard rules).

To tell the two apart: `git diff --stat origin/main...HEAD` and check whether the failing test's subject
appears in your diff. If it doesn't, it isn't yours.

## Tests belong where the truth is

The **engine is the source of truth**, so its behaviour is proven in the [`rules-suite`](../../../rules-suite/README.md):
one rule per behaviour, organised by rules area. A full run (`just test-suite`) also fails when a keyword or SDK
type has no test, or when a real card sets an SDK option no test sets. That last one can hit a card-only change, and
`just loop-gate` runs the suite only when engine or SDK main sources changed, so CI may be the first to report it: add
the missing rule. New features go there; cards composed of existing features get no test. The per-card
scenario tests under `mtg-sets/<era>/tests` are kept, not added to.

`game-server` tests cover only genuine game-server concerns: state masking, DTO transformation, and
session/tournament orchestration. Never write a `game-server` scenario test to prove engine behavior.

Two setup styles, both in `rules-engine/src/testFixtures`, both backed by the real `ActionProcessor`:

- `ScenarioTestBase` — fluent static board (`scenario().withCardOnBattlefield(...).build()`) plus
  name-based action and decision sugar.
- `GameTestDriver` — live game with real turns, priority, and mana.

Both register the full `MtgSetCatalog`, test-only cards (`TestCards.all`), and predefined tokens, so any
printed card is available by name. For a card that doesn't exist yet, define one inline with
`CardDefinition.creature(...)` and `cardRegistry.register(...)` in `init { }`.
