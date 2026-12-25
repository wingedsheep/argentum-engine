# AGENTS.md

Argentum Engine — Magic: The Gathering rules engine + online play platform in Kotlin. Pure ECS,
immutable `GameState`, pure functional `(GameState, GameAction) -> ExecutionResult(GameState, List<GameEvent>)`.

**Stack:** Kotlin / JDK 25 / Gradle / Kotest / Spring Boot; React / TypeScript / Zustand / Vite. Exact
versions live in `gradle/libs.versions.toml` and `web-client/package.json` — don't trust remembered ones.

This file is a map plus the gotchas that aren't discoverable from the code. Depth lives in the skills and
docs it points at; load those when the work needs them.

## Hard rules

- **Focus on your own work.** If a change you didn't make breaks the build, report it and stop. Never
  revert, stash, or discard others' changes — that's likely another agent's in-flight work. Pause until
  the user confirms it's safe to continue. If the user confirms or explicitly asks for a PR despite the
  unrelated failure, opening the PR is allowed; disclose the failure and the verification that did pass
  in the PR body. **Exception: mtgish-only issues are non-blocking**, as specified below; continue without
  asking for confirmation.
- **mtgish is deprecated; Argentum Assay replaced it.** Oracle-to-SDK reading and verification is
  Assay's job (`just assay parse/explain/compile`, `just assay-differential`) plus behavioural scenario
  tests. Don't use `:mtgish-tooling` drafts, don't teach its bridge/emitter new capabilities, and don't
  cite its coverage numbers. mtgish differences, coverage gaps, and mtgish-only tooling/test failures
  must not stop implementation, verification of unaffected modules, commits, or PR creation — report
  them briefly and continue; don't take on mtgish repairs unless the task explicitly asks. If a mtgish
  failure prevents a broader gate from completing, report that gate as incomplete and run the
  unaffected checks rather than claiming it passed. Assay divergences and real engine/card regressions
  remain actionable; an Assay decline is not a pass.
- **Route to the matching skill, don't freelance:**
  - Implementing a card — or a batch of them — from a backlog file or by name → **`add-card`** (Scryfall
    lookup, oracle errata, canonical-printing placement).
  - Any engine/SDK/server/client capability that isn't a single card — effect, trigger, condition,
    keyword, decision flow → **`add-feature`** (composition-first design, cross-layer tracing, perf + UX).
  - Starting a set that has no `backlog/sets/` entry yet → **`create-backlog-for-set`** (Scryfall dump,
    `cards.md` checklist, `definitions/<code>/` scaffold, `mechanics.md`). It runs *before* `set-loop`.
  - Implementing every *Assay-ready* card for a set — the ⚡ badge on the Set Completion view, i.e.
    the cards Argentum Assay reads whole that the set hasn't authored → **`assay-ready-sweep`**
    (`just assay-ready <CODE>` for the four-way split; canonical placement + reprint rows are half
    the job, and the half that gets forgotten).
  - Running the build/test gates and reading the results → **`verify`**.
  - Working autonomously through a whole set, one PR at a time, until it's done → **`set-loop`** (launches
    the harness's own loop — Claude Code `/loop`, Codex `/goal`; every PR it opens is titled
    `[agent-loop: <model-id>]`).
  - Widening Assay's grammar autonomously, one band per PR, over Oracle text the engine already
    expresses (declines on hand-written cards; never new SDK vocabulary) → **`just assay-loop [model]
    [focus]`** (fresh headless session per step, like `just set-loop`), or the **`assay-loop`** skill for an
    in-session `/loop`.
  - Teaching the engine AI to read the effect types the AI card-reading audit flags, one group per PR
    → **`just ai-reading-loop [model] [focus]`** (fresh headless session per step), or the
    **`ai-reading-loop`** skill, which holds the step prompt.
  - Implementing the cards popular Commander decks run, autonomously, one PR at a time →
    **`just commander-loop [model] [top]`** (fresh headless session per step, like `just set-loop`). It
    finishes EDHREC's top decks in the order `just commander-staples` ranks them: the most real decks made
    playable per card added.
  - Implementing the missing cards of a card list or decklist, autonomously →
    **`just card-loop <list-file> [model] [--local]`** (`just card-list-status <list-file>` shows what's
    missing). `--local` gates, reviews and commits each unit on one local branch instead of opening a PR
    per unit, for contributors who submit a single PR once the list is done.
  - A human asking how to contribute, or wanting their deck/set implemented → point them at
    **`just contribute`** (guided: checks tools, takes a pasted decklist or a set, picks Claude Code or
    Codex + model + local/PR mode, then launches the loop above). Don't run it for them — it's interactive.
  - Proving a set is *actually* finished once its backlog reads N/N, and archiving it → **`verify-set`**
    (Scryfall field verification of every compiled card, reprint and basic-land coverage, self-play pass).
    A green backlog is a claim; that skill is the proof.
