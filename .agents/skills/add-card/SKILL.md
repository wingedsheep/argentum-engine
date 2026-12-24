---
name: add-card
description: "Implements new Magic: The Gathering cards for the Argentum Engine. Use when adding a new card, the user provides one or more card names to implement, or asks to implement a specific MTG card. Several cards that reuse existing primitives can be implemented together into one PR."
argument-hint: <card-name>[, <card-name>…] [--set <set-code>]
---

# Add MTG Card

Implement the card — or cards — named in the request. `--set <set-code>` is optional and defaults to `por`
(Portal).

Deeper references, load when the step calls for them:

- [`examples.md`](examples.md) — card definition, effect, and test templates for every common shape
- [`new-sdk-types.md`](new-sdk-types.md) — wiring a new effect/trigger/keyword/counter type (Step 4)
- [`reprints.md`](reprints.md) — adding a `Printing` row for an already-implemented card (Step 1)

## Batching: several simple cards, one PR

`CONTRIBUTING.md` sets the policy. Cards built entirely from existing `Effects.*` / `Patterns.*` **may
share one branch and one PR** — that's the house shape (`Add five Aetherdrift cards`), and it amortizes one
30-minute gate slot over all of them. A card that needs *new* engine vocabulary does **not** batch: it gets
its own PR, with tests for the primitive itself, so a regression in it can be reverted without touching
unrelated cards. (The card loops bundle several gaps and their cards in one PR; when a loop prompt gives you
bundle rules, those decide the PR's shape.)

Given several card names:

- Run **Steps 0–9 once per card**, committing each card separately (Step 11's commit rule) so a bad card
  can be dropped without unpicking the others.
- Run **Step 10's AI check and Step 11's gate once**, at the end, for the whole batch. Don't gate per card.
- **A card that turns out to need new SDK vocabulary leaves the batch** the moment Step 4 says so. Reset
  its commit, report it as dropped, and ship the rest. Do not grow the PR to cover it, and do not
  fake it with an existing primitive that only works in the common case. A card that could only ship
  with a "known approximation" is such a card.

Three things stay strictly per-card no matter the batch size: its own `{CardName}.kt`, its own
`{CardName}ScenarioTest.kt` where Step 5 calls for a test (**never** a shared `{Something}BatchScenarioTest`
— AGENTS.md → Hard rules), and its own Step 9 re-verify against Scryfall. Batching is a PR-shape decision;
it never merges two cards' work into one artifact.

Keep a batch to roughly five cards, and prefer cards that share a colour, mechanic, or cycle — a reviewer
reading five cards built on one idea evaluates that idea five times, instead of five ideas once.

## Guiding principle: rules-faithful, no shortcuts

Model exactly what the card does under the Comprehensive Rules, not a convenient approximation.

- **Don't fake an unsupported mechanic** with a lookalike that only works in the common case. If the card
  needs new vocabulary, build it properly (Step 4).
- **Don't drop edge cases** — "may" declines, fizzles, the source leaving the battlefield, zero/empty
  inputs, simultaneous triggers, replacement interactions, layer/timestamp ordering. If you can't cover
  an interaction, the card isn't ready — it needs Step 4, or it leaves the batch.
- **Don't approximate timing** — cast-time vs resolution-time choices, intervening "if" clauses,
  last-known information, turn/step boundaries. Follow the rules and Scryfall rulings, not what's easiest
  to wire up.
- **Honor oracle text literally** — "up to N target" isn't "N target", "you may" isn't "you do", "each"
  isn't "target".

When the faithful implementation is more work than the shortcut, do the work — or stop and tell the user
what's missing. **There is no "known approximation".** A KDoc or PR body that lists one ("slightly wider
than the printed text", "a plain draw instead of the connive event when…") is a card shipped wrong with a
note attached. Fix the gap or drop the card; never document it and ship. **A card that looks right but resolves wrong is worse than an unimplemented one.**

## Step 0: read the card with Assay — fail fast

Assay tells you what the card *means* in our own vocabulary before you write a line.

```bash
just assay parse "<Card Name>"      # normalized lines + the SDK model each one parses to
just assay explain "<Card Name>"    # the same, with a caret on the token a decline died on
```

[Argentum Assay](../../../oracle-assay/README.md) is our own bidirectional Oracle-text parser — Scryfall
JSON in, `mtg-sdk` models out, every rule written in both directions so it can only claim a reading it
can print back. That makes its answer worth more than a coverage guess:

- **Read whole** — the grammar has an SDK spelling for every line, and `parse` shows you which effects,
  triggers, filters and amounts it used. Take it as a strong hint at the shape to write. It is a
  *reading*, not the card: Step 3 is still yours, and the printings decision in Step 1 is still unmade.
- **Declined** — `explain` puts a caret on the token it died on. Read what the decline names before
  concluding anything. It is either a real SDK gap (Step 4 territory) or merely a spelling the grammar
  hasn't learned for vocabulary the SDK already has — those look identical here, so `grep` the SDK before
  believing the first. `just assay-report --implemented --rank tail` is exactly the second list.

`just assay compile "<Card Name>"` goes further and prints the whole `CardDefinition` as JSON when Assay
reads the card whole — a useful second opinion on field-level questions in Steps 3 and 9. It is
fail-closed by design (one declined line declines the card) and it is **not a card loader**: its output
feeds the Scenario Builder's dev sandbox, never the corpus. You still hand-write the `cardDef`.

**Distrust any reading on the engine's known-sloppy shapes** — additional costs, cast/activation-time
value choices (X, chosen creature type, chosen color), and inheriting a cast-time choice into later
effects. Model those by hand and prove them with a scenario test even when Assay reads the card whole.

## Step 1: Scryfall lookup and canonical placement

**Always fetch real card data before implementing — never guess text or stats.**

1. `https://api.scryfall.com/cards/named?exact=<card-name-url-encoded>&set=<set-code>`

   **Always include `&set=`** — rarity, collector_number, artist, flavor_text, and image_uris differ per
   printing. Take: name, mana_cost, type_line, oracle_text, power, toughness, colors, rarity,
   collector_number, artist, flavor_text, image_uris.normal.

2. **Oracle errata and rulings.** `oracle_text` is the current wording; note significant errata in a
   comment above the definition ("Bury" → destroy + can't regenerate, "Remove from game" → exile). Follow
   `rulings_uri` and add mechanically significant rulings to `metadata { }` via `ruling(date, text)` —
   especially rules updates that changed behavior (Kamigawa Wall/Defender errata, creature type updates,
   functional errata). Skip reminder-text rulings that just restate the rules.

3. **Parse the oracle text** into card type, abilities (spell/triggered/activated/static/replacement),
   targeting, keywords, and conditions.

4. **Decide the canonical set before writing any code.** The canonical `CardDefinition` must live in the
   card's **earliest real-expansion printing** per Scryfall, skipping `promo` / `token` / `art_series` /
   `memorabilia`. Many cards in newer sets are reprints.

   - **Already implemented elsewhere?** `grep -rn 'name = "<Card Name>"' mtg-sets/*/src/main/kotlin/` — if a
     `CardDefinition` exists in another set, go to [`reprints.md`](reprints.md). Don't duplicate the script.
   - **Otherwise list all printings** via `prints_search_uri` (or
     `https://api.scryfall.com/cards/search?q=%21%22<Card+Name>%22&unique=prints&order=released&dir=asc`)
     and take the first real-expansion printing. Then:
     - *earliest == asked-for set* → continue normally here.
     - *earliest is already scaffolded* → implement the canonical **there** (re-fetch with
       `&set=<earliest-code>` for authoritative metadata) and add a `Printing` row in the asked-for set.
     - *earliest is not scaffolded* → scaffold it: a minimal `MtgSet` object under
       `mtg-sets/.../definitions/<earliest-code>/<EarliestSet>Set.kt` (mirror an existing set such as
       `definitions/tmp/TempestSet.kt`). `MtgSetCatalog` discovers it on the classpath — there's no list
       to append to and no service file. Then the canonical goes there and the asked-for set gets a
       `Printing` row.

     If scaffolding the earliest set would balloon the change set beyond this PR's scope, **ask the user**
     before falling back to a later set as canonical, and document the deviation in the commit message.

   - **Backlog bookkeeping** — when canonical and asked-for sets differ, check the card off in **both**
     backlogs that list it, so neither tracker shows it as missing.
   - **Verify when done** — `just check-card-printing "<Card Name>"` exits non-zero on any drift.

## Step 2: Find what already exists

**Most of what a card needs is already built.** Before modelling anything:

1. [`docs/card-sdk-language-reference.md`](../../../docs/card-sdk-language-reference.md) — the complete
   inventory of `Effects.*`, `Targets.*`, `Triggers.*`, `Filters.*`, `Costs.*`, `Conditions.*`,
   `DynamicAmount.*`, `Patterns.*`, keywords, static abilities, and replacement effects.
2. [`docs/architecture-principles.md`](../../../docs/architecture-principles.md) — how effects, executors,
   and continuations fit together.
3. `grep -r "<keyword-or-effect>" mtg-sets/*/src/main/kotlin/` — a card with a similar mechanic is the best
   template you'll find.

## Step 3: Model the card

**File:** `<module>/src/main/kotlin/com/wingedsheep/mtg/sets/definitions/{set}/cards/{CardName}.kt`,
where `<module>` is the set's era module — run **`just where {SET}`** to get it (the corpus is split
by release year so no single Kotlin compilation holds all of it).

There is no registration step — `CardDiscovery` scans the `{set}/cards/` package for top-level `val`s, so
a card in the right package with `val {CardName} = card("{Card Name}") { … }` is picked up automatically.

1. Write it with DSL facades over raw constructors. If Assay read the card whole in Step 0, write to the shape
   its `assay compile` JSON shows rather than from a blank page. [`examples.md`](examples.md) has a template for every common shape.

2. **Image URI — the single most common silent error.** Use the exact `image_uris.normal` from the API
   response, query parameter (`?1562911270`) included. These are hash-based paths; a generated or
   remembered one will be wrong in a way nothing catches. Verify: `curl -sI "<url>" | head -1` must be
   HTTP 200.

3. **Auras** need `typeLine = "Enchantment — Aura"` (modern Oracle errata) and an `auraTarget` in the script.

4. **Token images** — look the token up on Scryfall and pass `imageUri` to `Effects.CreateToken`:
   `…/search?q=t%3Atoken+name%3A%22<TokenName>%22+set%3At<set-code>` (token sets prefix with `t`, e.g.
   `tblb`). Not in the set? Drop the set filter and use the most recent printing. No token on Scryfall at
   all? Omit `imageUri`.

## Step 4: New SDK vocabulary, only if needed

Try composition first — a `then` sequence of existing effects, a `Patterns.*` recipe, or the
Gather → Select → Move pipeline for anything touching zones or the library. Most "new" effects aren't.

If the card genuinely needs new vocabulary, the bar and the wiring:
[`docs/sdk-design-principles.md`](../../../docs/sdk-design-principles.md) →
[`new-sdk-types.md`](new-sdk-types.md). If it's a whole mechanic rather than one primitive, switch to the
**`add-feature`** skill.

**This is the step that ejects a card from a batch.** The moment a card needs a new effect, executor,
condition, or keyword, it stops being batchable: reset its commit, note it as dropped, and finish the other
cards. It becomes its own PR — with tests for the primitive, not just for the card that uses it.

## Step 5: Tests

**Most cards get no test.** A card composed of primitives other cards already exercise is covered by the
snapshot and lint nets; a test that only re-proves "deal 3 damage deals 3 damage" is cost with no signal.
Write one only when the card earns it:

- **Step 4 added new vocabulary** — test the primitive through the card.
- **First use of an existing primitive or keyword** — no card has lowered it yet, so nothing proves the
  engine acts on it (bushido's first card). A `Keyword.X` existing is not proof.
- **A rules interaction the snapshot can't see** — last-known information, a replacement or layer
  ordering, a linked exile, a cost-linked amount, a condition evaluated at an unusual moment, or a
  composition you had to think hard about.

When in doubt: if a reviewer can confirm the card by reading its script against the oracle text, skip the
test; if being right depends on how the engine executes the script, write one.

**File:** `mtg-sets/<era>/tests/src/test/kotlin/com/wingedsheep/engine/scenarios/{CardName}ScenarioTest.kt`,
in the era module mirroring the card's own — **`just where {SET}`** prints both. (Tests that exercise the
engine rather than a specific card stay in `rules-engine/src/test/.../scenarios/`.)

**One card per file** — five tested cards get five test files, never one shared
`{Something}BatchScenarioTest`. See AGENTS.md → Hard rules.

Set up a minimal board, exercise the new effect in isolation, verify the state changes, and cover the
edge cases. Templates in [`examples.md`](examples.md); harness details in the **`verify`** skill.

Also run **`/generate-scenario`** for the card — it emits a `DevScenarioController` JSON so the new
mechanic can be exercised by hand in the real client. Describe the board state you want (the card in
hand/play, the relevant opposing permanents, the decision you want to trigger).

## Step 6: Player experience review

**Always.** Walk the card from the player's side: what do they see, and what do they click?

**Good UI/UX is a requirement, not a nice-to-have.** Players judge the game by how it feels to play, so
a mechanic that works but is confusing, cluttered, ugly or clumsy to use is not done. The bar: a player
who knows Magic but has never seen this card understands what is being asked and acts without
hesitation — clear wording, the obvious place to click, the right board context visible, consistent with
how similar interactions already look, and visually polished. When the existing flow falls short, fix it
in the same change rather than shipping it and noting it for later.

For each ability or mode: how is it activated (action-menu button, auto-trigger — and does the button
text read clearly)? What decisions follow (targeting, selecting, choosing, ordering)? Which component in
`web-client/src/components/decisions/` handles each one, and does `DecisionUI.tsx` route the engine's
decision type there?

The components: `BattlefieldSelectionUI` / `BattlefieldTargetingUI` (permanents in play),
`GraveyardTargetingUI`, hand-click flow, `LibrarySearchUI`, `MultiZoneSelectionUI`,
`BudgetModalDecisionUI`, `YesNoDecisionUI`, and the choose-color/number/option UIs.

UX failures to catch:

- **An overlay where battlefield selection belongs.** Choosing among permanents already in play? Select
  on the battlefield. Overlays hide counters, effects, and which duplicate is which.
- **A flat card list across different zones.** "Choose from your hand or graveyard" needs zone labels —
  `MultiZoneSelectionUI` or separate decision steps, not one undifferentiated row.
- **Action menus enumerating every mode combination.** Budget modes → `BudgetModalDecisionUI`; modal
  spells → the mode-selection overlay.
- **Vague descriptions.** The `description` on a `BudgetMode`, `Mode`, or activated ability *becomes* the
  button text. Write it from the player's perspective.

If the existing components don't serve the card well, prefer extending one over creating a new one — but
build what's genuinely needed.

## Step 7: Verify the UI manually

**Only if Step 6 introduced a new visual or UX mechanic.** Then it isn't done until you've seen it: set
the board up (the **`generate-scenario`** skill writes a scenario for the dev scenario loader), drive the
flow in a real browser — by hand or with Playwright as a browser driver — and check it looks clean and
polished: layout, labels, highlighting, nothing overlapping or stale. Fix what looks off before
moving on.

**Don't write E2E specs and don't run the E2E suite** (`just e2e*`) — it takes too long. Manual
verification is the check.

## Step 8: Trace new engine mechanics

**Only if Step 4 added new vocabulary.** Walk at least two scenarios — the happy path plus one
alternative (fizzled target, declined "may", trigger firing mid-resolution, replacement interaction,
simultaneous triggers, source leaves before resolution, X=0 / empty library / no legal targets).

For each, check every layer that could silently drop the mechanic:

| Layer | What to check |
|---|---|
| **SDK** | Modelled as pure data, every parameter present (target, duration, filter, amount), serializable |
| **Engine handlers** | Right executor picks it up, emits the right `GameEvent`s, returns the right `GameState` |
| **TriggerDetector** | New trigger detected from the emitted events, registered in `TriggerIndex`, matching the right event type |
| **StateProjector** | New continuous effect applied in the correct Rule 613 layer and reflected in projected state |
| **Continuations** | Player input pauses with a `PendingDecision` and resumes carrying targets/collections |
| **Cleanup** | Duration-bounded state removed at the right time |
| **Server DTO** | New `GameEvent` → branch in `ClientEvent.kt`; private info masked by `StateMasker` |
| **Frontend** | New decision → component in `decisions/`; new keyword/icon → `enums.ts`, display names, icon index |

Note each layer as handled or not-applicable, and **fix every gap before moving on**.

## Step 9: Re-verify against Scryfall

Re-fetch the card and compare field by field against what you wrote. This catches more real mistakes than
any other step.

Mechanical fields: `name`, `mana_cost`, `power`/`toughness`, `rarity`, `collector_number` must match
exactly. `type_line` uses modern Oracle errata. `colors` follow from the mana cost unless colorless or
special.

Then read the oracle text **line by line** against the script — each keyword to a `keyword(Keyword.X)` or
static ability, each activated ability to an `activatedAbility { }` with the right costs, each triggered
ability to a `triggeredAbility { }` with the right trigger, each spell effect to a `spell { }` block, "if
~"/"as long as" clauses to `Conditions.*`, and every "target" in the text to a matching `target =`.

The mistakes this actually catches: wrong P/T, a missing keyword, a missing "target" requirement, "when"
modelled as "whenever", "enters the battlefield" as "dies", one ability of a multi-ability card dropped
entirely, and "until end of turn" wired as a permanent effect.

## Step 10: Make sure the AI can play it

**Always, once for the whole batch.** A card that works for a human can still be a card the engine AI
misplays: it plays every card, but where its readers don't understand an ability it falls back to a
generic default, where nothing rates the card it drafts it on a guess, and where it can't see what the
card feeds or cashes in it builds and plays it as a lone body. This step is a check *and* a fix — the
card isn't done until the AI understands it, rates it, and sees its synergy, or the PR says exactly why
not. One command shows all three:

```bash
just ai-card "Card One|Card Two|Card Three"
```

It prints, per card, the same answers the Assay explorer's **AI reading** and **How the AI rates it**
panels draw (open `#c/<Card>` in the Assay Explorer tab of Set Completion for the visual version), plus
the synergy axes:

- **Reading** — `✓ n/n abilities read fully`, or a `✕` line per gap: which ability, what the reader
  couldn't tell, and the SDK effect type behind it.
- **Pick** — the 0–5 draft rating and where it comes from (17Lands, a set's pick table, or the effect
  heuristic), then one line per set the card is in. `! no draft rating anywhere` means no data rates it
  and the AI guesses from the heuristic, whose terms are listed.
- **In play / Intent** — the board value the evaluator gives it, and what the AI thinks the card is for.
- **Synergy** — the axes `SynergyAxes` reads the card *feeding* and *rewarding* (death, tokens,
  creatures enter, lifegain, spells, plus counters, graveyard). The in-game evaluator prices a payoff by
  the fuel beside it (`SynergyPresence`), and the Commander generator picks its theme from these axes.

Hold each card to its Oracle text, not to the report's own say-so:

**1. Understanding.** Every `✕`, and every `! abilities not recognised` on a card that plainly does
something, is a gap to close:

- **A gap a classifier entry closes** — one `when` branch in `TargetPolarityAnalyzer`,
  `CardIntentAnalyzer.tagsOf`, `CombatReach` / `ExpiringGrantWindow`, or `LimitedCardRater`'s `LimitedScoreFold`
  — close it in this PR: it fixes every card on that effect type, and you know the semantics now. Add an
  AI test for the decision it changes and add an `ai/changelog.d/<branch>.md` entry; leave the
  reading baseline to main's post-merge re-bless (`docs/ai/reading-audit.md` has the readers and the ratchet).
- **A gap bigger than that** (a reader that needs a new concept, not just a new `when` branch): split it
  out as its own `add-feature` PR, opened next, and say in this PR body why it couldn't be closed here.
  Never defer a gap because it is pre-existing, because other cards share the effect, or because "it
  belongs to the AI reading loop" — those are reasons it is *worth* closing now, not reasons to skip it.
  If the effect type is new to the corpus, `AiReadingRatchetTest` fails: re-bless
  `just ai-reading-baseline` in this PR.
- **A decision no reader can make** — a card whose right play is card-specific (when to hold a
  combat trick, which mode or creature type to name, an X to pick, when *not* to attack with it), and
  where the generic 1-ply simulation demonstrably picks wrong — gets a `CardAdvisor`
  (`ai/.../engine/advisor/`, registered through a `CardAdvisorModule`) with a test showing the
  generic choice and the advised one. An advisor is the last resort: prefer teaching a reader that
  covers the card's whole family.

**2. Rating.** The pick must be roughly right for the card's limited environment, not just present:

- **No draft rating** for a card in a set that has a **first-party** pick table: add the card's rating
  to that table (`docs/limited-card-ratings.md`, "Adding or refreshing ratings"). Vendored Draftsim
  tables are never hand-edited, and a set with no table at all gets one from the set's finishing PR.
- **Heuristic-only and clearly off** — a bomb scored like a filler common, or a heuristic breakdown with
  no term for the card's main ability — means `LimitedCardRater`'s `LimitedScoreFold` has no term for that
  effect type: give it one (same PR when it's a single term; same AI test + changelog-entry rule).
- **In play** reads 0 or a bare-body value for a card whose worth is its abilities: that is the same
  understanding gap as above, seen from the evaluator.

**3. Synergy.** Compare the `Synergy` line to the Oracle text:

- **A payoff the AI doesn't see** — "whenever another creature you control dies / a token enters / you
  gain life / you cast an instant or sorcery / a +1/+1 counter is put …" with no matching `rewards` —
  or **fuel it doesn't see** — a sac outlet, token maker, lifelinker, counter source, self-mill with no
  matching `feeds` — is a `SynergyAxes` reading gap. If the card is on an existing axis and the miss is a
  shape the reader should match (a trigger pattern, a cost, an effect leaf), widen `SynergyAxes` in this
  PR with a test pinning the card's `SynergyAxes.of` profile; otherwise name it in the PR body. Its known blind
  spots (static "creatures with +1/+1 counters have …" rewards, keyword token makers like afterlife or
  fabricate) score as no synergy by design — say so rather than forcing an axis.
- **A false positive** — `rewards` on a card that only cares about itself ("when this dies") or about
  opponents — is a reader bug: fix it, since it pulls decks toward cards that do nothing together.
- **Draft archetypes.** In a set whose `draftai/archetypes/<CODE>.json` is **first-party** (see
  `DraftsimData`'s provenance note), give the card its `{archetype, role}` tags so the draft scorer
  counts it as an enabler or payoff. A tribal card's type belongs in that set's
  `SetArchetypes` `creatureTypes`.

**Say it in the PR body**, one line per card or one for the batch:
`AI: reads 2/2 · pick 2.4 (FDN table) · intent Removal · synergy feeds death / rewards lifegain` — and
call out every remaining `✕`, every heuristic-only pick, and every synergy the line misses, so a
reviewer sees what the AI will get wrong before players do. A remaining `✕` needs the split-out PR
above; a reviewer treats one without it as a blocking finding.

## Step 11: Verify and commit

Run the gates via the **`verify`** skill — `just build` for cards on existing effects, `just test` when
Step 4 added engine behavior. **Once for the whole batch, after every card is written** — not per card;
`just` holds the machine to two concurrent builds and queues the rest for up to 30 minutes. Expect a
`CardDefinitionSnapshotTest` diff; re-bless with `just rebless-cards` and confirm **only your cards** moved
in the golden. An unrelated card moving means you changed shared SDK behavior — stop and report it rather
than re-blessing past it.

**Then let Assay read your card back.** Once the goldens are re-blessed:

```bash
just assay-differential --set <CODE>    # read every DIVERGENT row
```

This is Assay's independent reading of each oracle text diffed against the definition you just wrote from
that same text — the one check in this skill that is not you re-reading your own work. Its limit is
honest: it only covers the class of card the grammar reads whole, so most modern cards decline and a
decline is **not** a pass. But when your card *is* covered, a `DIVERGENT` row is two readings of one text
disagreeing, and it has repeatedly been the hand-written card that was wrong. Classify every row — card
bug, parser bug, or known fold — and fix the card bugs here.

**Did this batch finish a set?** Run `just card-status --set <CODE>` for every set the batch added cards or
`Printing` rows to. A set now at 100% is finished **in this PR** per
[`docs/finishing-a-set.md`](../../../docs/finishing-a-set.md) — otherwise `SetCoverageServiceTest` fails on the
leftover `incomplete = true`, and dropping it makes `SetGuideProfileCoverageTest` want a Set guide profile.

Run `just check-card-printing "<Card Name>"` for each card.

If `backlog/sets/{set-name}/cards.md` lists the cards, tick them (`- [ ]` → `- [x]`) and run
`just fix-backlog` to resync the header count.

Then commit **each card separately**: `Add {Card Name} to {Set Name}` (or `Add {Card Name} with {new
mechanic} support`), so a card can be dropped later without unpicking the others. **Commit to the current
branch — do not create a new one**, even on `main`. Don't push.

A batch PR title follows the house style — terse and imperative, `Add five Aetherdrift cards`. The body
gets one line per card (name, what it does, which existing primitives it composes), plus any card dropped
from the batch and why.
