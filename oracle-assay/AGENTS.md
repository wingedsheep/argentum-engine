# `:oracle-assay` — Argentum Assay

Guidance for agents working in this module. [`README.md`](README.md) is the reference for the commands,
the verdict table, the differential gate's buckets, and what the gates have found so far. **Don't read it
whole**: it is mostly a history of past bands. Read "The three things that make this different" and
"Reading the verdicts", then `grep -n '^## '` for the section you need. The design is
[`../docs/oracle-assay.md`](../docs/oracle-assay.md); the build order is
[`../docs/plans/oracle-assay.md`](../docs/plans/oracle-assay.md).

This file is the *architecture*: the rules that decide whether a change belongs here and what shape
it has to take.

## What this module is

A bidirectional Oracle-text grammar: Scryfall JSON in, `mtg-sdk` models out, every rule written in
both directions so the corpus proves it without a human reading the output.

It is an **auditor before it is a generator**. Its output today is two documents — parser coverage,
and a continuously-updated `mtg-sdk` gap report ranked by cards blocked. It is **not a runtime card
loader** and never will be; ground truth stays a human-authored `cardDef` with a passing scenario
test.

**The one carve-out: the Scenario Builder's custom-card sandbox.** `compile/CardCompiler.kt` turns a
Scryfall(-style) card object into a whole `CardDefinition`, and `game-server` depends on this module
to offer that in the builder — paste a card, see what Assay reads, play it. It is the design's own
"Custom cards" note made executable, and it stays inside the rule because of four constraints that
are enforced in code rather than by convention:

- **Dev-gated** — `AssayCardService` reads `game.dev-endpoints.enabled`, and the *player-facing*
  `/api/scenarios` goes through the same gate rather than a second one that could drift.
- **Session-scoped** — a compiled card is registered into a `CardRegistry` overlay for one scenario.
  It cannot be drafted, deck-built, persisted, or seen by another game, and the corpus is untouched.
- **Whole cards only** — a card any of whose lines Assay cannot read is refused, with the line that
  stopped it. There is no best-effort mode and no flag to add one; a card that silently dropped an
  ability would test *green* and mean nothing.
- **Still not a loader** — nothing loads `mtg-sets` through this. The corpus is hand-written cards
  with scenario tests, exactly as before, and this module's own dependency stays `:mtg-sdk` only.

`:mtg-sdk` is the **only** production dependency, and that is load-bearing rather than tidy. Not
`:rules-engine`, not `:mtg-sets`, not `:mtgish-tooling` — a dependency on the engine invites a
runtime loader, and one on the incumbent pipeline re-imports the vocabulary Assay exists to replace.
The differential's goldens are read as *files* (`mtg-sets/src/test/resources/snapshots/cards/`,
decoded by the SDK's own `CardLoader`), which is why the rule still holds.

## The four invariants

Everything below is a consequence of these. A change that trades one of them away is not a change to
review, it is a change to decline.

1. **Bidirectional or it doesn't ship.** A canonical rule registers `build` *and* `match`;
   `PhraseBuilder.finish` refuses to construct one without both. The gate is
   `print(parse(normalize(t))) == normalize(t)`, and a one-directional rule has nothing to prove.
2. **One printed form per model.** Where English spells one meaning two ways, exactly one rule is
   canonical and the other is `alternate(...)`. Printing must be determined by the model, never by
   `oneOf` ordering.
3. **Declining is success.** Unparseable text is counted, ranked, and named — never approximated.
   A decline is the module's *product*: it names a missing capability in Argentum's own vocabulary.
4. **A phrase never throws.** A leaf that reads a malformed symbol returns no parse. A grammar that
   crashes on the corpus cannot report fineness, and "declining is success" only holds if declining
   is always reachable.

## Mapping to the SDK

- **There is no Assay IR, and none may be introduced.** Rules parse straight into `mtg-sdk` types.
  `CardFragment` is the one near-miss and it is not a counterexample: it holds SDK values and says
  *which of a card's two behavioural slots* a line fills. Nothing in it is ever translated, only
  destructured. If you find yourself defining a type to hold "what the text means", stop — that type
  belongs in `mtg-sdk` and it is `add-feature` work, not Assay work.