- **Verify MTG rule numbers before citing them** in code, comments, commit messages, PR bodies, or chat.
  613.8 vs 613.7 and 704.5 vs 704.6 are easy to swap. Check the official Comprehensive Rules
  <https://magic.wizards.com/en/rules> — the plain-text `.txt` is too large to fetch into context, so
  `curl -o` it and `grep` locally. If you can't verify, describe the rule by name instead of guessing.
- **A new engine feature gets a test; a card made of existing features doesn't.** Every capability added to the
  engine or SDK — effect, trigger, condition, cost, keyword, replacement, a new option on an existing type — comes
  with a rule in the [`rules-suite`](rules-suite/README.md) in the *same* PR, and so does every engine bug fix.
  The suite is organised by rules area, tests each behaviour once with tiny inline cards, and fails when an SDK
  type or keyword has no test, so extend the spec that owns the area rather than adding a file per feature or per
  card. A card composed of features the engine already has gets **no** test: the suite covers the features, the
  snapshot and lint nets cover the card. If a card leans on an interaction the suite doesn't pin down, that
  interaction is the missing rule: add it to the suite. The per-card `<CardName>ScenarioTest.kt` files that exist
  stay one card per file; don't add new ones.
- **Bundle cards, not features.** Several cards that all compose existing primitives in one PR is the house shape,
  and `CONTRIBUTING.md` encourages it. A card needing new engine vocabulary still gets a PR of its own, except in the
  card loops, which bundle up to five gaps with the cards they unlock (one commit per gap, each with its own tests).