- **`build` goes through the SDK's companion facades** — `Effects.Destroy(...)`,
  `KeywordAbility.flashback(...)`, `Triggers.self.enters()` — for the reason cards do: the
  facades are the curated surface, and this is the half that would otherwise drift from how cards are
  actually written. `match` necessarily destructures concrete classes; that asymmetry is inherent to
  a bidirectional rule, which is exactly why the `build` half must not compound it.
- **Where a keyword is *lowered* rather than stored, call the lowering — don't restate it.** Equip is
  the worked example: a card writes `equipAbility("{1}")` and the DSL produces `equipCost` plus a
  whole activated ability. `Grammar.equipLine` calls `ActivatedAbility.equip`, the factory that body
  moved into, so both sides of the differential are one definition. Restating a lowering here would
  agree with the cards exactly until someone edited one of them, and the gate would then report every
  card with the mechanic over a change nobody made to a card. Note what this is *not* a licence for:
  extracting an existing lowering into a factory is fine, and it is the one thing this module may
  push into `mtg-sdk` on its own; **adding a type or a capability there is still `add-feature` work.**
- **An SDK gap is reported, never routed around.** If the SDK cannot express a card, the rule
  declines and the report ranks it. Do not model it in Assay, do not approximate it with the nearest
  effect, and do not add a type to `mtg-sdk` from inside this module — that goes through
  `add-feature`, with the SDK's own bar and its own reference-doc update.
- **Two SDK spellings of one thing get one rule, and a finding.** Registering both is genuine
  ambiguity. `Primitives.protectionScope` deliberately never emits
  `Simple(PROTECTION_FROM_EACH_OPPONENT)`; `ProtectionScope.Colors` is a scope the grammar never
  produces; `Mana` never emits `ManaColorSet.Specific`, which a handful of cards use for a dual
  land's line where 165 use two abilities. Each such omission carries a KDoc paragraph naming it as
  an SDK finding. Declining the minority spelling also polices the minority's membership: what earns
  `Specific` is a rider, a rider is what makes the line decline, so a card in that group whose mana
  line *reads* is in the wrong group. That is how Spider Manifestation's card bug surfaced.
- **A value the SDK carries twice is derived, not spelled.** `ActivatedAbility` says a mana ability
  is one in `isManaAbility` *and* in `timing`; no printed word says either, and CR 605.1a defines it
  as a property of the effect and the target list. `Activated.abilityFor` therefore computes both,
  which is the only reading that stays true when a rule later produces an ability the corpus has not
  seen. A rule that copied a majority value it had not derived would be reading a habit.

## Generalizing: fewer mappings, not more

The failure mode this module was built to avoid is mtgish's — 382 bespoke variants reached one
locally-reasonable two-line change at a time. The same curve is available here in the form of one
rule per printed phrase. Five habits keep off it.

**Write the rule *shape*, not the rule.** A family is a private function returning a `Phrase`, and
the members are rows in a list: `Keywords.costKeyword`, `numericKeyword`, `simple`,
`Steps.quantifiedPermanentSteps`, `Filters.controlledBy`, `Keywords.qualityRun`. Seventeen numeric
keywords and twenty-odd cost keywords are two shapes, not thirty-seven rules. Don't pre-abstract —
write it inline the first time, and factor when the *second* member of the shape appears.

**Lift, don't re-spell.** `Triggers` slots `Steps.step` whole and lifts its `CardScript` onto the
ability, so every step rule enriches every trigger rule for free. Any new sentence context —
activated abilities, modal spells, "you may", delayed triggers — must slot the existing effect
grammar rather than restating the verbs. The win is multiplicative; restating is additive and rots.

`Modal` is the rule read in both directions at once, and the cheapest band so far because of it. A
mode slots the cascade's whole `sentence`, so every effect the grammar can read is a mode; and the
family is offered *at* `Steps.step` rather than as a line rule, so every context that already slots a
step — spells, triggers, activated abilities — got modal abilities without being told. Ask of a new
construct which of the two directions it wants before writing it: a line rule reaches one position, a
clause reaches all of them.

The **cost band** is the same rule applied to a *vocabulary* rather than to a clause, and it is the
one to copy when the SDK has already done the factoring. `CostAtom`'s KDoc calls itself "the one cost
language" — one payable thing, carried into each context by that context's own `Atom` wrapper — and
the grammar had it the other way round: `Costs` read a list of cost sentences and
`Restrictions.additionalCostLine` read one of them again, separately. The fix was to make the
vocabulary a `Phrase<CostAtom>` and the two contexts two lifts of it. Read the SDK's own type before
writing a second vocabulary; if it already unifies the thing, the grammar's factoring should be the
same shape, and what stays outside the shared part (the self-costs, which a spell cannot pay) is then
a stated rule rather than a gap.

The band's other transferable finding is about **case**. A construct that lives in one sentence
position can spell its second capitalization as an `alternate` — parseable, never printed. The moment
it reaches a second position that spelling may become *canonical* there, and an `alternate` would
print the wrong one. Make the capitalization a parameter of the family and instantiate it per
position, exactly as `SelfSteps.retargetable` is instantiated per anaphor position.

**Layer over a predicate bag; never compose.** A `GameObjectFilter` is a bag with no canonical
spelling, so two rules that can each print *part* of one value leave printing underdetermined. The
answer in `Filters` is layering: one alternation spells the whole type phrase, exactly one optional
suffix owns `controllerPredicate` and strips precisely that field before delegating. Every new
dimension (power/toughness, colour, subtype, tapped-ness) adds one layer that owns one field — not a
combinator that can also print the others.

**An omissible modifier is a row, not template text.** The `.` decline family — the tail ranking's
number one at 179 cards — was one defect shape repeated: a rule whose template spelled a clause
English can leave off, so the *bare* sentence died on its own full stop. "sacrifice ~ unless you pay
{2}" could not read "Sacrifice ~."; "~ gets +1/+1 for each {counted} on the battlefield." could not
read "for each artifact you control." Two tests before you freeze a word into a template: does Oracle
print the sentence without it, and does the SDK have a distinct value for the version that has it? If
the answer is *yes, no*, the clause is a row of a shared layer and the absent spelling is a row too —
`Amounts.scopes` is the worked example, published once because five families had each frozen a
different subset of the same three rows. If it is *yes, yes*, the bare form is a separate rule over a
separate value, which is what "Sacrifice ~." needed. Watch the ranking for it: a decline whose tail is
a bare `.` is always this, never a construct.

The family came back to the top of the ranking and the frozen word was the **subject** that time —
four members of `SelfSteps.retargetable` spelled the pronoun as literal template text ("exile **it**",
"return **it** to its owner's hand") instead of putting it in the `{self}` slot every other member
has, which cost twenty-nine spells the sentence "Exile ~." and forced a `pronominal` flag to exist so
the positions that read the *name* could exclude them. So the test has a third question after the two
above: **is the word in the template one the shape already has a slot for?** A row that spells by hand
what its family parameterizes is the same defect one level up, and it is invisible to the ranking
until something else makes the position reachable.

**Generalize the axis when the rules define one.** `qualityRun` started as a colour-join fix and
generalized in the same change to any quality, to the Oxford-comma three-way, and to hexproof under
CR 702.11f, because the Comprehensive Rules define the join over *qualities*. Reach for the rule the
CR states, not the instance the card in front of you shows.

**Enumerate only where English carries a distinction the model doesn't — and say so in the KDoc.**
There are honest cases: "artifact or enchantment" is an ordered `Or` while "artifact creature" is two
predicates, and nothing in the shape says which; `{type}cycling` would need a lookahead that breaks
`token`'s ability to verify its own output. Both are enumerated with the reason recorded. An
enumeration with no such paragraph is a rule that has not been thought through.

**A new set is not a code event.** The corpus is all of Scryfall; `--set` is a report filter, nothing
more. Never write a set-scoped rule. If a new set forces a new *file*, that is the signal to ask
which existing family the mechanic is a member of — the expected cost of a set is rows in existing
lists, and the exceptions should be nameable.

A set is, however, a good *target*: reading all of one proves the grammar has no systematic hole in
that era rather than no hole in one family, which is a stronger statement than any percentage. The
Portal band is the first worked example — 200 of 200 cards, and the work was four pieces of machinery
(clause sequences, the layered noun-phrase cascade in two numbers, the two anaphors, the three
restriction vocabularies) plus rows. Nine cards in it needed a rule that unlocks only them; each says
in its KDoc why the alternative was not a smaller rule but a wrong one, which is the bar the "a rule
that unlocks one card needs a stated reason" line sets.