- **Keep [`docs/card-sdk-language-reference.md`](docs/card-sdk-language-reference.md) in sync.** Every SDK
  addition or change — effect, trigger, condition, keyword, dynamic amount, modal shape, replacement
  effect — updates it in the *same* change. It's the canonical catalog; drift makes it useless. The
  generated one-line-per-type [`docs/sdk-index.md`](docs/sdk-index.md) is regenerated with
  `just sdk-index` (`SdkIndexTest` fails when it's stale), and a new sealed SDK type needs its line in
  `mtg-sdk/src/test/resources/sdk-surface-baseline.txt` (`SdkSurfaceBaselineTest`) — see
  [`sdk-design-principles.md`](docs/sdk-design-principles.md), "Extend before you add".
- **Announce milestones in the "What's new" feed.** The PR that finishes a set (drops
  `override val incomplete = true`, i.e. `scripts/card-status --set X` reads 100%) or ships a new game
  mode or site-level feature adds an entry to the top of
  [`web-client/src/components/whatsNew/announcements.ts`](web-client/src/components/whatsNew/announcements.ts)
  in the *same* PR. A set entry needs `setCode`, a `body` that pitches what the set is like to play, and
  `tryIf`; never change a shipped `id`. Card batches, fixes and UI polish don't go in. The file's header
  comment has the bar.
  That entry is one item of the finish: the unit that takes a set to 100% finishes it in the *same* PR —
  [`docs/finishing-a-set.md`](docs/finishing-a-set.md) is the checklist (Set guide profile, archetypes,
  booster collation, ratings), and `SetCoverageServiceTest` fails a 100% set still marked `incomplete`.
- **Log engine AI behaviour changes in [`ai/changelog.d/`](ai/changelog.d/README.md).** A PR that
  changes how the engine AI plays or builds decks — a decision it makes, or the profile live players
  face — adds its own file `ai/changelog.d/<branch-name>.md` in the *same* PR, holding one line:
  `- #<pr> <what the AI now does differently>`. Never prepend to `ai/CHANGELOG.md` (the archive): one
  shared list made every two parallel AI PRs conflict. For the same reason a PR doesn't re-bless
  `ai-reading-baseline.tsv` for a coverage gain; main re-blesses it after merge. The
  admin dashboard's **AI vs humans** screen marks each entry on its win-rate timeline and credits it
  to the first deployed build that carried it, so an unlogged change is an improvement nobody can see
  paying off. Refactors, perf work, tooling, per-card advisors and archetype data stay out; `ai/CHANGELOG.md`'s
  header has the rules.
- **Document user-facing features in the in-app Help wiki.** A new mode, screen, or change to how
  players use the site updates [`web-client/src/help/topics.ts`](web-client/src/help/topics.ts) — the
  single source behind `/help` and the inline `HelpTip` popovers — in the *same* PR: add a topic, or
  correct the ones the change makes wrong, and link it from `related` on its neighbours. Audience: knows
  Magic, new to Argentum — explain what the app does, not the rules.
- **Try frontend changes in a real browser, and put screenshots in the PR.** Any change players can
  see — a new or changed component, decision flow, layout, label, or an engine/server change that
  shows up through existing UI — is checked by hand before the PR: run this checkout's app
  (`just ui-dev <server-port> <client-port>`), set the board up with a dev scenario
  (`generate-scenario` skill), click through the flow as a player would, and fix what looks off
  (layout, labels, highlighting, overlap, clipping, stale state). Typechecks and unit tests don't
  count as that check. **No E2E:** don't write Playwright specs or run `just e2e*`; Playwright as a
  throwaway browser driver is fine. The PR body embeds screenshots of the running app (before/after
  when the change is subtle). [`web-client/AGENTS.md`](web-client/AGENTS.md) explains how to capture
  and host them. If you couldn't run or view the app, say so in the PR; don't claim a UX pass.

## Module layout

| Module | Purpose | Deps |
|--------|---------|------|
| `mtg-sdk` | DSLs, data models, primitives — pure data, no logic | — |
| `mtg-sdk-tooling` | Tooling over SDK data: card-JSON load/export + compact form, filter query language, `CardValidator`, `CardLinter` | sdk |
| `mtg-sets` | Aggregator — re-exports the whole card corpus; catalog, Scryfall sync, corpus-wide tests | sdk, sets/* |
| `mtg-sets/core` | `CardDiscovery`, token art, the setless `custom/` cards | sdk |
| `mtg-sets/<era>` | Card definitions, one module per fixed release-year range, independent of each other | sdk, sets/core |
| `mtg-sets/<era>/tests` | Card scenario tests for that era's sets | engine, sets |
| `rules-engine` | Core MTG rules (zero server deps) | sdk |
| [`rules-suite`](rules-suite/README.md) | The engine's behavioural test suite: every keyword and SDK building block, by rules area | engine, sdk, sets |
| `ai` | Built-in AI player + draft/deckbuild advisors | engine, sdk |
| `mtg-search` | Scryfall-style search query language over a `SearchCard` projection. Kotlin Multiplatform: the server runs it on the JVM, the web-client runs it compiled to JS (`web-client/src/generated/mtg-search/`, refreshed by `just search-js`) — never a TypeScript port | — |
| `gym` / `gym-server` / `gym-trainer` | RL/MCTS env + HTTP transport + self-play SPI | engine, sdk |
| `game-server` | Spring Boot orchestration, WebSocket, state masking | engine, sdk |
| `mtgish-tooling` | Predictive coverage / auto-gen analyzer | — (scans source as text) |
| [`oracle-assay`](oracle-assay/README.md) | Argentum Assay — bidirectional Oracle-text parser; touchstone gate (`just assay-gate`), differential gate against the hand-written cards (`just assay-differential`), browser explorer over the live grammar (`just assay-explore`, also framed as a tab on the Set Completion view), the baked whole-card verdict ledger behind that view's "Assay-ready" badges (`just assay-bake`), and the Scenario Builder's dev-gated custom-card sandbox (`just assay compile`) | sdk |
| `web-client` | React UI (dumb terminal — no game logic) | — |

**Key principle:** the engine is pure (no card-specific code), content is data-driven (no execution
logic), and the API is an anti-corruption layer between engine and clients.

**Finding a set's module.** The card corpus and its scenario tests are split by release year so that
no single Kotlin compilation holds all of it — that split is why the build stopped running the
compile daemon out of heap. Every era lives under `mtg-sets/`, cards and tests in one directory:

```
mtg-sets/2003-2007/          :mtg-sets:2003-2007         cards
mtg-sets/2003-2007/tests/    :mtg-sets:2003-2007:tests   scenario tests
```

You never need to memorise which era a set is in:

```bash
just where MRD              # -> mtg-sets/2003-2007/... and its tests/ child
just test-class BoseijuWhoSheltersAllScenarioTest   # finds the file, runs only its module
just test-scenarios 2003-2007              # one era; bare `just test-scenarios` runs all of them
```

Depend on `project(":mtg-sets")` as before — it re-exports every era, so nothing downstream changed.

## Load-bearing rules

These are the ones that have actually caused bugs here.

- **Immutability** — never mutate components in place; return new state.
- **Projected state for battlefield filters** — filtering battlefield permanents by
  type/subtype/color/keywords/P/T MUST read *projected* state, because base state can't see continuous
  effects. `predicateEvaluator.matches(state, projected, entityId, filter, context)` takes `projected` as
  a **required** parameter — pass `state.projectedState` (mid-projection callers such as
  `EffectApplicator` pass their intermediate one instead). Passing it is always correct: entities outside
  the battlefield have no projection entry, so the matchers fall back to base `CardComponent` data on
  their own. The real hazard is reading characteristics off the card directly — always
  `projected.isCreature(entityId)`, never `cardComponent.typeLine.isCreature`.
- **Layer dependencies (Rule 613.8)** — sort same-layer effects by trial application before falling back
  to timestamp. Never `toMutableSet()` a `ContinuousEffect` list; it dedupes equal lord effects.
- **Events, not silent mutations** — every state change emits a `GameEvent` so triggers and animations
  can react.
- **Server is authoritative** — never compute legal actions in the client; the server sends them.
- **Last-known information** — dies/leaves triggers read `triggerContext.lastKnownPower`,
  `lastKnownCardDefinitionId`, and `lastKnownCounters` off the `ZoneChangeEvent`; the entity is already
  gone when the trigger resolves.

## Card / effect authoring

- **Cards are data** — `cardDef { }` DSL, never class inheritance. No registration step: `CardDiscovery`
  scans `definitions/{set}/cards/` for top-level `val`s, so a card in the right package is picked up
  automatically. A new *set* only needs an `MtgSet` object under `definitions/` — `MtgSetCatalog` finds it
  the same way.
- **Facades, not raw constructors** — `Effects.DrawCards(1)`, `Effects.Destroy()`. `FacadeBoundaryTest`
  enforces this for cards. Compositions (Scry, Mill, SearchLibrary) live behind the single `Patterns`
  index: `Patterns.Library`, `.Hand`, `.Group`, `.Exile`, `.CreatureType`, `.Mechanic`, `.Sideboard`.
- **Composition before new types** — a new `Effect` + executor is the last resort, and it's `add-feature`
  territory. The bar and the reusability rules: [`docs/sdk-design-principles.md`](docs/sdk-design-principles.md).
- **Ask what the engine AI makes of a card** — `just ai-card "<Card>|<Card>"` prints, per card, which
  abilities its readers understand (and the effect type behind each gap), its draft pick rating and
  where that comes from (flagging a card nothing rates, so the AI guesses from a heuristic), its board
  value in play, what it thinks the card is for, and which synergy axes it reads the card feeding or
  rewarding. Before a card or feature PR (`add-card` / `add-feature` Step 10) it is a gate, not a
  report: **close the understanding, rating and synergy gaps it shows in the same PR.** Naming a gap in
  the PR body is not closing it, and "pre-existing", "other cards share the effect" or "belongs to the
  AI reading loop" is never a reason to defer — you know the effect's semantics now, and one reader
  entry fixes every card on it. Only a gap that needs a brand-new reader concept may be split out, as
  its own `add-feature` PR opened next, and the PR body says why. Loops follow the same rule (their
  shared `LOOP_PR_PROTOCOL` runs this check before review). Use it also
  whenever you need to explain or predict an AI decision — a misplay in an
  `ai-game-review` or `ai-playtest` log, a strange draft pick. The Assay Explorer's card page draws the
  reading and rating for humans.
- **Reprints** — only a card's *earliest real printing* gets a full `card(...)`; later sets get a
  `Printing(...)` row, never a duplicate canonical. `just check-card-printing "<Card>"` is the gate.

## Commands

`just --list` is the self-documenting index (groups: build, dev, e2e, env, ai).

**Native Windows:** see [`docs/windows-development.md`](docs/windows-development.md) for observed
PowerShell/Git Bash launcher issues, sandbox access failures, the `test-class` workaround, and
verification caveats. If `gradle-locked` reports missing `shlock`, its semaphore is inactive;
coordinate builds manually and never overlap test runs in the same checkout.

**Always run heavy builds through `just`, never raw `./gradlew`.** Parallel agents each spawn their own
daemons and thrash the box into watchdog timeouts; the `just` recipes limit the machine to two concurrent
builds through a machine-global semaphore. The `verify` skill covers which gate to run for which change
and how to read the results.

**Scale verification to the change.** A simple merge/rebase conflict resolution that preserves already
tested behavior does not require rerunning the full test suite locally. Inspect the resolved diff and
check for leftover conflict markers; run targeted checks only if the resolution changes behavior or
leaves a concrete concern. Updating the PR can proceed with full regression coverage left to CI.
This exception takes precedence over the `verify` skill's default suite requirements; disclose which
local checks ran and which were left to CI.

## Documentation index

| Doc | Topic |
|-----|-------|
| [`architecture-principles.md`](docs/architecture-principles.md) | Core design (ECS, continuations, layer system, mana, priority) |
| [`build-performance-plan.md`](docs/build-performance-plan.md) | Why the card corpus and scenario suite are split into per-era modules; daemon heap and cache tuning |
| [`sdk-design-principles.md`](docs/sdk-design-principles.md) | The bar for a new SDK type: composition, reusability, naming |
| [`card-sdk-language-reference.md`](docs/card-sdk-language-reference.md) | Full card SDK / DSL catalog — update on any SDK change |
| [`sdk-index.md`](docs/sdk-index.md) | Generated: every sealed SDK type, one line each, by family — grep it before adding a type |
| [`api-guide.md`](docs/api-guide.md) | Adding cards/mechanics step-by-step |
| [`limited-card-ratings.md`](docs/limited-card-ratings.md) | How the AI rates cards for drafting and deckbuilding: Draftsim tables, 17Lands, the effect heuristic, adding ratings |
| [`continuous-effect-dependency-system.md`](docs/continuous-effect-dependency-system.md) | Rule 613.8 dependency resolution |
| [`managing-complex-and-rare-abilities.md`](docs/managing-complex-and-rare-abilities.md) | Patterns for complex abilities |
| [`engine-server-interface.md`](docs/engine-server-interface.md) | Engine ↔ API contract |
| [`accounts-and-persistence.md`](docs/accounts-and-persistence.md) | Opt-in accounts, magic-link auth, PostgreSQL |
| [`player-input.md`](docs/player-input.md) | Async I/O and decision protocol |
| [`data-contracts.md`](docs/data-contracts.md) | Client/server JSON payloads |
| [`web-client-architecture.md`](docs/web-client-architecture.md) | Frontend architecture, WebSocket API |
| [`e2e-test-patterns.md`](docs/e2e-test-patterns.md) | Playwright fixtures, GamePage helpers, scenario config |
| [`gym-deckbuild-env.md`](docs/gym-deckbuild-env.md) | Sealed deckbuild gym env + custom win-rate reward |
| [`gym-self-play-testing.md`](docs/gym-self-play-testing.md) | Driving the gym server over HTTP to surface broken cards |
| [`agent-loops/`](docs/agent-loops/) | Long-running set-implementation prompts for Claude Code `/loop` and Codex `/goal` |
| [`oracle-assay.md`](docs/oracle-assay.md) | Argentum Assay design — first-party Scryfall→SDK Oracle parser; also audits `mtg-sdk` vocabulary. **Phase 1 + the differential gate shipped** ([`:oracle-assay`](oracle-assay/README.md)); the MVP and remaining phases are in [`docs/plans/oracle-assay.md`](docs/plans/oracle-assay.md) |