Each band since has added a rule. The worked examples are in
[`docs/grammar-lessons.md`](docs/grammar-lessons.md); search it for the one that matches your change.

- **Read a set twice.** The first pass takes its machinery, the second its vocabulary, which is what the
  rest of the corpus shares.
- **Meaning that depends on the face, not the line, is a finding to report**, not a rule to widen.
- **Read the SDK's own factoring first.** If two rules differ only in an argument the facade already
  takes, the rule is a slot, not a sibling. Where the SDK has duplicates, choose the canonical by reach.
- **A position can need its own instantiation of `Filters`**, and can change what an absent field means.
  Ask what a vocabulary's default denotes in the new position before slotting it.
- **Widening a shared vocabulary changes every position that slots it.** Grep the value first; the family
  meta-tests catch the cross-family collisions the corpus gates cannot.
- **If a line's meaning has nowhere to go in `CardScript`, add a `CardFragment` slot**, never an
  approximation into the nearest ability list.
- **When two spellings collide, find which rule can print the whole domain** before choosing the
  canonical, and check the majority per value of the other axis before making an axis a slot.
- **Put the noun inside the count, and check agreement rather than spelling it.** A word that qualifies a
  count belongs to the count.
- **An elided verb is a clause boundary, and the article marks it.**
- **A write-off that names a missing dependency expires.** Re-read them after every band that builds a
  vocabulary.
- **An axis whose value space contains an absence (`null`) cannot be a slot.**
- **A rider on the model is one wrapper rule**, not a row per family.
- **A fail-closed test moves whenever a band spells its field.** One that never moves has stopped checking.
- **A second spelling of one rule is `alsoSpelled`, not a second rule.** The derivation belongs to the
  family, the capability to the kernel.
- **Two SDK spellings of one sentence is a divergence to classify**, never a fold and never a second
  reading.
- **Borrow a derivation the SDK publishes, but bound its membership explicitly.**
- **A family at the front of its line measures its payload.** Say the small number and publish the ranking
  it uncovered.
- **After generalizing, read the redundancy number**, not just coverage.
- **The only `mtg-sdk` change this module makes on its own is naming an existing composition or
  extracting an existing lowering**, never adding a capability.

## Fail-closed matching — the rule that catches the dangerous bug class

**A `match` half reconstructs what `build` would have produced and compares the whole model.** Not a
walk over the fields it cares about. See `Steps.quantifiedPermanentSteps`, `Triggers.triggerRule`,
`Targets.permanentFilter`: each rebuilds and tests equality, so a script carrying an
intervening-if, an `elseEffect`, an `excludeSelf`, a non-battlefield zone or a once-per-turn cap
*refuses to print* rather than printing a sentence that quietly drops it.

A matcher that inspects only part of a value round-trips byte-perfectly while meaning something
else. That is the **reversible-but-wrong** class, the touchstone structurally cannot see it, and it
is why the differential gate exists. Equality-against-reconstruction makes the check exhaustive by
construction instead of by a list of fields someone has to remember.

The same discipline covers values the text does not determine — target slot names, `AbilityId`s.
Mint one fixed constant (`Targets.SLOT`, `Triggers.ID`); the differential normalizes both sides by
position. A rule that tried to reproduce a generated id would be reading a counter, not a card.

The **chosen count** band is the one to read before assuming a *word* can be a slot. "any number of"
stands where a number word stands, reads like one, and is a different SDK **value** in every position
it appears in: `TargetRequirement.unlimited` on a target, `CostAtom.VariablePermanents` in a cost,
`SacrificeEffect.any` in an effect, `SelectionMode.ChooseAnyNumber` in a pipeline. Slotting the
phrase into the counted rules would have made one model printable by two rules. Ask of any word that
looks slottable whether the SDK gives it the same *type* everywhere it is printed; if it does not, it
is a family per position and the word is a row inside each.

Three of its lessons transfer. **A band can be worth writing when its probe returns zero.** The
substitution finished three of 123 lines and no whole cards, and that is a measurement of the
*payload*, not a verdict on the count — the ranking fell from 123 cards to 77 and off the top of the
table because 46 lines started declining on what actually blocks them. A position band's product is
the ranking it leaves behind, which the fronted-duration band said about a clause and this says about a
word. **Two printed forms of one value is an `alsoSpelled`, and the reach can be larger than the
band.** "Remove any number of charge counters from ~" is the same `RemoveCounters(XValue, self)` as
"Remove X charge counters from ~"; one line moved seventeen lands onto a single remaining sentence,
where the whole `VariablePermanents` product delivered one card. And **a spelling that is ambiguous
by position must not be registered until the position can be seen.** CR 601.2b makes a variable
cost's count the ability's X, so "for each storage counter removed this way" *is* `XValue` — after a
cost. After an effect (Coalition Relic) the identical clause is a collection count. The grammar has
no way to scope a leaf inside `Steps.step` to the cost above it, so the spelling stays unwritten and
the write-off names its own fix: a fail-closed guard where an ability is assembled, refusing a script
that reads `XValue` under a cost that declares none. Registering it unscoped would have round-tripped
and meant something else — the reversible-but-wrong class, in one clause.

The **combat restriction** band is the one to read before believing a ranked family is a *missing*
construct. "Can't be blocked" led the tail ranking by every column (122 cards, 79 sole) and the
grammar had read it since Phase 1 — three times, each frozen into a whole sentence, covering three of
the twenty-odd combinations Oracle prints. `mtg-sdk` had the factoring right all along: every
`CantBeBlocked*` static carries the affected set as one `GroupFilter` and differs only in what it
forbids, so the grammar's job was to become the same **product** — a subject crossed with a
restriction — rather than to acquire a construct. **When a top-ranked family names something you are
sure is implemented, check how many of its combinations are, not whether any is.**

Four of its lessons transfer.

**A deliberate hole in a product is where the card bugs live.** The source's bare "~ can't be
blocked." stays an `AbilityFlag` (19 hand-written cards to 6), so the grammar must *not* offer a
source-scoped bare static — two rules for one text. But a card-level flag lands on the permanent the
card **is**, so on an Aura or an Equipment that same shortcut grants the evasion to the enchantment:
silently inert, and the board looks right. Three shipped cards were doing it. Ask of every hole in a
product whether the spelling that fills it elsewhere is *reachable* in the positions the hole covers.

**Neighbouring SDK families with opposite defaults for one field are a card bug generator.** Every
ability in `BlockingStaticAbilities.kt` defaults `filter` to `GroupFilter.source()`; `GrantKeyword`
and `ModifyStats` default to `attachedCreature()`. Air Bladder's two lines took the two defaults and
one of them was wrong. The grammar's answer is to spell the subject in every rule and never rely on a
default — and the finding goes in the *SDK's* KDoc, because that is where the next card author will be
standing.

**One printed sentence can be a row of a family it does not look like.** "Target creature can't be
blocked this turn." is `GrantKeywordEffect` — the same effect "gains flying until end of turn" builds
— over an `AbilityFlag` rather than a `Keyword`. A CR 702.x keyword is a *noun* a creature can gain;
an `AbilityFlag` names a sentence and has no noun, so Oracle prints it as its own predicate with the
duration spelled "this turn". That is an irregular *surface* on an existing model, not a second
vocabulary — and once it was a row, three more restrictions ("can't block this turn", "can't attack
this turn", "can't attack or block this turn") were rows of the same table for free. Before writing a
family, check whether the model you are about to build is one an existing family already builds under
a different word.

**A sub-band's card count is a claim about the payload, and it can be off by 19×.** The conditioned
form ("~ can't be blocked as long as defending player controls an artifact") is 31 of the family's
lines and an upper bound of 19 cards; substituting a readable conditional finishes **2 of 29**,
because the payload is `Conditions` and not this family. Writing the wrapper would have bought one
card. The band's product there is the *name of the next band*, which is the fronted-duration lesson a
fourth time. Note also that the exact probe corrected the first probe from 18 cards to 7 for the same
band's cheapest row — the fifth overstatement in the same direction, and it happened because the
first run substituted a stand-in for the printed filter as well as for the construct.

Two mechanical notes. `effectOver`/`memberOf` moved from `Steps` onto `Targets.Quantifier`, because
they are the same knowledge `requirement` is — what a quantifier *denotes* — and a second family
taking the whole table must not carry a second copy of the iteration-space decision. And a family's
findings are **not bounded by what the differential can compare**: Whispersilk Cloak and My Precious
have the same bug as Cloak of Mists and are not comparable (their line is a static clause run the
grammar does not read), so they were found by grepping the flag the band had just classified.

**Three anaphors, three positions.** Oracle's "it" means the source in a first clause ("Whenever this
creature attacks, **it** gets +2/+0"), the target in a later one ("Untap target creature. **It**
gets +2/+4"), and — inside a trigger whose event names a **filter** — the object that matched
("Whenever a Rat you control becomes blocked, **it** gets +2/+0" pumps the *Rat*); "that creature"
always means the target. `SelfSteps.anaphoric`, `Continuations` and `SelfSteps.triggering` are
reachable from disjoint positions for exactly that reason — registering any surface form in two of
them is two readings of one text. The differential found the second and third by *running*: both
wrong readings round-tripped byte-perfectly and meant a different creature.

**A position is only an anaphor position if it is an instantiation.** For a long time the *later*
clause of a run was not: `Continuations` was a file of individually written sentences ("untap that
creature", "it gets {mod} until end of turn"), so the pronoun could only reach the verbs somebody had
copied, and everything else — untap, regenerate, transform, the keyword grants, the animate, the
combat restrictions — declined on its own full stop. It is now
`retargetable(Targets.bound(), Primitives.targetPronoun)` plus the four clauses that genuinely have no
source-side twin, and the check that keeps the pronoun honest moved with it: `Steps.merge` refuses a
run that reads the target slot **while declaring no requirement**, so a dangling "it" is a decline
rather than a byte-perfect reading of the wrong permanent. One guard for the vocabulary beats one
omission per family — `Combat` had been carrying the omission as a stated design decision.

There is a **fourth** position and it does not belong to the grammar: `~` inside the quotes a
*granted* ability is printed in. CR 201.4 makes a reference by **name** the object that printed the
ability (an Equipment, `EffectTarget.GrantingSource`) and "this creature" the object that *has* it
(`EffectTarget.Self`), and normalization used to abstract both to one token — so the moment a rule
read the clause, Ninja's Kunai bounced the equipped creature instead of the Equipment. The distinction
is in the printed text, so the fix is `Normalizer.GRANTED_SELF`: inside a quotation the name gets its
own token, no rule spells it, and the line declines and is counted. The general shape is worth
remembering — **when two readings differ and the printed text does tell them apart, the split belongs
to normalization, not to a guard in the grammar.** The guard was written first and measured: refusing
any quoted ability that pointed at the source withdrew twenty-one correct readings to prevent two
wrong ones.

The third one is also the worked example of **how** to add an anaphor position. The distinction
exists only at parse time — after parsing, "~ gets +1/+1" and "it gets +1/+1" are the same model, so
no remap on the built ability can recover it. The vocabulary is therefore written once
(`SelfSteps.retargetable`, a function of the target and the subject's spelling) and instantiated per
position, and `Steps.Cascade` makes the clause cascade above it a shape with two instances rather
than a second copy of `Steps.step`. Every leaf and every atom stays shared; only the dozen
combinators that join clauses are built twice. If a fourth position appears, it is another
instantiation — not another `oneOf` branch, which would be ambiguity by construction.

## Printed-shape information belongs to normalization

Line grouping, the `;` separator, reminder text, which noun a card uses for itself, and which
adjective it uses for the permanent it is attached to ("equipped creature" vs "enchanted creature",
one model and two words chosen by the type line) are properties of the *printed line*. The model has
nowhere to put them and must not grow somewhere.
`normalize/Normalizer.kt` owns them, every pass is invertible by construction (it records what it
removed and `restore` replays the inverses), and `NormalizedFace.restore(lines) == raw` is itself
gated — a normalization that cannot round-trip its own output would let any grammar look correct.

Corollary: **never "fix" a `VARIANT` by adding a field to the model.** A variant already says the
right thing — the reading survived, only the spelling moved. Encoding the spelling would be a lie
about where the information lives.

**Case is the same kind of information, and lives one step further out.** `syntax/SentenceCase.kt`
sits at the text boundary rather than in a normalization pass, because it moves nothing — it only
lowercases a letter Oracle templating guarantees is uppercase. It does that at *every* sentence start
in a line: the first word, the clause after each ability cost's `": "`, and the clause after each
full stop. Templates are therefore written mid-sentence throughout, and that is what lets `Activated`
slot `Steps.step` unchanged, and what lets one line hold several clauses, rather than either needing
a capitalized second copy of the effect vocabulary. If you find yourself wanting a capital inside a
template, the answer is almost certainly another sentence start this file should know about — the
full stop was added exactly that way, and the shock lands' `"If you don't, …"` had to be rewritten
mid-sentence in the same change.

## Ambiguity is a factoring signal

`AMBIGUOUS` is never resolved by picking a reading, reordering an alternation, or narrowing a rule
until the collision hides. Two rules that read one text into two models are a bad factoring, and the
fixes are structural:

- **Disjoint domains** — `drawOne` builds 1, `Cardinals.word` starts at 2. One printed form per
  model, nothing for the printer to choose.
- **`min` on a run** — a one-element list has no separator in it, so `separated(..., min = 2)` is
  what stops every single keyword reporting as grammar redundancy.
- **`alternate(...)`** — when both forms are real English and one is canonical.

Parsing returns *every* reading on purpose, so `oneOf` order is irrelevant and ambiguity has a
definition rather than a feeling. Keep it that way: an alternation whose order matters is a bug that
has not surfaced yet.

## Kernel mechanics worth knowing before you touch `syntax/`

| Thing | Why it is like that |
|---|---|
| `parseAt` memoizes, `parseHere` must not | Memo is keyed on (rule id, offset); that is what makes an all-readings parser affordable. |
| `ParseContext.parseCap` (64) | A span with more readings is a left-factoring bug, not genuine ambiguity, and is treated as a decline. |
| Left recursion is *reported* | It becomes a named decline, never a stack overflow — a grammar bug must not crash a corpus run. |
| `token` re-reads what it writes | The kernel cannot cross-check a leaf's two halves the way a template can, so `unparse` is verified against `read` on every call. |
| `furthest`/`expected` | The entire source of `assay explain`'s caret. Any new combinator must call `ctx.fail(pos, name)` where it gives up. |
| Declaration order inside an `object` | Initializers run in order; a rule referencing a later one reads a null out of a half-initialized object. Declare leaves first. |
| `alsoSpelled` shares the rule's closures | Two spellings of one model must not be two rules — a copied `build`/`match` pair agrees until someone edits one. The extra template is alternate by construction, and the *derivation* between the two spellings belongs to a grammar family (`Durations`), never here. |

## Adding a rule

1. Write it in `grammar/`, bidirectionally, through an SDK companion factory. Prefer a row in an
   existing family; if there is no family and this is the second of its shape, make one.
2. `just assay parse "<a card that uses it>"` — read the *verdict*, not just that it parsed.
3. `just assay-gate` — `MISMATCH` and `AMBIGUOUS` must stay **0**. Declines may go up or down freely.
4. `just assay-differential` — the only gate that catches reversible-but-wrong. A rise in
   `DIVERGENT` is the gate earning its keep, not a regression.
5. Add the surface form to the round-trip list in the matching test under `src/test/`.
6. If the rule reaches a `CardScript` slot the grammar could not previously produce, widen
   `CardFragment.merge` **and** the differential's completeness check — `MODELLED_SLOTS_NOTE` is the
   pointer between them, and the compiler will not remind you.

Three traps the kernel cannot catch for you:

- **A `match` half that quietly matches nothing** compiles, parses, and surfaces as a print mismatch
  far from its cause. The `every keyword rule can print what it parses` test exists for this; keep an
  equivalent meta-test for every new rule family.
- **Reversible but wrong.** "Elves" de-pluralizes to `Elve` and round-trips forever. Run the
  differential; it has already caught three of these.
- **A rule that prints a value it did not fully inspect.** See fail-closed matching above.

## Triaging the gates

- `MISMATCH`, `AMBIGUOUS`, and a non-invertible normalization pass fail the build. There is no
  acceptable non-zero value and no allowlist.
- A **divergence is classified**, as parser bug / card bug / fold — never left unexplained and never
  silenced to make a number look better. A divergence that turns out to be a bug in a hand-written
  card is the outcome worth the most.
- **The fold list (`Folds` in `gate/Differential.kt`) is reviewed, not grown.** Every entry stops the
  gate reporting something, so every entry has to state why it is not a difference — ideally in the
  SDK's own words. "They happen to agree today" is not a reason; two parallel implementations
  agreeing by accident is precisely what the gate should keep watching.
- **Scoping stays fail-closed.** A card is compared only where Assay reads *every* line, the text is
  the same text, the definition uses only modelled slots, and the lines fold into one card. Anything
  else lands in a named population bucket so the denominator stays visible. Widening a guard to raise
  the compared count is the gate lying to itself — it has happened three times, and each time it was
  found by running, not by reading.

## Scaling to the whole corpus

The method and its worked examples are in [`docs/grammar-lessons.md`](docs/grammar-lessons.md#scaling-to-the-whole-corpus);
read that section before picking a band. The rules:

- **Watch three numbers:** cards covered per rule, redundant readings, and the unchecked surface (folds,
  buckets, `alternate` rules, `canonical = false`).
- **Never optimize coverage directly.** Work the ranked decline list by cards blocked. A rule that unlocks
  one card and joins no family needs a stated reason.
- **Split declines by what is already implemented** (`just assay-report --implemented`): those are grammar
  gaps with a known answer; the rest may be SDK gaps, which are `add-feature` work.
- **Rank by the tail (`--rank tail`), then probe before writing anything.** Substitute a known-good prefix
  and re-parse; skipping the probe has overstated every band. Read `SHAPE` when the family is the whole
  line, `TOKEN` when the parse dies at offset 0.
- **A family dying at offset 0 may be an artifact of your own template.** Check the template first.
- **Keep the gate fast**, and measure before adding parallelism: other agents share the machine.
- **Regressions need a diff, not a total.** The verdict ledger is that diff.
- **One file per semantic family**, never per set or card. Dependencies are a DAG through each family's
  public entry `val`, only `Grammar.kt` combines families, rule names are unique and name their family,
  and every family gets the `every rule can print what it parses` meta-test.

## Compiler, explorer, verdict ledger, custom cards

Each has its own rules, loaded when you work there. **Read the matching file before changing one:**
[`compile/`](src/main/kotlin/com/wingedsheep/assay/compile/AGENTS.md) (also custom cards),
[`explore/`](src/main/kotlin/com/wingedsheep/assay/explore/AGENTS.md),
[`bake/`](src/main/kotlin/com/wingedsheep/assay/bake/AGENTS.md).

## Style

The KDoc in this module is unusually dense on purpose: **every non-obvious rule states why it is not
simpler.** That is the convention, not decoration — the alternative is a future agent "cleaning up" a
deliberate asymmetry (the singular/plural split, the enumerated type list, the omitted
`EachOpponent` spelling) and reintroducing an ambiguity the corpus took a full run to surface. If you
cannot write that paragraph, the rule is probably wrong.

Otherwise: pure functions, immutable data, no reflection, no mutable global state, `object` per
topic, rules as `val`s. Nothing in `grammar/` should need a comment explaining *what* it does.

## Commands

Run through `just`, never raw `./gradlew` — the recipes hold the machine-global build semaphore.

```bash
just assay parse "Serra Angel"      # normalized lines + the SDK model each parses to
just assay explain "Wall of Omens"  # the same, with a caret on the token a decline died on
just assay-gate                     # touchstone over the corpus; exit 1 on a bug
just assay-gate --limit 2000        # fast smoke run while iterating
just assay-report --top 40          # the same numbers, always exit 0 — the SDK gap report
just assay-report --rank tail       # …keyed on the parse's tail, with the sole-blocked count
just assay-report --rank tail --tail-words 4   # re-measure the tail's one design parameter
just assay-differential             # Assay's readings vs. the hand-written cards
just assay-explore                  # all of the above in a browser, on the live grammar
just assay-bake                     # re-bless the whole-card verdict ledger (own commit; read the diff)
```

Unit tests are Kotest string-spec under `src/test/kotlin/com/wingedsheep/assay/`, named for the
property they assert rather than the method they call.
