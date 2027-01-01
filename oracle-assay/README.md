# `:oracle-assay` — Argentum Assay

A first-party Oracle-text parser: Scryfall JSON in, `mtg-sdk` models out, with a grammar where every
rule is written in both directions so it proves itself against the whole corpus without a human
reading the output.

Design: [`docs/oracle-assay.md`](../docs/oracle-assay.md) · Build order:
[`docs/plans/oracle-assay.md`](../docs/plans/oracle-assay.md)

**Phase 1 is implemented: the kernel, invertible normalization, the touchstone gate, and a grammar
covering vanilla cards and keyword-only abilities. The differential gate is live** over the class the
grammar reads whole, and the first band of the pipeline family is in — cardinals, a filter and target
vocabulary, the one-verb spell effects (draw, destroy, exile, tap, untap, return to hand), the counted
verbs (life, scry, surveil, damage, pump) and the **trigger prefix** — the event triggers and the step
triggers ("When ~ enters, …", "At the beginning of your upkeep, …"), which is where the differential
started comparing whole *abilities* rather than keyword lists, and where it found its first bug in a
hand-written card. The **land band** followed — mana abilities and "~ enters tapped." — the first
family where whole-card coverage moved with line coverage, because a land is a one-to-three-line card
and those are the two sentences on it. The **aura band** followed: `Enchant <filter>` and the
attached-permanent statics, which opened `staticAbilities` — the largest `CardScript` slot the
differential could not see into, and the one every later static family lands in.

The most recent work is **the later clause** — the tail ranking's number-one family, keyed `.`,
back at the top eighteen months of bands after it was first cleared, and this time it was one word:
the **subject**. A clause vocabulary written once and instantiated per anaphor position
(`SelfSteps.retargetable`) had a *later* position that was not an instantiation at all —
`Continuations` was five printed sentences somebody had written out by hand — and four of its zone
verbs spelled the pronoun as literal template text rather than as a slot. So "Untap **it**.",
"Regenerate **it**.", "**It** gains vigilance until end of turn." and "Exile **~**." had no rule,
and 123 of the family's 216 lines were complete Oracle sentences dying on their own full stop.
Closing it is a **deletion**: the pronoun position becomes one more instantiation of the shape, the
`pronominal` flag disappears, and `Combat`'s hand-written "that creature" table goes with it
(**+127 whole cards**, 8,992 → 9,119 in the ledger; the family fell from 213 cards / 129 sole to
124 / 80). Two findings travel. A run that reads the target slot **without declaring one** now
refuses — a dangling anaphor is not a model — which is what let the pronoun take the whole
vocabulary instead of the subset nobody had misread yet. And `~` is not one object: inside the
quotes a *granted* ability is printed in, CR 201.4 makes a reference **by name** the card that
printed the ability and "this creature" the permanent that gained it, so normalization now keeps the
name as its own token there. `Normalizer`'s KDoc had asserted "the rules that read `~` must not treat
it as authoritative inside a quoted ability. Nothing in the grammar does" — true only until a rule
read the clause, and Ninja's Kunai and Deconstruction Hammer were already being read as the equipped
creature sacrificing and bouncing *itself*. See [the later clause](#the-later-clause).

Before it came **the linked-exile band** — three more Innistrad: Crimson Vow cards
implemented by hand (Cemetery Gatekeeper, Cemetery Protector, Cemetery Prowler) with the grammar
extended until Assay read each whole (**+3 whole cards**, 9,228 → 9,231, differential unchanged at
51). It is the smallest band here by card count and the one whose finding travels furthest, because
its construct **is not on a line**. CR 607 makes "Exile a card from a graveyard." *linked* to a later
ability that says "the exiled card", the SDK carries that fact twice — on the read
(`EffectTarget.LinkedExiledCard`) and on the move (`MoveCollectionEffect.linkToSource`) — and
only the read is printed. Every previous derivation of that shape reads one field off another inside
one line; this one cannot, so it moved out to the **fold**
(`CardFragment.deriveExileLinkage`, called by both the differential's merge and `CardCompiler`).
Writing its trigger half also found a live engine gap rather than a grammar one:
`EventPattern.LandPlayedEvent` had no `player` axis, so "whenever **a player** plays a land" was
inexpressible, and `TriggerContext.fromEvent` had no branch for the event, so every land-play trigger
resolved with a null "it" and a null "that player". See
[the linked-exile band](#the-linked-exile-band).

Before it came **the becomes-tapped trigger and the invariant plural** — a band picked off
Lorwyn's backlog, which has no `backlog/sets/` entry at all. Five cards were implemented by hand
(Drowner of Secrets, Fallowsage, Judge of Currents, Veteran of the Depths, Merrow Commerce) and the
grammar extended until Assay read each whole (**+42 whole cards**, 9,149 → 9,191). Two findings
generalize. **A family the SDK factored correctly can still have no rule at all**: `BecomesTapped`,
`BecomesUntapped` and the `becomesTapped(binding, filter)` factory have been in `mtg-sdk` since the
tap-event atom and 26 hand-written cards use them, yet all 158 corpus lines printing "becomes
tapped"/"becomes untapped" declined on the word after "Whenever" — four rows closed it. And **a
pattern can require a letter English does not always add**: `Primitives.pluralSubtype` tokenizes on a
trailing "s", so "Merfolk", "Kithkin" and "Myr" were unreachable in *both* directions, and this
file's own write-off ("widening it would give every bare singular subtype a second reading") was
right about widening and wrong that widening was the only move — nine *named* words are not a
widened pattern. Its differential half found one card bug, and found it the interesting way:
Deepchannel Duelist spells one printed noun two ways inside one card, and had never been compared
because the other line declined. See
[the becomes-tapped trigger and the invariant plural](#the-becomes-tapped-trigger-and-the-invariant-plural).

Before it came **a second pass on that same set** — four more Innistrad: Crimson Vow cards
implemented by hand (Aim for the Head, Change of Fortune, Crawling Infestation, Sanguine Statuette)
with the grammar extended until Assay read each of them whole (**+140 whole cards**, 8,872 → 9,012,
for six families). Three of its findings generalize. **Mill had no effect clause at all** — the verb
was readable as a cost and as Dreamborn Muse's "where X is …" amount, and "Mill two cards." was
blocked on nothing but the missing rule, so one family was 93 cards. **A trigger restriction is a
layer over the prefix**: "…during your turn" narrows *when the event counts* (CR 603.2), which is
`triggerRestriction` and not the intervening-if the engine re-checks on resolution, and because it
sits inside the `when` clause it is spliced between prefix and effect rather than wrapped around the
sentence — so every one of the file's prefixes inherited it at once. And **a turn tally has two
printed noun phrases for one value**, which makes it a table rather than a pair of constants: a row
whose two spellings disagreed would round-trip byte-perfectly and mean a different card. Its
differential half found **eight card bugs, five of them one shape** — "Whenever you sacrifice a
Blood token" modelled as the *batch* trigger, where CR 603.2c makes the singular wording
per-permanent. See [the second set-backlog band](#the-second-set-backlog-band).

Before it came **three cards' worth of grammar** — the first band picked not off the tail
ranking but off a *set's* backlog, which is a different question and gave a different answer. Three
Innistrad: Crimson Vow cards were implemented by hand, and the grammar was extended until Assay read
each of them whole: the Doran static, the counted entry, and the quantity anaphor "that many"
(**+21 whole cards**, 8,618 → 8,639). Two of its findings generalize. **A quantity anaphor is a
cascade instance, not a count** — "create that many Blood tokens" names the damage the trigger just
reported, and the corpus prints the same three words after at least six different antecedents, so a
row in `Tokens.counts` would have round-tripped byte-perfectly and meant a different card on forty
lines; the answer is `Steps.damageStep`, a third `Cascade` beside the source and filtered-trigger
ones, and every further antecedent is one line of `Steps` each. And **the printer is chosen by
domain, not by frequency**: "…for each other creature you control" and "…where X is the number of
other creatures you control" are one model, so the rule that can print the *whole* of
`Amounts.count` stays canonical and the new family is an `alternate` — which is what let 21 cards
start being read without moving a single card off its existing round trip. Its differential half
found one card bug, and it is the shape this file keeps recording: Squad Captain was an unreviewed
`mtgish-tooling` render counting `Creature.attacking()`, so it entered as a plain 2/2 on every
main-phase cast. See [the set-backlog band](#the-set-backlog-band).

Before it came **the mana spend restriction** — "Spend this mana only to cast creature
spells.", the tail ranking's top family at **116 cards, 64 of them solely, over 118 lines**
(**+58 whole cards**, 8,748 → 8,806) — and it is the band whose construct turns out **not to be a
sentence at all**. Every printed instance is a second sentence after an "add …" clause, and what it
denotes is the `restriction` field on that clause's effect, so it has nowhere to go in a `Steps` run:
a run member is a `CompositeEffect` element, and this is not an effect. The rule therefore spans both
sentences, on the *clause* rather than on the activated ability — which is what made it cheap, because
the five positions that print those two sentences (an ability's colon, a trigger's comma, a loyalty
`+1:`, a bare spell, a granted ability's quotation marks) all slot `Steps.step` and inherited it
without being told. The axis it reads **cannot be a `Filters` slot**, and that is a fact about the SDK
rather than a gap: `ManaRestriction` is a closed vocabulary of *spend contexts*, and a spend context is
not a set of objects — so the grammar becomes the same product the SDK is, over the card type, the
subtype, the mana-value floor and eleven parameterless atoms, with `AnyOf` as the join. Its
**declared empty cell** is where the touchstone earned its keep: `CreatureSpellsOnly` owns "cast
creature spells" (15 hand-written cards to 0), and the first gate run reported exactly one ambiguity
because that atom also stands in for the creature cell *inside the join* — a declared hole has to be
declared everywhere its value can appear, not only in the rule that owns it. And the probe pulled in
two neighbouring families, one of which was a defect rather than missing work: the plural any-colour
clause was spelled "add {n} mana of any color" where Oracle prints "of any **one** color" 63 times to
3, so the rule had been reading the three oddities and declining the sixty-three cards. See
[the mana spend restriction](#the-mana-spend-restriction).

Before it came **the combat restriction** — "can't be blocked", the tail ranking's top
family at **122 cards, 79 of them solely, over 122 lines** (**+93 whole cards**, 8,653 → 8,746) — and
it is the band where the ranked construct turned out to be one the grammar had *already read three
times*, each time frozen into a whole sentence. `Grammar.flagLine` read "~ can't be blocked." as a
line with no subject; `Statics` read "~ can't be blocked by black creatures." about the source only;
`Steps` read "target creature can't be blocked this turn" as one requirement shape. Three rules
covering three of the twenty-odd combinations Oracle prints, and the three that existed were the
three somebody's card had needed. `mtg-sdk` had already factored it correctly — every `CantBeBlocked*`
static carries the affected set as one `GroupFilter` and differs only in what it forbids — so the fix
is that the grammar becomes the same **product**: a subject (the source, the attached permanent, a
plural noun phrase) crossed with a restriction, in both slots the SDK gives it. Its own findings are
two. The **one hole in the product is deliberate**: the source's bare form is an `AbilityFlag` in 19
hand-written cards against 6 that write the static, so a source-scoped bare row would be a second
rule for one text — and that hole is exactly what had put a silently inert evasion on three
attachments, because `flags(AbilityFlag.CANT_BE_BLOCKED)` lands on the *Aura*. And the family's
biggest remaining sub-band **is not this family's work**: 31 lines carry an "as long as …" clause and
look like 19 cards, but substituting a readable conditional finishes **2 of 29** — the payload is the
condition vocabulary, and saying so is the product. See
[the combat restriction](#the-combat-restriction).

Before it came **the card's mana value** — "search your library for a creature card **with
mana value 3 or less**", and the construct the tail ranking named was not what was blocking it. The
grammar had read "creature with mana value 3 or less" since the counting band; what it could not read
was the same clause **one word to the right**, because every card-position rule spelled the head noun
in its *own* template — "return target `{filter}` **card** from your graveyard" — which puts "card" in
the sentence and freezes the noun phrase at its type. A suffix clause attaches behind a head noun, and
in card position there was no head noun inside the phrase to attach behind. So `card` became a
**layer**, and its place in the cascade is the finding: the layers above it are modifiers English
writes in front of a head noun and the layers below it are clauses English writes behind one, which
means a position that prints a head noun splits the cascade in exactly one place and every suffix
layer — keyword, power, mana value — reaches card position without being told. The qualifier itself is
a 3×3 table with two *declared* empty cells, whose word order is decided by the value beside it:
English postfixes a comparison to a numeral ("3 or less") and prefixes it to a clause ("less than or
equal to the number of lands you control"), and equality's postfix form is the **empty string**. Then
the residue named a defect one layer over and paid again — `controlledBy` had been the cascade's
*outermost* layer, printing "creature with mana value 3 or less an opponent controls" where Oracle
writes the controller clause first by a wide margin, so the grammar was reading the rare order and
declining the common one. Its differential half found card bugs in both directions, most of them one
misreading: **"mana value N or less" implemented as "fetch N cards"**.
See [the card's mana value](#the-cards-mana-value).

Before it came **Bloomburrow's second pass** — the set read again after the
[Bloomburrow band](#the-bloomburrow-band) left it at 60 of 280, and the first band aimed at a set
that already has one. It is **rows in six existing families and no new machinery**, which is what a
second pass on a set is supposed to cost: `Triggers.you.expends(n)` as the first trigger prefix whose
event carries a *number*, the two life-change trigger specs, the five life-state conditions
Bloomburrow's Bats check, and the two "each opponent" clauses that pay them off. The set went
**69 → 83 cards** and the corpus **8,364 → 8,516** — the disproportion is the point: "each opponent
loses 2 life" and "~ deals 2 damage to each opponent" are Bloomburrow sentences and 600-odd cards'
sentences, so a set-shaped pick paid corpus-wide. It found **four card bugs**, three of them one
shape (a bare tribal noun typed as `IsCreature`), and it declined the set's largest family on
purpose: gift's printed line means two different models depending on whether the card is a permanent
or a spell, and the line grammar cannot see a type line. It also closed the two **forage** findings
the same section had been carrying — a missing `ForagedEvent` (now `Triggers.you.forages()`,
emitted from the cost resolver *and* from a marker inside the effect form) and a genuine rules bug
in Treetop Sentries, which spelled its printed "If you do" as CR 603.12's reflexive trigger. See
[Bloomburrow's second pass](#bloomburrows-second-pass).

Before it came **the chosen count** — "sacrifice **any number of** creatures", the tail
ranking's fourth family at **123 cards, 83 of them solely, over 123 lines**, and the first band
picked off that ranking whose probe came back *empty*: substitute a known-good cardinal for the
family's own span and **three of 123 lines get further, and no whole card does**. That is the
product. A family that is a *position* measures its payload, and the payload here is one construct
printed in every line the substitution failed on — "then draw **that many** cards", "for each
creature sacrificed **this way**", "~ deals **that much** damage", **1,118 declined lines** of it
corpus-wide. So what shipped is the count itself, in each position the SDK has a distinct value for
it — never a slot in the counted rules, because it is `TargetRequirement.unlimited` in one,
`CostAtom.VariablePermanents` in another and `SacrificeEffect.any` in a third — and the family fell
to **77 cards / 52 sole / 77 lines** and off the top of the table, because 46 lines stopped dying on
the count and started dying on what is actually blocking them. Its own finding is one line long:
"Remove any number of charge counters from ~" is the *same* cost value as "Remove X charge counters
from ~", so it is a second surface on one rule rather than a second rule, and that `alsoSpelled`
moved seventeen lands onto a single remaining sentence. See [the chosen count](#the-chosen-count).

Before it came **the dynamic counter count** — "~ enters with **X** +1/+1 counters on it.",
the tail ranking's third family at **125 cards, 58 of them solely, over 125 lines** (**+19 whole
cards**, 8,344 → 8,363), and the band where the finding was which generator a family had never been
through. `Steps.countedStepPair` gives a quantity its `equal to …` sibling from one call site, and
every counted verb in the grammar had been through it except the three counter positions — because
`AddCountersEffect.count` is an `Int`, while `Effects.AddDynamicCounters` sat in the SDK with no caller
here. So the count became two rows over three surfaces, the two clause spellings are one rule under
`alsoSpelled`, and the bare `X` is offered to the **enters** position only: a replacement resolves
inside its own spell so the context is live, while a step is lifted by `Triggers` and cannot know. The
differential then found the same shape one level down — a dies trigger reading the source's *live*
counter tally, which is zero by the time it resolves — and it got the same fail-closed answer. See
[the dynamic counter count](#the-dynamic-counter-count).

Before it came **the functional zone** — "Return ~ from your graveyard to your hand.", the
tail ranking's biggest family by the column that decides work — **131 cards, 74 of them solely, over
131 lines** (**+94 whole cards**, 8,250 → 8,344), and the band where a printed phrase turned out to fill two SDK fields at
once. "From your graveyard" is a resolution guard on the effect *and* the zone the ability functions
in, and it was the second one that blocked every line: an ability whose activation zone was not the
battlefield could not print, whatever its effect clause said. Carrying the zone up from the clause
does not work — the trigger members print the move inside a gate — so **CR 113.6m** derives it
instead, off the cost and the effect, with its "unless the trigger condition put it there" clause
implemented because that clause is the Ojer cycle. The rest is one SDK type's product: a move table
whose rows spell the whole verb-to-destination span (English agrees on the *pair*), a placement rider
and a counter rider, each with a genuinely empty row. Its differential half is the sharper half —
eighteen shipped cards were missing the guard, and five of them could not have written it: the facade
that exists to carry it had a frozen `tapped` parameter, so "…to the battlefield **tapped**" had to
reach past it. See [the functional zone](#the-functional-zone).

Before it came **the final period** — the top family of the tail ranking, and the one that
turned out not to be a construct at all. Keyed on the parse's tail, `.` blocked **179 cards, 87 of
them solely, over 181 lines**: complete Oracle sentences that died on their own full stop because a
rule had written something *omissible* into its template as required text. Three different causes,
three fixes, **+48 whole cards** (8,186 → 8,234), and the family fell to **99 cards / 41 sole / 101
lines** — from first on the ranking to eleventh. The three: a **rider** written into four rules'
templates, so "Sacrifice ~." was only ever readable as the front of "sacrifice ~ unless you pay {2}";
a **layer with no empty row**, where five families each froze a different row of the same
where-clause ("for each artifact **you control**" against "for each creature **on the battlefield**"
against the bare "for each attacking creature"); and a **fail-closed fold whose write-off had
expired**, refusing every line whose two clauses each declared a target because the grammar minted one
slot name — with the generator that fixes it sitting unused in `Targets` since the Legions band.
See [the final period](#the-final-period).

Before it came the **target quantifier** — "Destroy **up to one** target creature.", "Exile
**up to three** target creatures.", "Destroy **up to X** target artifacts." (**+75 whole cards**), the
family the ranking had been naming from five directions at once. Everything English prints in front
of the word "target" is now a **six-row table** rather than a word inside each verb's template, and
the reason it is a table and not a slot is the noun behind it: "up to one target **creature**" and "up
to two target **creatures**" disagree in number, so a quantifier that could be slotted would leave the
noun's number undetermined. What the table buys is the thing the old hand-copied shapes had already
lost — "tap up to three target creatures" was written and "destroy up to three target creatures" was
not, on a grammar that read both halves of that sentence. Six families slot it — four of them
sentences that never had a quantifier before, two of those taking only the rows whose plural is a
plural *noun* rather than a different sentence — and the ranking's "up to one …" row fell from
**174 cards to 17**.
See [the target quantifier](#the-target-quantifier).

Before it came the **trigger join** — "When ~ enters **and** whenever you cast a spell with
mana value 5 or greater, draw a card." (**+6 whole cards**), the top row of the tail ranking and the
band whose *measurement* was the finding. Two `when` clauses, one payoff, two abilities: the same
model [the entry band](#the-entry-band)'s five-row table produces, reached the opposite way, because
here each half repeats its own trigger word and so is a complete clause drawn from the same
vocabulary. So the prefix became a **value** — one `Prefix` per printed `when` clause, one
`sentence(prefix)` per trigger rule, and one alternation the join slots twice — and every trigger
family the grammar learns is a legal half of it without being told. What that split also moved is
where a *decline* lands: the ranking's number-one family, 177 cards on a prefix the grammar could
already read, was an artifact of the whole clause being one template literal, and it dissolved.
See [the trigger join](#the-trigger-join).

Before it came the **step-trigger band** — "At the beginning of **each opponent's end
step**, …" (**+3 whole cards**, and the "At the beginning …" decline family from 197 cards to 20).
`dsl.Triggers.<player>.beginningOf(step)` is the SDK's one language for a step trigger and the
grammar was calling its frozen constants — thirteen whole-prefix rules, one per printed sentence — so
[`Phases`](src/main/kotlin/com/wingedsheep/assay/grammar/Phases.kt) makes it the product it already
was: a step noun, a whose-turn layer that is `Player.possessive` rather than a table copied here, and
the three frames English prints. Its number is the small one on purpose. A family at the *front* of
its line measures its payload, and the ranking now names that payload — "sacrifice ~." as a bare step
leads the table it inherited, with the triggering player as a subject and the delayed trigger behind
it. See [the step-trigger band](#the-step-trigger-band).

Before it came the **entry band** — "When ~ enters …" and "As ~ enters, …", the tail
ranking's top two families, taken together because they are the two halves of one moment
(**+26 whole cards**). Its two pieces are the same lesson read off two different SDK types. The
trigger half is a *join*: Oracle writes "When this creature enters **or** dies, …" and the SDK writes
two abilities, so the existing `pairedTriggerRule` — one rule, for "attacks or blocks" — became a
measured five-row table plus two older spellings, and "~ enters or …" fell from 183 blocked cards to
**21**. The replacement half is a *product*: `EntersWithChoice` calls itself "a single parameterized
type" and the grammar was calling it with every parameter frozen at two of them, so eight noun
phrases, a chooser slot and a bounded number replaced two constants. The band's own finding is the
one it deliberately did not fold — `EventPattern.AnyOf` is a second SDK spelling of the join that
three cards use and sixty do not. See [the entry band](#the-entry-band).

Before it came the **batch-trigger band** — CR 603.2c's "one or more" (**+30 whole cards**),
which was the decline table's number-one family by every column: 355 cards blocked, 140 of them
solely, 359 lines. Its lesson is about what a band is *worth*: the probe cut the headline to 89 lines
and 35 cards, because what follows a batch trigger is overwhelmingly "that many", "them" and "those
creatures" — the batch **collection**, which is the band this one identified and did not write. Its
own machinery is two things: a third instantiation of the `Filters` cascade, because these events
fold an absent controller predicate to "you control" and so the controller clause belongs to the
sentence; and the "This ability triggers only once each turn." rider, one rule on the *ability* that
reaches every trigger family and immediately exposed five card bugs. See
[the batch-trigger band](#the-batch-trigger-band).

Alongside it, one row further down the same ranking, came the **fronted duration** — "Until end of turn, target creature gets +3/+3."
(**+4 whole cards**), and it is the band whose *measurement* is the product. It is the second family
on the tail ranking, 265 cards blocked and 189 sole-blocked, and moving the duration to the back of
its own 266 declined lines finishes **five** of them: everything behind that opening clause is a
construct nobody has written yet. So what shipped is the position — one kernel capability
(`PhraseBuilder.alsoSpelled`), one derivation ([`Durations`](src/main/kotlin/com/wingedsheep/assay/grammar/Durations.kt)),
and one line on each of thirteen durational rules — and the four bands the measurement named are the
work. See [the fronted duration](#the-fronted-duration). The two bands are worth reading together:
each is a top-of-the-ranking family whose probe said the payload behind it, not the family itself,
is where the work is.

Before them came the **prevention band** — "Prevent all combat damage that would be dealt this
turn." and everything the same SDK type can say (**+75 whole cards**). It is the top-of-library
band's lesson on an `Effect` rather than on a `Patterns` recipe: `PreventDamageEffect` calls itself
"a single parametrized type that can express any combination" of six fields, and the grammar was
holding two whole-sentence rules whose own KDoc said they "share nothing but the verb". They share
every word except the ones the fields name, so the family is their product — a quantifier, a kind of
damage, three clause frames, a recipient vocabulary, and a source *layer* that owns one field and
strips exactly it. See [the prevention band](#the-prevention-band); it also found the whole-line
probe overstating by a third for a new reason, and its own redundancy report found the rule it had
just generalized.

And before that the **conditional-tapped-entry band** — the lands that enter tapped *unless*
something is true (**+57 whole cards**), which is the same lesson again with a twist worth
remembering: the rule had been written off in `Replacements`' own KDoc for want of a condition
vocabulary, and the spell-cost band had built one without anyone re-reading the write-off. See
[the conditional-tapped-entry band](#the-conditional-tapped-entry-band).

Before it came the **top-of-library band** — how many cards you see, what you keep, and
where the rest go (**+87 whole cards**). It is the cost band's lesson applied a third time, and the
first one where the grammar got *smaller*: `Patterns.Library` had published these sentences as
recipes whose parameters are exactly the words that vary, and the grammar was calling them with every
parameter frozen — so four whole-sentence rules became one three-layer vocabulary, and
"…and the rest on the bottom of your library in any order" stopped being a rule nobody had written.
It is also the band that put `SelectFromCollectionEffect` under the differential for the first time,
and every card it newly compared that disagreed was wrong: see [the top-of-library
band](#the-top-of-library-band) for the eleven, one of which had been drawing all four cards it was
told to look at.

Before it came the **counting band** — *how many*, as one vocabulary and the three places a
card puts it (**+109 whole cards**). It is the cost band's lesson applied to a second SDK type:
`DynamicAmount` is the one language for a number the game works out, and the grammar was holding a
three-row count plus seventeen bespoke clauses restating one verb each. It is also the first band
whose reading lands **outside `CardScript`** — a characteristic-defining ability is the value behind
the printed `*`, so the fragment grew a stat slot and the compiler is where the header's star and the
text's definition finally meet. See [the counting band](#the-counting-band); it found six card bugs,
one of them a Revenant counting the battlefield where its text says graveyard.

Before it came the **modal band** — "Choose one —" and the rows under it (**+137 whole
cards**). It is the first band whose main change is *outside* `grammar/`: a bullet is a continuation
of the line above it, so a modal card's rows are one ability rather than four, and that is
normalization's job — the one join whose inverse is free, because the joined line carries its own
newlines. The grammar half is small and multiplicative: a modal block is a **clause position** rather
than a line, so the 204 cards that print the header inside a trigger or after an activation cost cost
nothing beyond the 446 that print it alone, and a *mode* is one whole sentence from the enclosing
cascade. See [the modal band](#the-modal-band) below; it found eight card bugs — two faking "one or
both" as a third mode, one board wipe destroying one permanent at a time — and all eight are fixed in
the same change.

Beside it came the **spell-cost band** — what a spell costs, and what changes it. It is
the first band picked by the probe *against* both other rankings agreeing, and it delivered
**+126 whole cards** from one sentence read as three vocabularies: whose spells,
by how much, and under what clause. See [the spell-cost band](#the-spell-cost-band); it also closed
a reversible-but-wrong reading of every intervening-if whose consequence is more than one clause,
and it leaves the largest single SDK finding this module has produced — `CostReductionSource`'s five
`FixedIf…` cases restate `CostGating.OnlyIf`, and the corpus is split down the middle between them.

The two were written in parallel off the same 7,451 and compose without overlapping: **7,714 cards**
read whole between them.

Before it came the **cost band** — what you pay, everywhere you pay it. It is the largest
single delivery a family has made here (**+274 whole cards**, 7,177 → 7,451) and the first one that
needed no new grammar *machinery* at all, only a refactoring: `CostAtom`'s own KDoc calls itself
"the one cost language", and the grammar now reads it that way round — one `Phrase<CostAtom>`
vocabulary lifted into an activated ability's cost and into a spell's additional cost, instead of
two vocabularies over the same English. See [the cost band](#the-cost-band) below; it also found
three hand-written cards whose noun phrases were wrong inside a cost, where nothing had ever looked.

Before that came the **spell-cast band** — "Whenever you cast a noncreature spell, …" — which
gives the grammar its first noun phrase for a *spell* rather than a permanent, and was the largest
single family left in the corpus by the honest ranking: 504 cards declined on nothing but a
spell-cast trigger, against 263 for the next one. See [the spell-cast band](#the-spell-cast-band)
below; it is also where the ranking method itself changed, from the token a line died on to the
**tail** the parse could not read. Then the **Bloomburrow band** — the first set picked *because*
its cards are already implemented, so every decline was a grammar gap with a written answer.

Before it came the **counters band**, the first one picked by *ranking the backlog* rather than by
picking a set: `just assay-report --implemented` said 656 cards with a hand-written golden decline
on nothing but a counter sentence, the largest sole-blocked family in that population. See
[the counters band](#the-counters-band) below.

Before that came the **Legions band**, the second set read end to end and the first *hard* one: `just assay-gate --set LGN` reads **145 of Legions' 145 cards**. Legions is every-card-a-
creature, so it is a set made almost entirely of the things Portal had none of — morph payoffs,
tribal lords, granted abilities, amplify, counted variables — and reading all of it took nine new
families rather than nine new rules. See [the Legions band](#the-legions-band) below.

Before it came the **Portal band**, the first one measured against a whole *set* rather than against
a rule family: `just assay-gate --set POR` reads **200 of Portal's 200 cards** end to end. Getting there was not two hundred rules — it was the machinery a set needs before any of its
cards can be read whole. **A line is a sequence of clauses**, so a card printing two sentences reuses
the effect vocabulary twice instead of restating it capitalized; **a noun phrase is a layered cascade
in two grammatical numbers**, so "black creatures you control" and "creatures with power 2 or
greater" are compositions rather than rules; **two anaphors** ("that creature", "it") are separate
vocabularies because they point at different objects; and **three restriction vocabularies** —
casting, activation, additional costs — reach the `CardScript` slots that say when a card may be
played rather than what it does. Nearly everything else was rows in those lists. Whole-corpus
coverage went from 3,004 cards to 4,287 in the same change, which is the argument for picking a set
as the target rather than picking the number.

Assay has superseded `:mtgish-tooling`, which is deprecated. Assay is **not a runtime card loader** and never will be — with one carved-out exception,
the [custom-card sandbox](#the-compiler-and-the-custom-card-sandbox), which compiles a *pasted* card
for a dev-gated Scenario Builder session and never touches the corpus.

## Commands

```bash
just assay parse "Serra Angel"      # normalized lines + the SDK model each parses to
just assay explain "Wall of Omens"  # the same, with a caret on the token a decline died on
just assay compile "Serra Angel"    # the reading as a whole CardDefinition (JSON on stdout)
just assay compile --file card.json # …from a pasted Scryfall object — the custom-card path
just assay-gate                     # the touchstone over the whole corpus; exit 1 on a bug
just assay-report --top 40          # the same numbers, always exit 0
just assay-report --scope           # restricted to Phase 1's own target class
just assay-report --implemented     # restricted to cards that already have a golden — the *grammar* backlog
just assay-report --set POR         # restricted to one set — every card *printed* in it
just assay-report --rank tail       # declines keyed on the parse's tail, with the sole-blocked count
just assay-differential             # Assay's readings vs. the hand-written cards
just assay-explore                  # all of the above in a browser, on the live grammar
just assay-bake                     # re-bless the whole-card verdict ledger (see below)
just assay corpus --refresh         # re-download the Scryfall Oracle bulk (~24 MB, cached 7 days)
```

The corpus is Scryfall's `oracle_cards` bulk file, cached at
`~/.cache/scryfall/_bulk-oracle-cards.jsonl.gz` — the same directory `scripts/card-status` and
`:mtgish-tooling` use, under a `_bulk-` prefix that cannot collide with a set code. Scryfall serves
it as gzipped JSONL, so it streams a card at a time.

**`--set` is membership, and it has to be.** One object per Oracle ID means each card carries a
single *representative* printing, so its `set` field says which printing Scryfall shows it under —
not which sets it was printed in. Filtering on that field showed **53 of Portal's 200 cards**: Blaze
is shown as `bbd`, Raise Dead as `w17`, Wild Griffin as `cn2`, and Portal's own reprints of older
cards are credited to the older set, so a set loses cards in both directions. `--set` and the
explorer's set box therefore ask Scryfall for the set's card list and join on Oracle ID
(`corpus/SetMembership.kt`), cached per set at `~/.cache/scryfall/_setlist-<code>.tsv`. Per set
rather than one global index because the filter is always one set at a time — a `default_cards`
Oracle-ID → sets map costs a 77 MB download to answer a ~200 KB question. A set that cannot be
resolved matches **nothing** and says so; degrading to the whole corpus would be a report lying about
its own population. The Set *column* still shows the representative printing, and is labelled as such.

## Where things are

```
syntax/     Phrase kernel — templates, slots, both directions, memoization, the parse cap
normalize/  Scryfall text -> canonical ability lines, every pass with its inverse; reminder glosses
corpus/     the Scryfall Oracle bulk: download, cache, stream; per-set membership for `--set`
grammar/    the rules, by topic — Primitives, Keywords, Cardinals, Conditions, Filters, Spells,
            Targets, Steps, Continuations, Triggers, Mana, Costs, Activated, Replacements, Statics,
            Restrictions, and the effect-topic files Library, Hand, Combat, Graveyard, Stack,
            SelfSteps
            Filters is the noun phrase for a permanent and Spells the one for a spell — same
            GameObjectFilter, different head noun, disjoint positions
            Steps is the clause vocabulary and the sentence/sequence machinery every other file
            slots into; Activated is the cost-colon-effect sentence; Statics is the continuous-
            ability slot; Restrictions is the three "when may this happen" vocabularies;
            SelfSteps is the clause vocabulary written once and instantiated per anaphor
            position; Continuations is the *later*-clause instantiation of it plus the handful
            of clauses that have no source-side twin
gate/       the touchstone, the fineness report, the differential
compile/    a whole reading as a CardDefinition — the custom-card sandbox's engine
explore/    the browser UI — a loopback HTTP server over the live grammar and both gates
cli/        assay parse | explain | compile | gate | report | differential | explore | corpus
```

`syntax/`, `grammar/`, `normalize/` and `compile/` (plus `mtg-sdk` and the card validator) are also
compiled to Kotlin/Wasm by the standalone browser checker in [`browser/`](browser/README.md). Keep
them free of JVM-only APIs; the `assay-wasm` CI job fails when one slips in.

## The three things that make this different

**The grammar runs backwards.** A rule registers `build` (text→model) and `match` (model→text)
together, and a canonical rule *cannot be constructed* with only one of them. That buys the gate:

```
print(parse(normalize(t))) == normalize(t)      // or: declined, and counted
```

**There is no Assay IR.** Rules parse straight into `mtg-sdk` types through the SDK's own
companion factories. So "can Argentum express this?" collapses into "did it parse?", and a decline
names a missing capability in Argentum's own vocabulary rather than in a third ontology's.

**Declining is success.** Unparseable text is counted and ranked by cards blocked, never
approximated. The bottom of the fineness report is a continuously-updated SDK gap report.

## Reading the verdicts

| Verdict | Meaning |
|---|---|
| `ROUND_TRIP` | Printed back byte-for-byte. |
| `VARIANT` | An alternate spelling normalized to the canonical one; reparsing the printed line gives the identical model, so nothing was lost — only the spelling moved. |
| `MISMATCH` | Printed something the grammar does not read back the same way. **A bug. Must be 0.** |
| `AMBIGUOUS` | Two rules, two different models, one text. **A bug. Must be 0.** Never resolved by picking one. |
| `DECLINED` | Not covered. Counted, ranked, and named — not a bug. |

`MISMATCH`, `AMBIGUOUS`, and a non-invertible normalization pass are what `just assay-gate` exits
non-zero on. Declines are not failures.

## Phase 1 results (whole corpus, 2026-08)

```
Cards assayed                    34882
Ability lines                    64753  (37998 unique)

Round-trips byte-exact           27214   420.3‰ (42.0%)
Alternate spelling normalized    1639
Declined                         35900
Ambiguous — distinct readings    0
Print mismatch                   0
Normalization not invertible     0
Full inverse not reproduced      0
Redundant readings (same model)  0

Cards fully covered              8746 / 34882   250.7‰ (25.1%)
Vanilla + keyword-only cards     1445 / 1713   843.5‰ (84.4%)   <- Phase 1 target
Portal (set POR)                 200 / 200     1000.0‰ (100%)   <- the Portal band's target
Legions (set LGN)                145 / 145     1000.0‰ (100%)   <- the Legions band's target
Bloomburrow (set BLB)            88 / 280      314.3‰ (31.4%)   <- two passes; gift is what is left
Reminder-text glosses            3005 matched · 114 differed · 965 unglossed
```

Fineness is **parts per thousand**, per the assay the module is named for — 841.1‰ is 84.1%.

The **line count fell** with the modal band and that is not a regression: a card printing
"Choose one —" and three bullets used to be four lines, and it is one ability. Normalization now
keeps the rows together, so 2,040 rows stopped being counted as abilities of their own. Percentages
against that denominator are therefore not comparable across the change; the whole-card number is.

The machinery holds: **zero** ambiguities, print mismatches, or non-invertible normalizations
across 64,753 ability lines. The 84.1% on Phase 1's own target class is not the round trip
faltering — every remaining line in that class declines because the SDK has no vocabulary for the
keyword, which `just assay-report --scope` lists in rank order.

**A whole set at 1000‰ is worth more than the percentage it moved.** A rule family's coverage number
says how much of one shape the grammar reads; a *set* is an arbitrary cross-section of Magic, so
reading all of one means the grammar has no systematic hole in that era rather than no hole in that
family. Portal is a deliberately simple set, which is what makes it the right first one — and the
318 alternate spellings above are mostly its doing, because a card printing "A and B" or "A, then B"
now reads correctly and prints back as the full-stop form.

## The "another target" band

The first band of the unattended grammar loop, keyed on the tail family `another target creature …`
(**102 lines over 102 cards**, 41 of them hand-written). The prefix probe — rewrite "another target"
to "target" and reparse — said **44 cards** would finish; the band delivered **48 hand-written cards
read whole (7,099 → 7,147)**, because the same rows also read "up to one other target" and "two other
target".

### "Another" is a quantifier row, not a noun phrase

"Another target creature you control", "up to one other target creature", "two other target
creatures" differ from the rows beside them in one field: the requirement cannot choose the object
whose ability it is. The SDK carries that as `TargetFilter.excludeSelf`, and 88 goldens spell "another
target" that way. So these are four more rows of `Targets.quantifiers` — the singular pair and the
counted plural pair — and every family that already takes the table (destroy, exile, tap, bounce, the
pump, the grants, the combat restrictions, the singular damage and counter rows) reads them for free.
The one test that used `excludeSelf` as its example of an unspelled field now uses
`excludeTriggeringEntity`.

### After a first target, "another" is about that target

The differential found the reading's edge within one run. "Target creature gets +2/+2 until end of
turn. **Another** target creature gets -2/-2 until end of turn." (Drooling Groodion) and "… **Up to one
other** target creature gets +1/+1" (Mabel's Mettle) contrast the second target with the *first*,
which the SDK spells `TargetOther` — distinct from earlier targets of the same ability. Read as
`excludeSelf`, both round-trip byte-perfectly and let one creature take both halves. `Steps.merge`
now refuses a self-excluding requirement anywhere but first, and those lines decline.

### What the differential found

Differential **6,730 compared / 52 divergent → 6,776 / 53**. Of the seven new divergences:

- **two parser bugs, fixed** — Drooling Groodion and Mabel's Mettle, above.
- **four card bugs, fixed** — Aetherjacket ("Destroy another target artifact") had no self-exclusion
  at all; Earth Kingdom Protectors, Intrepid Provisioner and Tributary Vaulter read "another target
  Ally / Human / Merfolk you control" as a *creature* of that type, where a bare subtype names a
  permanent (CR 109.2). Only their goldens moved.
- **one standing SDK finding** — Clammy Prowler spells its single "another target attacking creature"
  as `TargetOther(TargetObject(…))`. With one target the two are the same requirement, and the SDK has
  both; `excludeSelf` is the majority (88 goldens) and prints. The single-target `TargetOther` cards
  are the minority spelling of one concept, not a grammar gap.

## The "you may … If you do, …" band

The second loop band, keyed on the tail family `you do, draw …` (**68 lines over 43 whole cards** by
the prefix probe). It delivered **17 hand-written cards read whole (7,147 → 7,164)**: the rest of the
family's lines decline on their *payload* — "sacrifice another creature", gain control, an
intervening-if in front of the choice — which is the fronted-duration lesson again.

### An action where the pay-gates have a cost

"You may discard a card. If you do, draw a card." is the pay-gates' shape with an action in the
cost's place: `Effects.May(Effects.IfYouDo(action, then))`, the spelling the facade's own KDoc gives
the sentence. It is **not** `May(A then B)`: "if you do" asks whether the action was
performed, so an empty hand that "may discard" must not draw. The success criterion is derived, never
slotted — `SuccessCriterion.Auto` over an action it can infer from (a terminal zone move), and
`Always` for "discard your hand", which a ruling (Narset, Jeskai Waymaster) makes doable with an empty
hand and which Narset, Vaultguard Trooper and Sauron already carry. An action Auto cannot read ("you
may draw a card. If you do, …") declines rather than building a card the validator refuses. The rule
is sentence-terminal and one-declarer for `conditionalClause`'s reason: a target on both sides of the
gate has no single reading.

### What the differential found

Differential **6,776 compared / 53 divergent → 6,789 / 53**, the same 53. The three new divergences
were all **card bugs, fixed**: Abandon Attachments, Flaring Cinder (both triggers) and Byway Barterer
spelled "if you do" as `May(A then B)`, so the draw happened whether or not anything was discarded.
Only their goldens moved.

## The exile-until-leaves band

The third loop band, keyed on the tail family `until ~ leaves …` (**71 lines over 39 whole cards** by
the prefix probe, over the whole corpus). It delivered **22 hand-written cards read whole (7,164 →
7,186)** and took the family off the implemented tail entirely (34 cards → 0); the gap to the probe is
the unimplemented half of the corpus plus lines whose *other* sentences still decline.

### One sentence, one ability

"When ~ enters, exile target creature an opponent controls until ~ leaves the battlefield." is one
triggered ability running `Effects.MoveUntilSourceLeaves(target, Zone.EXILE)`, whose return is part of
the effect rather than a trigger (CR 610.3). It is one more row family beside "exile
{q}target {filter}" — singular quantifiers only, because the effect takes one target.

The band first read it as two abilities, an `Effects.ExileLinkedToSource` plus a leaves trigger, which is
how 42 of 46 goldens spelled it. The differential named Memory Trap and Ossification as divergent from
that majority, and they were the ones that were right: a leaves trigger is lost when its controller
leaves the game, so the exiled card never came back. The corpus and the grammar have since converged on
the duration. The two-ability shape stays for cards that print both abilities (Journey to Nowhere).

## The "if it was kicked" band

The fourth loop band, keyed on the tail family `it was kicked, …` (**66 lines over 35 whole cards**
by the prefix probe, over the whole corpus). It delivered **12 hand-written cards read whole (7,186 →
7,198)**; the rest of the family's cards decline on their payload or are unimplemented.

### A row spelled by analogy

`Conditions` already held `WasKicked` — as "it's kicked", written beside "it's bargained". Oracle
prints the kicker condition **only** in the past tense: "if it was kicked" 81 times, "it's kicked" never.
Bargain is the opposite case — the present is its cost-position spelling ("costs {2} less to cast if
it's bargained") and its trigger form ("if it was bargained", 7 cards) is a positional question this
band leaves open. So the fix is one word in an existing row, not a new one: **count a row's spelling in
the corpus before trusting the analogy it was written from.** The row sat unreached because no card
could print it.

### What the differential found

Differential **6,810 compared / 55 divergent → 6,822 / 55**. The two new divergences were both **card
bugs, fixed**: Sergeant-at-Arms spelled its intervening-if (CR 603.4) as an `Effects.If` inside the
effect, so an unkicked Sergeant still put its trigger on the stack; Nullpriest of Oblivion returned its target with
`PutOntoBattlefield`, dropping the graveyard guard `PutOntoBattlefieldFromGraveyard` carries. Only their
goldens moved.

## The group counter band

The fifth loop band, keyed on the tail family `each creature you …` (**92 lines over 39 whole cards**
by the prefix probe, over the whole corpus; the counter sentences alone probe to about 24). It
delivered **14 hand-written cards read whole (7,198 → 7,212)** — Abzan Ascendancy, Cathars' Crusade,
Leader's Talent and their kin.

### The counter verb's group twin

"Put a +1/+1 counter on each creature you control." is `Effects.ForEachInGroup(GroupFilter(filter),
AddCounters(kind, n, IterationEntity))` in every golden that prints it — the shape `groupStep` already
builds for "tap all" and "deals 1 damage to each". So the band is two rows, not a construct: the
target rule's two quantities (the article for one, a number word from two) over "each" and a singular
noun from `Filters.filter`. The rest of the family — "untap each creature you control", the dynamic
"put X counters on each", "each creature you control with toughness less than …" — declines on
something else and stays ranked.

### What the differential found

Differential **6,822 compared / 55 divergent → 6,834 / 55**. The three new divergences were all
**card bugs, fixed**: Minwu, White Mage and Indulgent Aristocrat read "each Cleric / Vampire you
control" as creatures, where the bare tribal noun names every permanent with the subtype (a kindred
permanent gets the counter too); Greenbelt Radical fused its two sentences — "put a +1/+1 counter on
each creature you control. Creatures you control gain trample" — into one iteration, where the text
names the group twice and so gathers it twice. Only their goldens moved.

## The tapped-fetch band

The sixth loop band, keyed on the tail family `, put it …` (**73 lines over 36 whole cards** by the
prefix probe, over the whole corpus). It delivered **26 hand-written cards read whole (7,214 →
7,240)** — Evolving Wilds, Terramorphic Expanse, Fabled Passage's plainer kin, Rampant Growth.

### One flag, two printings

"Search your library for a basic land card, put it onto the battlefield tapped, then shuffle." is
`Patterns.Library.searchLibrary(filter, BATTLEFIELD, entersTapped = true)` in every golden — the
recipe the untapped search rows already build, with the one parameter they left at its default. So the
band is two more rows over `Library.search`'s shared shape. The anaphor runs the other way from the
untapped pair: Oracle prints "put **it** onto the battlefield tapped" about five times as often as
"put **that card** …", so the pronoun is canonical and "that card" is the alternate.

### What the differential found

Differential **6,836 compared / 55 divergent → 6,862 / 55**. The one new divergence was a **card
bug, fixed**: Escape Tunnel searched with `reveal = true`, showing the fetched land to every player
though its Oracle text reveals nothing. Only its golden moved.

## The graveyard exile-cost band

The seventh loop band, keyed on the tail family `from your graveyard: …` (**68 lines over 33 whole
cards** by the prefix probe, over the whole corpus). It delivered **17 hand-written cards read whole
(7,240 → 7,257)** — the Renew cycle, Cobbled Lancer, Bramble Wurm, Seasoned Cryomancer and their kin.

### One cost value, two printings, and the zone decides

"{3}{U}, Exile this card from your graveyard: Draw a card." is `AbilityCost.ExileSelf` in every golden
— the same value the battlefield's "Exile ~" builds — with `activateFromZone = GRAVEYARD` on the
ability. The SDK keeps the zone on the ability and not on the cost, so the two printings cannot be two
rows of `Costs`: one value with two surfaces is printing left to alternation order. CR 113.6m makes the
zone a consequence of the cost ("an ability whose cost … specifies that it moves the object it's on
out of a particular zone functions only in that zone"), so `Costs.fromGraveyard` reads the trailing
exile and `Activated`'s cost slot carries the zone it names beside the cost, onto the field the
recursion band already derives from a self-moving *effect*. Printing chooses the graveyard spelling
only when the ability works from the graveyard **and** its last cost exiles it; `abilityFor`'s
reconstruction checks the choice, so nothing else can borrow the spelling.

### What the differential found

Differential **6,862 compared / 56 divergent → 6,878 / 56**. No new divergence: all sixteen newly
compared cards agree with their goldens.

## The filtered dies band

The eighth loop band. Its family never ranked as one: "Whenever a creature you control dies, …" is
read up to the verb and declines there, so the tail ranking splits it by whatever follows the comma —
`dies, put a …`, `dies, you may …`, `dies, create a …` and 54 more, **265 lines** in all, none of them
in the top forty. Summed, the prefix probe (`dies,` → `enters,`) finished **75 whole cards** over the
whole corpus, and the long-form self trigger `When ~ is …` another 32. It delivered **30 hand-written
cards read whole (7,261 → 7,291)**.

### Two rows, one per subject, and the long form is a spelling

`Triggers.a(filter).dies()` and `Triggers.another(filter).dies()` are what every hand-written card in
the family writes, and they split on the printed word "another" exactly as the enters pair does, so
they are two `filteredTriggerRule` rows beside it. CR 700.4 defines *dies* as "is put into a graveyard
from the battlefield", and Oracle still prints the long form wherever the object is not a creature —
Nutrient Block, Ashiok's Reaper's "an enchantment you control", Krenko's "an artifact". The SDK's own
`dies()` documents both wordings as one event, so the long form is an `alsoSpelled` surface on the
self row and both filtered rows, and "dies" is what prints — the precedent the enters-or-dies
contraction set for Ichor Wellspring.

### What the differential found

Differential **6,882 compared / 56 divergent → 6,912 / 56**. Four new divergences, all **card bugs,
fixed**, and only their goldens moved:

- **Slimefoot, the Stowaway**, **Boggart Cursecrafter**, **Laid to Rest** — "a Saproling / another
  Goblin / a Human you control dies" is the bare tribal noun, which names *permanents*; the cards
  watched creatures only. CR 700.4 does not restrict "dies" to creatures, so a Kindred permanent of the
  type dying is the difference.
- **Abzan Ascendancy** — "a nontoken creature you control" was written with the `another` subject,
  which excludes the source; the text does not.

## The damage-by-its-power band

The ninth loop band, tail key `its power to …`: "~ deals damage equal to **its power** to any target"
(Spikeshot Goblin), "{T}, Sacrifice ~: **It** deals damage equal to its power to any target" (Ghitu
Fire-Eater), "When ~ dies, it deals damage equal to its power to each opponent" (Heartfire Hero), and
the filtered-trigger form "Whenever a creature you control enters, it deals damage equal to its power
to any target" (Warstorm Surge). **58 lines**; the prefix probe (`→ 3 damage to`) finished 32 whole
cards, but that probe also finished the bites by reading their later "It" as the source, so the
honest ceiling was about 21. It delivered **8 hand-written cards read whole (7,294 → 7,302)** and the
family fell to one line; the rest of the reached cards decline elsewhere (Valiant, backup, a second
ability).

### The amount and the dealer move together

The counted damage rows read `Amounts.count`, which deliberately has no "its power": "its" names a
different object in every position, which is why `lifeByProperty` instantiates the amount per
position. Damage is that shape with one more thing that moves — **who deals it**. In a first clause
the subject is the source, which `DealDamageEffect` assumes with no `damageSource`; in a filtered
trigger "it" is the matched creature, and Warstorm Surge's model names it as the dealer *and* as the
amount's object. So `damageByProperty` slots subject and possessive together and refuses a model
whose dealer and amount disagree. The fixed recipients ("any target", "each opponent", "that
player", …) became one `DamageRecipient` table that the counted rows now read too, so the two
families cannot drift on whom damage can be dealt to.

After a subject that names the source, Oracle writes "its", never "~'s", so "its" prints here — the
opposite of the life sentences, where "its" is an alternate of the name.

**Not in this band: the bite.** "Target creature you control deals damage equal to its power to …"
and its later clause "It deals damage equal to its power to target creature you don't control" put
the dealer on a target and introduce a second target from a continuation. That is its own family.

### What the differential found

Differential **6,915 compared / 56 divergent → 6,922 / 58**. Two new divergences, both **standing
SDK findings** — two spellings of one meaning, left as they are:

- **Cinder Shade** — "{R}, Sacrifice ~: It deals damage equal to its power" is written
  `EntityProperty(SacrificedAsCost, Power)`; the grammar reads `EntityProperty(Self, Power)`, which
  the engine resolves through the last-known snapshot (Ghitu Fire-Eater writes it that way).
- **Jagged-Scar Archers** — names `damageSource = Self` explicitly; no `damageSource` means the same
  thing, and Spikeshot Goblin writes it that way.

## The artifact creature token band

The tenth loop band, tail keys `artifact creature token …` and `artifact creature token.`: "create a
1/1 colorless Thopter **artifact** creature token with flying". **126 lines** over two keys; the probe
(` artifact creature token` → ` creature token`) finished 29 + 35 whole cards over the corpus. It
delivered **29 hand-written cards read whole (7,302 → 7,331)** — the two keys reach many of the same
cards, so the summed probe double-counts.

### A slot over the noun, not a row per kind

`CreateTokenEffect` carries the token's extra card types as two booleans, `artifactToken` and
`enchantmentToken`, and the printed word sits *inside* the noun phrase, in front of "creature". So it
is one slot, `{kind} token(s)`, over three constants — "creature", "artifact creature", "enchantment
creature" — with disjoint values. It crosses the count, the tapped entry, the keyword rider and the
"for each" tally without touching any of them, where a row per kind would have tripled every
`createToken` instantiation. Both booleans set is printed once in Oracle ("enchantment artifact
creature token"), in the opposite order to a type line's, so no row spells it and it declines.

### What the differential found

Differential **6,922 compared / 58 divergent → 6,949 / 59**. Six new divergences: five **card bugs,
fixed** (only their goldens moved), and one standing finding.

- **Gravpack Monoist**, **Sami, Ship's Engineer** — set the token's `name` to "Robot". CR 111.4: a
  token whose ability doesn't name it is named for its subtypes plus the word "Token", which is what
  `CreateTokenExecutor` derives when `name` is unset.
- **Pentavus** ("Sacrifice a Pentavite"), **Spider-Slayer, Hatred Honed** ("deals damage to a
  Spider") — the bare tribal noun names permanents; both cards wrote creatures.
- **Baxter Stockman** — "target artifact creature you control" listed its predicates as creature,
  artifact; `GameObjectFilter.ArtifactCreature` is the facade, and the order is part of the value.
- **Gadget Technician** (standing) — "When this creature enters or is turned face up" is two
  abilities in the grammar and one `AnyOf` trigger on the card; the entry band's two-spelling finding.


## The Ring-tempts band

The eleventh loop band, tail key `the Ring tempts …`: "When ~ enters, **the Ring tempts you**." (CR
701.54). **22 lines**; the probe (`the Ring tempts you` → `you draw a card`) finished 10 whole cards. It
delivered **18 hand-written cards read whole (7,336 → 7,354)** — more than the probe, whose
substitute sentence is not itself read in every position the Ring sentence takes.

### A whole sentence, one effect

The keyword action has no variable — the tempted player is the controller, `TheRingTemptsYouEffect`'s
default — so it is a `constantClause` in `Steps`' sentence list beside "you skip your next turn", landing
on `Effects.TheRingTemptsYou()`, the facade all 46 LTR golden slots use. The trigger side, "Whenever the
Ring tempts you", is a different family and stays declined.

### What the differential found

Differential **6,954 compared / 59 divergent → 6,972 / 59**. One new divergence, a **card bug, fixed**:
Gollum, Patient Plotter's "Return this card from your graveyard to your hand" was a bare
`Effects.Move(Self, HAND)`; the grammar reads the graveyard-functional return as
`Effects.ReturnToHandFromGraveyard(Self)` (`fromZone = Graveyard`), the spelling most graveyard-activated
self-returns already use, and the card now does too.

## The attached-creature band

The twelfth loop band, tail key `enchanted creature.`: "When this Aura enters, **tap enchanted
creature**.", "{G}: **Regenerate enchanted creature**." **95 lines**; the probe (`enchanted creature.` →
`target creature.`) finished 28 whole cards over the corpus. It delivered **14 hand-written cards read
whole (7,355 → 7,369)**.

### A fourth instantiation, and the first that is not an anaphor

`SelfSteps.retargetable` already held every verb the family needs — tap, untap, regenerate, exile,
bounce, counters, pumps, grants — instantiated for the source, the target pronoun and a filtered
trigger's "it". "Enchanted creature" is a definite description like `~`, so it denotes the source's
attachment in every position: one more instantiation over `EffectTarget.EnchantedCreature`, offered
through `SelfSteps.clauses` wherever `Steps` offers its non-anaphoric clauses. "Equipped creature" is
the same phrase by the time it arrives; normalization abstracts the adjective.

### What the differential found

Differential **6,973 compared / 59 divergent → 6,987 / 62**. Five new divergences, all two SDK
spellings of one value, none behavioural:

- **Serpent Skin**, **Thrull Retainer** — regenerated their enchanted creature through
  `EnchantedPermanent`, the minority spelling (14 uses to `EnchantedCreature`'s 96); both moved to
  the majority, and only their goldens moved.
- **Adventuring Gear** (standing) — `EquippedCreature` on an Equipment; the three attachment targets
  resolve identically, and the adjective is the type line's, not the model's.
- **Fae Flight**, **Aquitect's Defenses** (standing) — "enchanted creature gains hexproof" written as
  `Effects.GrantHexproof` (`GrantEvasionKeywordEffect`), which the SDK's own KDoc calls identical to
  `GrantKeyword` for a permanent; the grammar prints the majority `GrantKeyword`.

## The untap-lock band

The thirteenth loop band, tail key `doesn't untap during …`: "**Enchanted creature doesn't untap during
its controller's untap step.**" — Shackles, Claustrophobia, Charmed Sleep and the rest of the lock
Auras. **94 lines**; the probe (`doesn't untap during its controller's untap step` → `has flying`)
finished 29 whole cards over the corpus. It delivered **9 hand-written cards read whole (7,369 →
7,378)**, and took the family from 94 lines to 35.

### A keyword-shaped grant with no keyword word

The SDK grants the lock as `GrantKeyword("DOESNT_UNTAP")` at the aura default filter — the
`AbilityFlag` riding the static's string field, which the untap step reads off projected keywords. So
the rule is `Statics.attachedKeyword` with a sentence of its own rather than a new row in
`Keywords.keyword`: the flag has no printed keyword, and a row there would let the printer produce
"has doesn't untap". The conditional self form ("~ doesn't untap during your untap step if …") is the
same grant aimed at `GroupFilter.source()` inside a `ConditionalStaticAbility`, the shape Goblin Rock
Sled and Bombur carry; the unconditional self form stays the card flag `Grammar.flagLine` already reads.

What is left in the family is the *one-shot* lock — "it doesn't untap during its controller's next
untap step", "for as long as you control ~" — which is an effect with a duration, not a static, and
a different band.

### What the differential found

Differential **6,987 compared / 62 divergent → 6,996 / 62**. Nothing new diverged: every lock Aura
already spelled the grant the one way.

## The self-attach band

The fourteenth loop band, tail key `attach it to …`: "When this Equipment enters, **attach it to
target creature you control**." — Meltstrider's Gear, Squire's Lightblade, Pirate's Cutlass and the
rest of the Equipment that equips itself on arrival. **55 lines**; the probe (`attach it to target
creature you control` → `put a +1/+1 counter on target creature you control`) finished 28 whole cards
over the corpus. It delivered **17 hand-written cards read whole (7,378 → 7,395)**.

### The source is not a slot

`Effects.AttachEquipment(target)` names only the host — `AttachEquipmentEffect` always moves the
ability's source — so the rule sits beside `sacrificesSource` rather than in `retargetable`: the
object is the source in every position the rule is offered, and a filtered trigger's "it" (the
Equipment that *triggered*, which the SDK spells `AttachTargetEquipmentToCreature`) declines instead
of reading as the source. Singular quantifiers only, through the same `Targets.Quantifier` rows the
targeted verbs use; "it" is the alternate and `~` is what prints, as for every other source clause.

### What the differential found

Differential **6,996 compared / 62 divergent → 7,013 / 62**. One new divergence, a **card bug,
fixed**: Pirate's Cutlass targeted `CreatureYouControl.withSubtype(PIRATE)`, but "target Pirate you
control" is a bare subtype noun and so a *permanent* (CR 109.2); the card now targets
`PermanentYouControl.withSubtype(PIRATE)` and only its golden moved. Dwarven Mattock carries the
same shape but does not read whole yet, so the differential does not reach it.

## The instant-or-sorcery card band

The fifteenth loop band, tail key `or sorcery card …`: "Return target **instant or sorcery card**
from your graveyard to your hand", "Exile an instant or sorcery card from your graveyard" — the type
phrase every spellslinger recursion and graveyard cost prints. **76 lines**; the probe (`instant or
sorcery card` → `creature card`) finished 22 whole cards over the corpus. It delivered **11
hand-written cards read whole (7,395 → 7,406)**.

### One row, before its prefix

`GameObjectFilter.InstantOrSorcery` is a `CardPredicate.Or` — the "artifact or enchantment" shape —
so it is one more `TypeNoun` row, and that one row serves every position the cascade is instantiated
for. It sits before the bare "instant" row, the order `Stack` already keeps for "instant or sorcery
spell". It carries no plural: Oracle's plural is "instant and sorcery cards", which card position
spells from the singular type phrase, and a bare "instants and sorceries" is not a group noun the
cards use.

### What the differential found

Differential **7,013 compared / 62 divergent → 7,023 / 62**. One new divergence, a **card bug,
fixed**: Postmortem Professor's "Return this card **from your graveyard** to the battlefield" used
`Effects.PutOntoBattlefield`, dropping the graveyard guard; it now uses
`Effects.PutOntoBattlefieldFromGraveyard`, and only its golden moved.

## The attached damage-trigger band

The sixteenth loop band, tail key `enchanted creature deals …`: "**Whenever equipped creature deals
combat damage to a player**, create a Treasure token." — the Swords, the Jittes, Armadillo Cloak,
Sleeper's Robe. **84 lines**; the probe (`enchanted creature deals` → `~ deals`) finished 17 whole
cards over the corpus. It delivered **6 hand-written cards read whole (7,406 → 7,412)**.

### The same rows under a different binding

`Triggers.attached` is `Triggers.self` with `TriggerBinding.ATTACHED`, so the band is the source's
six damage rows said of "enchanted creature" — combat damage to a player, to a creature, with no
recipient, any damage, damage to a filtered recipient, and "is dealt damage" — and no recipient the
source's rows do not already read. The payoff is where they differ: "it" is the enchanted creature
now, not the source, so the constant rows take a fourth cascade, `Steps.attachedDamageStep` — the
damage cascade with `~` and "that many" but without the source pronoun. Pain for All's "it deals that
much damage" declines rather than reading as the Aura. The filtered-recipient row takes
`triggeredStep` exactly as the source's does.

### What the differential found

Differential **7,023 compared / 62 divergent → 7,029 / 63**. Two new divergences:

- **Card bug, fixed**: Necromantic Thirst returned its target with `ReturnToHandFromGraveyard`, the
  *self*-return facade whose KDoc says a targeted return writes plain `ReturnToHand` (the target's
  graveyard zone is re-checked on resolution). Only its golden moved.
- **Standing SDK finding**: Lost Jitte puts its counter on `EquippedCreature` where the grammar builds
  `EnchantedCreature` — the minority-spelling finding `SelfSteps`' attached clauses already name.

## The painland rider band

The seventeenth loop band, tail key `~ deals # …`: "{T}: Add {U} or {R}. **~ deals 1 damage to
you.**" — the painlands and the Talismans. **28 lines**; the probe (drop the rider sentence) finished
25 whole cards over the corpus. It delivered **30 hand-written cards read whole (7,412 → 7,442)**.

### Two gaps, one of them a missing row

The rider was blocked twice. "~ deals 1 damage to you" was not a sentence at all: `damageRecipients`
named every player but the controller, so "you" is one more row — `PlayerRef(Player.You)`, the
spelling 52 hand-written "damage to you" lines use — and that row reaches the counted and the
"equal to" forms in every position at once. That is where the delivery beat the probe: the upkeep
costs of the Arabian Nights djinns and the "becomes tapped" pain of City of Brass needed only the
row.

The second gap is the choice form. "Add {U} or {R}." denotes two abilities, and the sentence after it
belongs to both, so `Activated.choiceWithRider` reads it once through `Steps.step` and builds each
ability as `AddMana(colour) then rider` — exactly what Shivan Reef's golden holds. `match` insists
every ability carries the same rider, and refuses one with targets: two abilities would hold two
target slots for one printed "target".

### What the differential found

Differential **7,029 compared / 63 divergent → 7,058 / 69**. All six new divergences are **standing
SDK findings**, one spelling: City of Brass, Juzám Djinn, Serendib Efreet, Callous Inspector,
Midnight Reaper and Dark Bargain deal their damage to `EffectTarget.Controller`, where the majority
(52 lines to 22) writes `PlayerRef(Player.You)` — two SDK values for "you", the minority left to
report. Midnight Reaper also spells `damageSource = Self` explicitly, the Jagged-Scar finding; Dark
Bargain's golden splices its `Patterns.Library` sequence flat with `then`, where the grammar keeps the
first sentence's composite whole.

## The opponents' controller band

The eighteenth loop band, tail key `your opponents control …`: "Creatures **your opponents control**
get -2/-0 until end of turn", "~ gets +1/+1 for each Swamp **your opponents control**". The probe
(swap in "an opponent controls") finished 29 whole cards over the corpus. It delivered **13
hand-written cards read whole (7,442 → 7,455)**.

### One clause, inflected; one row, added

The controller clause agrees in number with its noun. The cascade spelled only the singular, "creature
**an opponent controls**", in both numbers, so the plural "creatures your opponents control" — 351
prints corpus-wide against 26 of "creatures an opponent controls" — declined, and `FiltersTest` pinned
the decline as if it were a third `ControllerPredicate`. It is not: Maha's golden holds the same
`ctrl:opponent`. `Filters.byController` now prints "your opponents control" in the plural and keeps the
singular form there as an alternate, so the 26 minority prints read as VARIANTs.

The counted positions are a different model. "the number of artifacts your opponents control" is
`battlefield(Player.EachOpponent, Artifact)` in every hand-written card (Gaea's Avenger, Angry Mob,
Pygmy Kavu), not a whole-battlefield tally over an opponent-controlled filter — so `Amounts.scopes`
gains the row, and the empty row refuses the opponent clause the way it already refused "you control".
Without that refusal the gate reported both readings' printer gap as three print mismatches.

### What the differential found

Differential **7,058 compared / 69 divergent → 7,068 / 69**. Two divergences surfaced and both were
**card bugs** of the minority-spelling kind: **Crusading Knight** and **Marauding Knight** counted
their opponents' Swamps and Plains with `count(EachOpponent, BATTLEFIELD, …)`, the `Count` spelling of
a battlefield tally that `AggregateBattlefield` is canonical for. Both now write
`battlefield(EachOpponent, …).count()`; the value is the same and only their goldens moved.

## The delirium band

The nineteenth loop band, tail key `card types among …`: "~ gets +2/+2 as long as **there are four or
more card types among cards in your graveyard**." The probe (swap in "you control an artifact")
finished 27 whole cards over the corpus. It delivered **25 more cards read whole in the verdict ledger
(10,196 → 10,221)**, but only **4 hand-written ones (7,455 → 7,459)** — most delirium cards in the
corpus are Shadows over Innistrad and Eldritch Moon commons nobody has authored yet, so they land as
⚡ Assay-ready rather than as differential coverage.

### One shape, two aggregations

The condition is threshold's graveyard count with the tally swapped: `AggregateZone(You, GRAVEYARD,
DISTINCT_TYPES)` instead of the default `COUNT`. `Conditions.Delirium` and its permanent-only sibling
`DistinctPermanentTypesInGraveyard` (Matzalantli's gate) already name both compositions, so the
grammar is one private shape with the noun as its row — "card types" or "permanent types" — and the
threshold as its slot. `match` rebuilds through the facade and compares the whole `Compare`, so a
filtered or opponent-side tally refuses to print. Because the row is in `Conditions`, every position
that slots the vocabulary got it at once: statics' "as long as", intervening-ifs, "Activate only if",
and "This spell costs {2} less to cast if". What still declines in the family is payload — "unless
there are …", "while there are …", "Activate only if … and only as a sorcery" — keyed now on what
blocks it.

### What the differential found

Differential **7,068 compared / 69 divergent → 7,070 / 69**. Nothing new diverged: Wildfire
Wickerfolk spells its gate as `Conditions.CompareAmounts(...)` rather than the facade, and the two
build the same value.

## The morbid band

The twentieth loop band, tail key `a creature died …`: "When ~ enters, **if a creature died this
turn**, …" The probe (swap in "you control an artifact") finished 21 whole cards over the corpus. It
delivered **22 more cards read whole in the verdict ledger (10,221 → 10,243)** and **8 hand-written
ones (7,459 → 7,467)**.

### Two clauses, two facades

The SDK already names both readings: `Conditions.CreatureDiedThisTurn` is global — any player's
creature counts — and `Conditions.ControlledCreatureDiedThisTurn` is "a creature died **under your
control** this turn" (Denethor, Faramir, Sméagol, Barrensteppe Siege). Each printed clause is one
whole condition with a facade of its own, so the band is two `constant` rows beside the life-state
conditions, and every position that slots `Conditions` read them at once: intervening-ifs, "Activate
only if", "… instead if", and "This spell costs {3} less to cast if". The subtype-filtered spellings
("if a Zombie died this turn") build `CreatureDiedThisTurnMatching` and stay out of this band.

### What the differential found

Differential **7,070 compared / 69 divergent → 7,078 / 71**. Both new divergences are standing SDK
findings this grammar already names, surfaced because their last declining line now reads:
**Dreaded Bat-Cloud** writes its reduction as `FixedIfCreatureDiedThisTurn`, the minority half of the
`FixedIf…` / `OnlyIf` split `SpellCosts.kt` documents, and **Skirsdag High Priest** taps "two untapped
creatures you control" with `excludeSelf = true`, the same {T}-plus-tap-others split Devout Chaplain
already shows. No card moved.

## The fight band

The twenty-first loop band, tail key `fights target creature …`: "Target creature you control
**fights** target creature you don't control." (Savage Punch, Contested Cliffs, Domri's −2), "When ~
enters, **it fights** up to one target creature an opponent controls." (Mind Meanderer), "When this
Aura enters, **enchanted creature fights** …" (Pitiless Fists), and the later clause "Target creature
you control gets +1/+0 until end of turn. **It fights** target creature you don't control." (Swift
Kick). **36 lines**; the probe (drop the fought target → "gets +1/+1 until end of turn") finished 17
whole cards, an upper bound because it also deleted the second target. It delivered **9 hand-written
cards read whole (7,467 → 7,476)** and 24 more in the verdict ledger (10,243 → 10,267). "Target creature fights **another** target creature" stays declined: that "another" is the SDK's `TargetOther`, which the grammar does not produce.

### The subject is a slot; the earlier target is a name of its own

`Effects.Fight(target1, target2)` names both fighters, so `SelfSteps.fights` is `attachesSource`'s
shape with the subject as a slot: the source, the attached creature and a filtered trigger's match each
instantiate it, as `retargetable` is instantiated. The later clause is the new part. Its "it" is the
first clause's target *and* it declares a target of its own, so it cannot read `Targets.SLOT`, which
its own declaration owns. It reads `Targets.PRIOR`, and `Steps.renumbered` resolves that to the slot
the previous declaring clause was given (and `clauseParts` folds it back when printing). In first
position there is nothing for it to name, so the line declines. The two-target sentence is
`fightTargets`, the second rule after `exchangeControl` to declare two targets in one clause.

### What the differential found

Differential **7,078 compared / 71 divergent → 7,087 / 72**. Five new divergences, all five card
bugs, fixed:

- **Swift Kick, Ruthless Predation, Bushwhack** — "target creature you **don't control**" was written
  `opponentControls()`. In a duel the two are the same; in Two-Headed Giant a teammate's creature is
  one you don't control but not an opponent's. The grammar reads `Not(ControlledByYou)`, the spelling
  Skemfar Elderhall and Plague Wind already use.
- **Sawblade Slinger** — "target **Zombie** an opponent controls" was `Creature.withSubtype`; a bare
  creature-type noun names every permanent with the subtype.
- **Kapow!** — wrapped its fight in an `If` re-checking both targets' filters. An illegal target
  already resolves to nothing (CR 608.2b), so the fight does nothing without it. The gate was
  removed; the card now reads like Troll Negotiations and Swift Kick.

Sawblade Slinger still diverges on a **standing finding**: its modal *trigger* sets
`countsAsModalSpell = false`, and the flag only matters on a spell.


## The kicker entry band

The twenty-second loop band, tail key `~ was kicked, …`: "**If ~ was kicked**, it enters with two
+1/+1 counters on it." (Academy Drake, Llanowar Elite), and the Invasion sibling that adds "**and
with flying**" (Faerie Squadron, Kavu Titan, Pouncing Kavu). **38 lines**; the probe (drop the
condition → "~ enters with …") finished 16 whole cards; it cannot see the keyword half, so it is
an estimate rather than a bound either way. It delivered **15 hand-written cards read whole (7,476 → 7,491)** and 22
more in the verdict ledger (10,267 → 10,289).

### One sentence, two replacement effects

The goldens spell the counters as `EntersWithCounters(selfOnly = true, condition = WasKicked)` and
the keyword as a *second* replacement, `EntersWithAbilities` gated on the same condition — the shape
`EntersWithAbilities`' own KDoc names with Kavu Titan. So the family yields a list, and the
replacement line now slots `Replacements.replacements`, a one-effect lift beside the kicker rows,
rather than one effect. The condition is a word, not a `Conditions` slot: its subject is the source
("~ was kicked"), which the condition vocabulary spells "it was kicked" from the trigger position.
The keyword is a single `Keywords.keyword` because every printed line names exactly one.

### What the differential found

Differential **7,087 compared / 72 divergent → 7,102 / 72**. All fifteen newly compared cards
agree with their goldens; no card moved.


## The can't-attack-or-block band

The twenty-third loop band, tail key `can't attack or …`: "**Enchanted creature can't attack or
block.**" (Pacifism, Compulsory Rest, Luminous Bonds and the rest of the white Aura removal), the same
sentence over the source and over a plural group, and "**~ can't attack or block unless** {condition}."
(Ketramose, Tiger-Dillo, Blind-Spot Giant). **78 lines**; the probe (→ "has flying") finished 15
whole cards corpus-wide. It delivered **7 hand-written cards read whole (7,491 → 7,498)** and 20 more in
the verdict ledger (10,289 → 10,309).

### One sentence, two statics

The SDK has no joint restriction: the goldens carry `CantAttack` then `CantBlock` over one
`GroupFilter`, because attack and block declarations read them separately (CR 508.1, 509.1). So the
family is a line rule yielding a list, like the attached keyword run, and it reuses the combat band's
`Subject` table whole — the round trip through its spelling is what refuses a reversed pair, a split
pair, or a group the sentence cannot say. The "unless" form is `CantAttackUnless` + `CantBlockUnless`
sharing one `Conditions` slot, and it is **source-only**: the condition vocabulary's "it" is the
source, which under "enchanted creature" would be the wrong permanent.

The unless form finished no hand-written card: every one of them declines inside the condition
("you control **another** Giant", "seven or more cards **in exile**", "it has an even number of
counters"), so its payload is `Conditions`, the fronted-duration lesson again. Arrest's family
("…, and its activated abilities can't be activated", five cards) is the next row: the activation lock
is `PreventActivatedAbilities(Permanent.attachedToBySource())`, and four of the five print "enchanted
**permanent**", a subject the attachment normalization does not spell yet.

### What the differential found

Differential **7,102 compared / 72 divergent → 7,108 / 72**. All six newly compared cards agree with
their goldens; no card moved.


## The base power and toughness band

The twenty-fourth loop band, tail key `has base power …`: "Target creature **has base power and
toughness 4/4** until end of turn." (Square Up, Multiply by Zero, Diminish), the source's own
("{4}{G/U}: ~ has base power and toughness 5/5 until end of turn.", Brokers Initiate, Marsh
Flitter), the quantified rows ("up to one other target creature has …", Chrome Host Hulk), the
"and gains {kws}" rider (Water Wings) and the later clause's "that creature has …" (Taranika).
**30 lines**; the probe (→ "gets +1/+1") finished 15 cards. It delivered **7 hand-written cards read
whole (7,498 → 7,505)** and 14 more in the verdict ledger (10,309 → 10,323), and the family fell from
30 lines to 5.

### A stat change is a row, not a sentence

Every rider the pump takes is one Oracle prints on this sentence too, so `Steps.StatChange` makes the
verb phrase an axis of the four pump shapes (`pumpTargetPermanent`, `pumpAndGrantTarget`, and
`SelfSteps`' `selfGets` / `selfGetsAndGains`, which reach the source, the anaphors and the filtered
trigger's match through `retargetable`). The `gets` row is `Effects.ModifyStats` over the signed
`Primitives.statModifiers`; the new row is `Effects.SetBasePowerAndToughness` over the unsigned
`Primitives.basePowerToughness`. The leaves are disjoint, so neither row reads the other, and both
facades default to `Duration.EndOfTurn`, so the duration stays the template's. The pump row keeps
its rule names.

The probe overstated by two: the rest of the 15 decline on another clause. Wings of Velis Vel and
Glamer Gifter on "gains all creature types", Genemorph Imago on its "… instead" upgrade, Flexible
Waterbender on the waterbend cost, Quandrix Charm on its "counter unless" mode. Zhalfirin Shapecraft
now reads line by line but lands in "lines do not fold": a spell printed as two lines is two spell
effects. The static "Enchanted creature has base power and toughness 0/2, has defender, …" (Stasis
Field, Deep Freeze) is a separate family (a `SetBasePowerToughnessStatic`, not an effect) and
is not in this band.

### What the differential found

Differential **7,108 compared / 72 divergent → 7,113 / 72**. All five newly compared cards agree
with their goldens; no card moved.


## The chosen-colour protection band

The twenty-fifth loop band, tail key `protection from the …`: "Target creature you control **gains
protection from the color of your choice** until end of turn." (Thornscape Master, Blessed Breath,
Sygg), the source's own ("{W}: ~ gains protection from …", Jareth, Kami of the Painted Road) and the
anaphor after an earlier clause ("Put a +1/+1 counter on target creature you control. It gains …",
Feat of Resistance). **26 lines** of the family's 44; the probe (→ "flying") finished 24 cards. It
delivered **9 hand-written cards read whole (7,505 → 7,514)**.

### The choice is inside the effect, and that is the whole model

The colour is chosen on resolution, after targets, so every hand-written card spells
`Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(t))` and the grant facade defaults to
`Duration.EndOfTurn`. `Steps.protectionFromChosenColor` builds that once; the target rule rides the
**singular** quantifier rows only (bare and "up to one"), and the self and anaphor sides are one
`move` row of `SelfSteps.retargetable`, so the source, the triggering entity and the later clause's
"it" come for free. The plural "each gain protection from the color of your choice" stays declined on
purpose: it is one choice for every target, which a per-target iteration around the choice would not
say. The family's other half — "the chosen color" after an entry choice, "the card type of your
choice", "the chosen player" — is different SDK shapes and not in this band.

### What the differential found

Differential **7,113 compared / 72 divergent → 7,121 / 72**. The one new divergence was a card bug:
Sygg, River Guide targeted a Merfolk *creature*, where "target Merfolk" is any Merfolk permanent (the
bare tribal noun, as Sawblade Slinger's Zombie was). Fixed to `GameObjectFilter.Permanent.withSubtype`;
it is the only card that moved in the golden, and the other seven newly compared cards agree.

## The soulshift band

The twenty-sixth loop band, tail key `Soulshift #`: the Kamigawa keyword line "Soulshift 4". **25
lines** across the corpus; the probe (→ "Flying") finished 21 cards. It delivered **10 hand-written
cards read whole (7,554 → 7,564)** — ten of the twelve soulshift cards. Thief of Hope and He Who
Hungers still decline on a different line each.

### A keyword that is lowered, so the rule calls the lowering

Soulshift is equip's shape and amplify's: one printed line, two card slots. Every hand-written card
writes `soulshift(n)`, which adds `Numeric(SOULSHIFT, n)` *and* the optional dies trigger CR 702.46a
spells out ("return target Spirit card with mana value N or less from your graveyard to your hand").
A `numericKeyword` row would have read the keyword and silently dropped the trigger. So it is a line
rule in `Grammar` beside `equipLine`, and its build half calls the DSL method itself inside a
throwaway `card { }` and keeps both halves, re-minting the ability id to a constant. The lowering has
one definition, and `match` rebuilds the whole fragment for its `n` and compares it, so a keyword
without its trigger, or with a trigger for a different `n`, refuses to print. The grammar's existing
trigger rules read the reminder sentence into the same model, which is a useful check that the two
agree, but the line rule does not depend on it.

### What the differential found

Differential **7,160 compared / 73 divergent → 7,170 / 73**. All ten newly compared cards agree with
their goldens; no card moved.

## The investigate band

The twenty-seventh loop band, tail key `investigate.`: the keyword action as a whole effect — "When ~
enters, **investigate**.", "{4}, {T}: Investigate.", "Whenever ~ deals combat damage to a player,
investigate." and "investigate twice". **39 lines**; the probe (→ "draw a card.") finished 12 cards.
It delivered **16 hand-written cards read whole (7,564 → 7,580)** — more than the probe, because
"investigate twice" reads too, and the probe's stand-in only counted the singular.

### A keyword action that is an existing noun

CR 701.16a defines investigating as creating a Clue token, and `Effects.Investigate` and
`Effects.CreateClue` build the same `CreatePredefinedTokenEffect("Clue")`. `Tokens` already printed
that model as "create a Clue token" and its KDoc had reserved the keyword spelling for this: the two
rows ("investigate", "investigate twice") are `alternate`s beside the predefined-token rows, so they
read into the Clue model and print back as the noun form — a `VARIANT`. A canonical row would have
given one model two printed forms. "Investigate once for each …", "investigate X times" and "Target
player investigates" stay declined: a dynamic count and a non-default controller are different values.

### What the differential found

Differential **7,170 compared / 73 divergent → 7,186 / 73**. All sixteen newly compared cards agree
with their goldens; no card moved.

## The three-type list band

The twenty-eighth loop band, tail key `, enchantment, or …`: the flexible-Naturalize target noun —
"destroy target **artifact, enchantment, or creature with flying**", "artifact, enchantment, or
land", "creature, enchantment, or planeswalker". **24 lines**; the probe (dropping the first two
members) finished 16 cards. It delivered **10 hand-written cards read whole (7,607 → 7,617)**; the
rest of the family is unimplemented cards, Atraxa's Fall's four-type list, and the plural.

### Two model shapes, and the last member decides

The SDK spells a three-type union two ways and the cards use both, split cleanly by whether the last
member carries a quality. Three bare types are one flat `CardPredicate.Or` — the shape
`GameObjectFilter.ArtifactEnchantmentOrLand` and `ArtifactCreatureOrEnchantment` publish and Creeping
Mold and Get Lost write. A qualified last member ("creature with flying", "tapped creature") is the
`GameObjectFilter.or` fold, `(Artifact or Enchantment) or Creature.withKeyword(FLYING)`, nested
because `or` is binary — what Broken Wings, Spider Food, Exorcise and five more write. So
`Filters.threeTypeList` builds the flat union when the last member is a bare type and the fold
otherwise, and its `match` proposes a decomposition and rebuilds it, so the fold of three bare types
and the flat union over a qualified member each refuse to print. The list exists only as the singular
uncontrolled noun: the plural changes the conjunction, and a controller clause after it would leave
its scope ambiguous.

### What the differential found

Differential **7,213 compared / 73 divergent → 7,223 / 73**. One card bug, a spelling: **Shower of
Arrows** wrote the flat raw `CardPredicate.Or` over a qualified member, the only compared card
outside the fold; it now writes the fold like its eight siblings. Behaviour is unchanged — the
engine matches both shapes the same way. Mutant Chain Reaction writes the same raw shape but is not
yet compared (its token line declines), so it is left for the band that reaches it.

## The two-symbol mana band

The twenty-ninth loop band, tail key `{§}{§}.`: an "Add" of **different** mana symbols — Nantuko
Elder's "{T}: Add {C}{G}.", the Signets' "{1}, {T}: Add {W}{U}.", the karoos and the Ice Age
sacrifice lands' "Add {W}{B}." **52 lines**; the probe (collapsing the pair to "{G}.") finished 31
cards. It delivered **39 hand-written cards read whole (7,617 → 7,656)** — more than the probe,
because the same leaf now reads three-symbol strings and the restricted form below.

### One leaf, one effect per run

`Mana.production` was a run of one symbol and declined a mixed string rather than read its first
symbol. The cards spell the mixed string one way only: one effect per run of a symbol, in printed
order, chained with `then` — `Effects.AddColorlessMana(1) then Effects.AddMana(Color.GREEN, 1)`. The
leaf now splits the string into runs and builds exactly that, and writes a plain `CompositeEffect` of
writable runs back as their concatenation. Two adjacent runs of the same symbol print as one run and
read back as one effect, so the token's own re-read refuses them; a composite carrying
`stopOnError` or a description override refuses the same way. "Add {R}{G}. Spend this mana only to
cast face-down spells …" rides along: a restriction over a composite is the one restriction every
run carries, and none when they differ.

### What the differential found

Differential **7,223 compared / 73 divergent → 7,262 / 73**. All thirty-nine newly compared cards
agree with their goldens; no card moved.

## The soft-counter band

The thirtieth loop band, tail key `unless its controller …`: "Counter target spell unless its
controller pays {2}." — Mana Leak, Lose Focus, Wizard Replica, Spectral Denial's `{X}`, and
Syncopate's "If that spell is countered this way, exile it instead …" rider. **116 lines**; the
probe (dropping " unless its controller pays {N}") finished 55 cards. It delivered **19 hand-written
cards read whole (7,657 → 7,676)**. The probe overstated by the usual mechanism: deleting the tax
also deletes what the tax is *paid by* — "{1} for each Wizard", "{X}, where X is ~'s power", "mana
equal to …" — and the "If they do, …" riders (Divert Disaster, Don't Make a Sound) that stay on the
counter as `onPaid`.

### Three facades, split on the model

The cards spell a soft counter two ways, and the split is not habit. A fixed tax is a mana cost,
`Effects.CounterUnlessPays("{2}")` (33 cards). `{X}` is the spell's own X (CR 107.3a), a *number*, so
it is `CounterUnlessDynamicPays(xValue())`. And the exile rider exists only on the dynamic facade, so
a riding fixed tax is `CounterUnlessDynamicPays(fixed(3), exileOnCounter = true)` — No More Lies. One
rule per rider reads all three; its `match` maps the condition back to the printed cost and rebuilds,
so a fixed tax spelled dynamically *without* the rider (Reasonable Doubt, still declining on its
suspect line) refuses to print rather than becoming a second reading. Any other X declines.

### What the differential found

Differential **7,263 compared / 73 divergent → 7,281 / 73**. One newly compared card diverged, on
its *other* line: Spectral Denial counted "each creature you control with power 4 or greater" with
`PermanentsOnBattlefieldMatching(Creature.youControl().powerAtLeast(4))` — the "regardless of who
controls them" source with the controller folded into the filter — where every other "you control"
reduction uses `PermanentsYouControlMatching`. Same behaviour, minority spelling; the card moved to
the majority one.

## The raid band

The thirty-first loop band, tail key `you attacked this …`: raid's condition — "At the beginning of
your end step, if you attacked this turn, …", "When ~ enters, if you attacked this turn, …",
"Activate only if you attacked this turn." **38 lines**; the probe (dropping the "if" clause)
finished 14 cards. It delivered **11 hand-written cards read whole (7,676 → 7,687)**. The clause is
one facade, `Conditions.YouAttackedThisTurn`, printed in the past simple only, so it is one
`constant` row in `Conditions` and reaches every position that slots the vocabulary — the
intervening-if, the activation restriction and the conditional clause at once. The probe's other
three cards decline on their payloads ("target opponent discards a card", the mana-value return);
"you attacked with N or more creatures this turn" is the counted sibling,
`Conditions.YouAttackedWithCreaturesThisTurn`, and is left for a band of its own.

### What the differential found

Differential **7,281 compared / 73 divergent → 7,292 / 73**. The three newly compared cards that
diverged were all Khans of Tarkir raid cards, and all three were card bugs. Bloodsoaked Champion and
Timely Hordemate returned "from your graveyard to the battlefield" through the unguarded
`PutOntoBattlefield` / bare `Move`, dropping the `fromZone` guard the sentence carries; both moved to
`Effects.PutOntoBattlefieldFromGraveyard`. Wingmate Roc gained life "for each attacking creature"
counted over `attackingCreaturesYouControl()` — the same number in a duel, a different one when a
teammate attacks alongside it — and now counts every attacking creature, as Respite does.

## The chosen-type band

The thirty-second loop band, tail key `of the chosen …`: "Creatures you control of the chosen type
get +1/+1." — Etchings of the Chosen, Cover of Darkness, and every lord over the creature type its
source chose as it entered — plus the singular noun, "Whenever a permanent you control of the chosen
type enters, …". **65 lines**; the probe (dropping " of the chosen type") finished 20 cards. It
delivered **6 hand-written cards read whole (7,687 → 7,693)**, and the family fell to 8 lines, all
"of the chosen *color*" — a different field. The probe overstated because deleting the qualifier also
deletes what it qualifies elsewhere on the card: "~ is the chosen type in addition to its other
types", "enters with an additional +1/+1 counter", "spend this mana only to cast a spell of the
chosen type", "landwalk of the chosen type" each decline on their own construct.

### One phrase, two fields, split by position

The SDK spells "of the chosen type" twice and the split is by position, not habit. On a plural lord
it is `GroupFilter.chosenSubtypeKey` — a field on the *group*, which is what every hand-written lord
writes through `GroupFilter.ChosenSubtypeCreatures()` — so it is a row of the lord product in
`Statics`, beside "other". On a singular noun (a trigger subject, a target, a sacrifice) it is
`CardPredicate.HasChosenSubtype` via `withChosenSubtype()`, a `Filters` layer offered in singular
position only. Offering the layer in plural position too would have given the lord sentence two
models. Only the default key is printed: a pipeline's own stored choice (Walking Desecration) has a
key the text does not name and refuses to print.

### What the differential found

Differential **7,292 compared / 73 divergent → 7,293 / 73**. The one newly compared card agrees with
its golden; no card moved.

## The targeted drain band

The thirty-third loop band, tail key `opponent loses # …`: "Target opponent loses 2 life and you gain
2 life." — Highway Robber, Vengeful Bloodwitch, Dakmor Ghoul, Collective Brutality's third mode, and
the activated and dies-trigger payoffs that print the same clause. **53 lines**; the probe (→"target
player loses") finished 14 cards. It delivered **10 hand-written cards read whole (7,698 → 7,708)**.

### One row, for the draw's reason

The life rows already read "target player loses {n} life" and "each opponent loses {n} life"; the
targeted opponent was the missing cell between them. It is a row of its own rather than a widening of
"target player" because `TargetOpponent` is a requirement of its own, not a narrowing of
`TargetPlayer` — the draws and the discards made the same split for the same reason — so the subject
picks the requirement and both rows keep a single printer. Being a `lifeChanges` row, it reaches the
numeral, the "equal to …" clause and the characteristic forms at once.

### What the differential found

Differential **7,293 compared / 73 divergent → 7,302 / 73**. Both newly compared cards that diverged
were card bugs, fixed: Diregraf Captain's dies trigger watched "another Zombie *creature*" where a
bare tribal noun is any Zombie permanent (a kindred Zombie dies too), and Dubious Delicacy's enters
trigger had dropped "up to one", so the target was mandatory. Only their goldens moved.

## The proliferate band

The thirty-fourth loop band, tail key `Proliferate.`: "Proliferate." on its own, after a mana or
tap-sacrifice cost (Contagion Clasp, Copper Longlegs, High Perfect Morcant), and as the last sentence
of a spell or a mode (Unnatural Restoration, Whisper of the Dross). **27 lines**; the probe
(→"Draw a card.") finished 23 cards. It delivered **20 hand-written cards read whole (7,708 →
7,728)**.

### One constant clause

Proliferate (CR 701.34) has no variable: the permanents and players are chosen on resolution, so
`Effects.Proliferate()` carries no target, and the sentence is the unit — a `sentenceClauses` row
beside "the Ring tempts you". The targeted single-object form (`Effects.Proliferate(target)`,
Powerful Broker) is printed as a different sentence and is left to its own rule.

### What the differential found

Differential **7,302 compared / 73 divergent → 7,322 / 73**. All twenty newly compared cards agree
with their hand-written models; nothing to classify.

## The exile-instead band

The thirty-fifth loop band, tail key `that creature would …`: "~ deals 5 damage to target creature.
**If that creature would die this turn, exile it instead.**" — Puncturing Blow, Scorching
Dragonfire, Obliterating Bolt, Bleed Dry's -13/-13, Nine-Ringed Bo's ping. **19 lines**; the probe
(drop the sentence) finished 15 cards. It delivered **9 hand-written cards read whole (7,728 →
7,737)**; the rest of the probe's cards decline again on their own payload once the rider reads.

### A row of the later clause, not a sentence of its own

`Effects.MarkExileOnDeath(target)` is a turn-long death replacement (CR 614) on the object the
earlier clause aimed at, so it is a member of `SelfSteps.retargetable` beside "regenerate {self}":
the subject is the family's slot and the inner "it" is the same object again, with nothing a slot
could vary. As a later clause the subject is the target pronoun, so Oracle's "that creature" reads
as a variant of the canonical "it" — the measurement the later clause already made for every verb.

### What the differential found

Differential **7,322 compared / 73 divergent → 7,331 / 73**. Five newly compared cards diverged, all
five on order, all card spellings, fixed to the printed order: **Agate Assault, Bot Bashing Time,
Feed the Flames, Nine-Ringed Bo** placed the mark before the damage, and **Smite the Deathless**
put both its indestructible removal and the mark first. The mark is a floating effect and the
creature dies only to state-based actions after the spell finishes resolving (CR 704.3), so both
orders do the same thing — and twenty-two other cards already wrote the printed one. Two of the
five carried comments asserting the opposite; those were corrected with the code. Only their
goldens moved.

## The later clause

The `.` family came back to the top of the tail ranking — **213 cards, 129 of them solely, over 216
lines** — and, as the first time, it named no construct. A tail of a bare full stop means the grammar
read the whole sentence and refused the period, which is always a rule that froze something English
can move or leave out. The first time it was three *modifiers*. This time it was the **subject**.

### One shape, and a position that was not using it

`SelfSteps.retargetable` is the clause vocabulary as a function of two things: the `EffectTarget` the
clause acts on, and the phrase that stands in its `{self}` slot. It had two instantiations — the
source, and a filtered trigger's split between the name and the pronoun — and its own KDoc called the
later position of a clause run a third anaphor. That position was not an instantiation. It was
`Continuations`, a file of individually written sentences: "untap that creature", "tap that creature",
"it gets {mod} until end of turn", "put {kind} counter on it". Whatever nobody had written was not
readable, which is why

```
Target creature gets +2/+2 and gains reach until end of turn. Untap it.
Put a +1/+1 counter on target creature you control. It gains hexproof until end of turn.
Target creature gets +2/+0 until end of turn. Regenerate it.
Untap target creature. It gets +2/+4 and gains reach until end of turn.
```

all declined on the final period while every one of those verbs was already written, one file over,
about the source. Ninety-four lines of the family were that. The fix is `SelfSteps.continuing =
retargetable(Targets.bound(), Primitives.targetPronoun, tag = " the target")` and the deletion of the
five hand-written rules it subsumes — including `Combat.restrictionContinuationClauses`, whose whole
existence was the same omission in the combat family.

**Which spelling prints was measured, not chosen.** "It" and "that creature"/"that permanent" are one
model, so one is canonical and the others parse. Over the bulk: "put a counter on **it**" 2,122
against "on **that creature**" 86; "**It** gains …" 311 against 56; "**It** gets …" 38 against 12.
The pronoun prints. Untap is the one verb where the two are near even (66 against 69) and it follows
the measurement with the rest, because a per-verb canonical is exactly the frozen word this band
exists to undo; those sixty-nine lines come back as variants, which costs the coverage number
nothing.

### The subject was template text in four rules, and "Exile ~." was the bill

Four members spelled the pronoun as a *literal*: `exile it`, `put it on top of its owner's library`,
`shuffle it into its owner's library`, `return it to its owner's hand`. Having no slot, they needed a
`pronominal` flag to keep them out of the positions that read the name — and they cost the grammar
every line that prints the noun. "Exile ~." is the whole second line of **twenty-nine** spells
(Vengeful Rebirth, Finale of Revelation, Mnemonic Betrayal, Teferi's Protection…) and it was
unreadable, dying on a full stop with `", "` and `": "` in its expectation set because the only rule
that could read the words was the *cost* list. Giving all four the family's subject slot deletes the
flag and the special case together. `tap {self}` joined them in the same change: untap had a row and
tap did not, which is the count sitting in the rule rather than in the slot, and Stabbing Pain and
Stun Sniper are the two cards that noticed.

### A dangling anaphor is not a model

`Combat`'s hand-written table had refused to spell the pronoun for a stated reason, and the reason
was real: Creeping Tar Pit prints "{1}{U}{B}: Until end of turn, ~ becomes a 3/2 blue and black
Elemental creature. It's still a land. It can't be blocked this turn." — where "it" is the permanent
the *same clause* animated, and reading it as a target would round-trip byte-perfectly. But the
handle that separates those lines is not the verb; it is that **no target was ever declared**.
`Steps.merge` now refuses a run that reads the target slot while declaring no requirement, which is
one guard for the whole vocabulary instead of one omission per family, and it is why the pronoun
could take every verb rather than the ones nobody had misread yet.

### `~` is two objects inside a quotation, and normalization owns the difference

`Normalizer` abstracts both of Oracle's self-references — the card's own name and "this creature" —
to one token, and records the surface form so the round trip is unaffected. Its KDoc named the one
place that is lossy and asserted the grammar was safe from it:

> a `SELF_NOUNS` phrase inside a *granted* ability … the model would be wrong, so the rules that read
> `~` must not treat it as authoritative inside a quoted ability. Nothing in the grammar does.

The sentence was true because no rule had reached the clause. `return {self} to its owner's hand`
reached it, and the differential produced Trusty Boomerang within one run: "Equipped creature has
"{1}, {T}: Tap target creature. Return Trusty Boomerang to its owner's hand."" bounces the
*Equipment*, and reading `~` as `EffectTarget.Self` bounces the creature — byte-perfect and about the
wrong permanent.

CR 201.4 settles it: an ability referring to an object **by name** refers to the object that printed
it, while "this creature" refers to the object that has the ability. The distinction is in the
printed text and only the collapsing lost it, so the fix belongs to normalization, not to a grammar
guard. Inside a quotation the name now abstracts to a token of its own; no rule spells it, so those
lines decline and are counted, and the twenty-one Slivers and Auras whose quoted ability spells the
*noun* are untouched. The blunt alternative — refusing any quoted ability that points at the source —
was written first and measured: it withdrew those twenty-one correct readings to prevent two wrong
ones, which is what a guard costs when it is aimed at the model instead of at the text.

Two cards left `whole` for it, and both were being read wrongly: **Deconstruction Hammer**, which the
differential had been reporting as divergent on `main` before this band existed, and **Ninja's
Kunai**, which names itself twice in one quoted ability and was read as the equipped creature
sacrificing itself.

### What the gates said

Touchstone: **8,992 → 9,119 cards read whole** in the baked ledger (127 in, 2 out, both named above);
zero ambiguities, print mismatches, non-invertible normalizations or redundant readings, unchanged.
Differential: **51 divergences before and 51 after** — Deconstruction Hammer out (fixed), Saved by
the Shell in. That one is not new: it entered the compared set because this band made its line
readable, and it disagrees on the cost-reduction shape `ReduceGeneric` + `OnlyIf` against
`ReduceGenericBy(FixedIfControlFilter)`, which is the split the
spell-cost band already recorded ("`FixedIf…` restates `OnlyIf`, and the corpus is split") and which
Bolt Bend has been reporting on `main`.

### What is left in the family

124 cards / 80 sole / 126 lines, third on the ranking. Named, largest first:

- **34 lines: the pronoun with no target, where English means the source.** "~ gains indestructible
  until end of turn. **Tap it**." (Dream Trawler, Seasoned Hallowblade, and a dozen more), "Untap ~.
  **It** gains shroud until end of turn." This is the guard above, seen from the other side: with no
  target declared, "it" is the source, and that is a *position* rule the grammar could take rather
  than a hole. Four of them are a fourth referent again — "Create a 1/1 white Rabbit creature token.
  **It** gains haste until end of turn." is the token, `PipelineTarget(CREATED_TOKENS)`.
- **20 lines: the non-creature bare subtypes.** Equipment, Aura, Gate, Desert, Vehicle, Powerstone,
  Attraction, Spacecraft — and "Oxen", whose plural is not a suffix.
- **10 lines: prevention with no duration.** "Prevent all damage that would be dealt to ~." is a
  *static*, a different slot, not a missing word.
- **6 lines: two targets inside one clause.** "Destroy target creature and target land."
- **6 lines: "~ deals X damage to each creature with flying."** — the announced X over a group.
- **5 lines: "for each creature you control with vigilance"** — the counted noun phrase with a
  quality on it.

## The linked-exile band

Three more Innistrad: Crimson Vow cards implemented by hand — Cemetery Gatekeeper, Cemetery
Protector, Cemetery Prowler — with the grammar extended until Assay read each of them whole
(**9,228 → 9,231 whole cards**, and the corpus differential unchanged at 51). It is the smallest
band recorded here by card count and the one with the most transferable finding, because its
construct is the first the grammar has met that **is not on a line at all**.

### CR 607's linkage is a whole-card fact, so it is derived by the fold

"Exile a card from a graveyard." is printed identically on seven corpus cards. On five of them the
exiled card is *linked* to the permanent that exiled it (CR 607), and on two it is not — and no word
in the sentence says which. What says it is a **different line**: "if it shares a card type with
**the exiled card**", "for each card type they share with **cards exiled with this creature**".

The SDK carries the fact twice, which is this module's own signal for a derivation: on the read side
(`EffectTarget.LinkedExiledCard`, `CostReductionSource.SharedCardTypesWithLinkedExile`) and on the
move that fills the pile (`MoveCollectionEffect.linkToSource`). Every previous derivation of that
shape — `Activated.producesMana` for CR 605.1a, `Recursion.functionsIn` for CR 113.6m — reads one
field off another *within a line*. This one cannot: the exile line has no evidence and the payoff
line has no move.

So the derivation moved out to the **fold**. `CardFragment.deriveExileLinkage` runs once the whole
card's lines are merged, searches the folded script for a reader and, if it finds one, sets
`linkToSource` on every card-to-exile move. Both consumers of the fold call it — the differential's
own merge and `CardCompiler` — which is the property that keeps them from drifting.

Two things transfer. **When a construct's evidence is on another line, the answer is the fold, not a
wider rule** — the alternative was to make the exile rule emit the linked model on the majority
reading, which is precisely "reading a habit", and would have silently mis-modelled Lazav, Familiar
Stranger and Kaya, Spirits' Justice if either ever became readable. And **a fold-time derivation
needs no new line verdict**: the line still round-trips as the unlinked model, so the touchstone is
untouched and only the whole-card comparison sees the flag.

### "A card" and "target card" are two rules, and the article is the whole difference

`Graveyard` already read "exile **target** card from a graveyard" (Withered Wretch). The cemetery
cycle's "exile **a** card from a graveyard" is a different model, not a shorter spelling of one: a
target is chosen as the ability goes on the stack and can be responded to, and this is a choice made
on resolution, so it declares no `TargetRequirement` at all and gathers the candidates itself. A rule
that read the two into one model would be reading a targeting decision off a word Oracle uses here to
mean the opposite.

### The land-play trigger had a `player` axis nobody had needed

"Whenever **a player** plays a land or casts a spell" joins two events whose halves are not *self*
events, so it is two more rows of `Triggers.contractions` — the counted table of pairs Oracle
contracts with "or". Writing them exposed a live gap one module over rather than in the grammar:
`EventPattern.LandPlayedEvent` had no `player` field at all and `TriggerMatcher` compared the playing
player to the trigger's controller unconditionally, so "a player plays a land" was not expressible.
`TriggerContext.fromEvent` had no branch for the event either, so a land-play trigger resolved with an
empty context — "it" null and "that player" null. Both were fixed in the same change with the cards.
**A trigger family the grammar cannot spell is worth checking against the engine before assuming the
gap is the grammar's.**

## The set-backlog band

Every band before this one was chosen off a ranking — the tail's top row, the family that blocks the
most cards. This one was chosen off a *set's* backlog: three Innistrad: Crimson Vow cards were
implemented by hand (Ancient Lumberknot, Hamlet Vanguard, Olivia's Attendants), and the grammar was
extended until Assay read each of them whole. That is a weaker selection rule and it produced a
sharper result than its size suggests — **8,618 → 8,639 whole cards for three families**, because a
card nobody has implemented is a card whose sentences nobody has generalized either.

`just assay-ready VOW` is what makes the pairing honest: it reported **0 Assay-ready** of the set's
57 missing cards, so every card taken here was one the grammar could not read, and "did the grammar
learn to read it" is a gate the card work cannot pass by accident.

**The Doran static.** "Each creature you control with toughness greater than its power assigns
combat damage equal to its toughness rather than its power." — `AssignDamageEqualToToughness`, a
type the SDK has carried since Bedrock Tortoise and the grammar had never spelled. Two rules and one
flag, and the flag is why it is two rules rather than a slot: `onlyWhenToughnessGreaterThanPower` is
a boolean whose two values English spells in two different *places* — set, it is a clause inside the
noun phrase; clear, it is nothing at all — and a slot has one position. The subject is the one thing
in the family that is not shared with any other group static: every lord and every combat
restriction prints its group as a plural ("creatures you control get +1/+1"), and this sentence
prints a **distributive singular** ("each creature you control … assigns … *its* toughness"), so it
slots `Filters.filter` where they slot `Filters.plural`. Same `GroupFilter` value, different number
on the noun. Bark of Doran's attached form is a third row and a `constant`, because the attached
subject does not merely change the noun — it moves the qualifier to the front of the sentence as an
"as long as" clause and pronominalizes the subject, leaving no filter to slot.

**The counted entry.** "~ enters with a +1/+1 counter on it for each other Ooze you control." —
`EntersWithDynamicCounters` over a battlefield tally, 84 corpus lines, and the printed numeral is a
*rate*: "two … for each" is `Multiply(tally, 2)`, which `Amounts.scaled` already lowered for
`Statics`' pump family. So the lowering moved to `Amounts` and both families call it; a second copy
is two halves that agree until someone edits one.

Two things about it transfer. **"Other" belongs to the count**, which is the finding the
conditional-tapped-entry band recorded for "two or fewer other lands" and twenty lands had written
as arithmetic: `AggregateBattlefield.excludeSelf`, not a filter predicate — a filter that carried it
would be printable in every position a filter is, and only a *counted* noun phrase says the word. It
went into `Amounts.battlefieldCount` as a second layer crossed with `Amounts.scopes`, which is what
made Stag Beetle and Custodi Soulbinders readable in the same change.

And **the printer is chosen by domain, not by frequency.** Oracle prints both "…for each other
creature you control" and "…where X is the number of other creatures on the battlefield" for the
same model. The for-each spelling is the majority over the overlap (roughly 17 lines to 4), and it
is still the one that yields: `entersWithDynamicCounters`' `defined` row can print the *whole* of
`Amounts.count` — every zone count, life total and aggregate — while this family reaches only the
battlefield tallies, so it is registered `alternate` and the cards that print it come back as
variants. That is the counting band's rule applied unchanged, and the consequence is worth stating:
21 cards started being read and **not one card moved off its existing round trip**.

**The quantity anaphor.** "Whenever this creature deals damage, create that many Blood tokens." —
Olivia's Attendants, and the half of this band that is a *scoping* problem rather than a vocabulary
one. "That many" names the quantity the sentence before it reported, and the corpus prints those
three words after at least six different antecedents: damage dealt, cards discarded, creatures
attacking, counters removed, cards milled, permanents sacrificed. The SDK spells each as a different
`ContextPropertyKey`. So a row in `Tokens.counts` would have had to pick one and would then read the
other five into a value that evaluates to zero — round-tripping byte-for-byte and meaning a
different card, on roughly forty lines. The reversible-but-wrong class in one phrase.

The answer is the mechanism `SelfSteps.triggering` already uses for the object anaphor: register the
clause only where the antecedent can be seen. `Steps.damageStep` is a third `Cascade` beside the
source and filtered-trigger ones, `Tokens.damageClauses` is what it adds, and the four outgoing
damage trigger prefixes are its only callers — including a new one, the bare "whenever ~ deals
damage", which is a fourth event rather than a shorter spelling of the three combat rows. The
distinction exists at parse time and no remap on the built ability could recover it, which is why it
is a cascade instance and not a flag; every further antecedent is one line of `Steps` each.

`Cascade` grew a `positionScoped` parameter rather than reusing `anaphora`, because these clauses
belong in a *later* clause position too — "create that many 1/1 white Bird creature tokens, then put
a +1/+1 counter on ~" — while the object anaphors deliberately do not, `Continuations` owning that
position.

**What the differential found.** One card bug, and it is the shape this file keeps recording. Squad
Captain [M20] was an unreviewed `mtgish-tooling` render whose count was
`AggregateBattlefield(You, Creature.attacking())` — no `excludeSelf`, and *attacking* rather than
the printed "each other creature you control". Nothing is attacking during a main phase, so the card
entered as a plain 2/2 every time it was cast. It was the only card the three families newly made
comparable that disagreed.

## The second set-backlog band

[The set-backlog band](#the-set-backlog-band) again, on the same set and with the same rule: four
Innistrad: Crimson Vow cards were implemented by hand (Aim for the Head, Change of Fortune,
Crawling Infestation, Sanguine Statuette) and the grammar was extended until Assay read each of them
whole. `just assay-ready VOW` still reports **0 Assay-ready** of the set's 54 missing cards, so
every card taken here was one the grammar could not read — which is what makes "did the grammar
learn to read it" a gate the card work cannot pass by accident.

**8,872 → 9,012 whole cards** for six families, and the disproportion is the same one the first pass
found: a card nobody has implemented is a card whose *sentences* nobody has generalized, so the
families behind four cards are worth a hundred and forty.

**Mill was not in the grammar at all.** `Patterns.Library.mill` had a reader in `Amounts` for
Dreamborn Muse's "that player mills X cards, where X is …" and `Costs` knew it as a cost atom, but
the plain effect clause — "Mill two cards." — had no rule, so 93 cards were blocked on CR 701.17's
one-word verb. It is this file's pipeline with the middle taken out (a gather and one move, no
selection and no second pile), which is why it reads as a family beside the look/keep/rest layers
rather than a row inside them; the miller is a template per row for `Hand`'s reason, and
`Steps`' `you may {inner}` wrapper reached "you may mill two cards" the moment the clause existed.

**A trigger restriction is a layer over the prefix, not a wrapper over the sentence.** "…during your
turn" narrows *when the event counts* (CR 603.2), which is `TriggeredAbility.triggerRestriction` — a
field `Triggers.abilityFor` deliberately never wrote, so 250 printed lines declined. `onceEachTurn`
could be a wrapper because its rider is a second sentence; this one sits inside the `when` clause,
before the comma, so it is spliced between the prefix and the effect and becomes the product every
prefix inherits. It must *not* be read as an intervening-if: CR 603.4 re-checks that on resolution
and a restriction is not re-checked, so the two are different cards on the same English whenever the
trigger's turn ends before it resolves.

**A predefined token is a named noun, and the seven names are a closed list.** `Filters` could
already build `Artifact.withSubtype("Blood")` — but only from the words "Blood artifact", which no
card prints. Oracle names these seven by their token noun, so "Whenever you sacrifice a Blood token"
declined on the word "Blood". The domain being closed is what keeps the new row and `subtyped`
disjoint by *value* rather than by alternation order.

**A turn tally has two printed noun phrases and one value.** "…for each card you've discarded this
turn" and "the number of cards you've discarded this turn" differ in grammatical number and in the
words around them, so neither template derives from the other — but the value must not be written
twice, or a row whose spellings disagreed would round-trip byte-perfectly and mean a different card.
Hence one row carrying both surfaces, `Amounts.count` taking the plural and `Steps` the singular.
"…for each spell you've cast this turn" is declared out: its value is not a `TurnTracking` at all but
`spellsCastThisTurn`, which carries a filter and an `excludeSelf` the row would have to *decide*
rather than read.

**The self-animate is the token noun phrase, and "artifact" is a model field.** The existing animate
spells "target creature becomes a blue Serpent **with base power and toughness 5/5**"; this one
spells "this artifact becomes a **3/3 Vampire artifact creature** with haste", and the P/T changes
*position* rather than spelling, which is the criterion for two rules. The word "artifact" in the
middle is `addTypes` — the line grammar has no type line to derive it from, the same wall gift hit,
so a rule that treated it as ornament would decline every card that prints it. On a permanent that
is already an artifact the value is a no-op union, which is what makes the reading safe as well as
literal.

**What the differential found: eight card bugs, five of them one shape.** The new sacrifice prefix
made "Whenever you sacrifice a *Blood token* / *artifact* / *permanent* / *another creature*"
comparable for the first time, and five cards had it modelled as the **batch**
`Triggers.you.sacrifices(filter, batch = true)` — Gluttonous Guest, Fleshtaker, Biotech Specialist, Tolls of War,
Sandbender Scavengers, plus Unlucky Cabbage Merchant and Lightless Evangel that the same grep found
outside the compared set. CR 603.2c makes the singular wording per-permanent: sacrificing two Blood
tokens to one cost is two triggers and two life, and the batch spec paid once. The other three:
Falkenrath Forebear's "return this card **from your graveyard**" had lost its `fromZone` guard,
Mysterio's Phantasm hand-built the mill pipeline and lost `isMill` with it (so CR 701.17's "mills
that many plus four instead" could not see it), and Angel's Tomb wrote `addTypes = CREATURE` — a
type `BecomeCreature` adds anyway — where the printed word is "artifact".

Two more carry the same batch spec and are **not** changed here: Esoteric Duplicator and Rakdos, the
Muscle both bind the triggering entity through the engine's batch-sacrifice path and carry KDoc
about it, so converting them is a behavioural change with its own tests rather than a one-line swap.

`Gate.MayDecide.inlineOnTrigger` joined the presentation fold on the way past — a rendering position
("the yes/no is rendered inline on the triggering permanent rather than as a centered modal"), no
printed line names it, and its outcome-bearing siblings on the same gate stay compared.

## The Legions band

Legions is 145 cards and every one of them is a creature, which makes it the opposite of Portal in
exactly the way that is useful: Portal proved the grammar could read a set of *spells* with simple
sentences, and Legions proves it can read a set whose sentences are all about permanents that grant,
count, transform and tax. Reading all of it needed nine pieces of machinery and, after those, rows.

**Subtypes, and the case problem they exposed.** A tribal set is built out of one noun phrase —
"Sliver creature", "non-Zombie creature", "Bird and/or Cleric permanent" — so `Filters` grew a
subtype layer, its negation and its disjunction. That immediately hit something the grammar had
never met: a subtype is a **proper noun**, and `SentenceCase` lowercases every sentence start
before the grammar sees it. "Sliver creatures get +1/+0." is a whole line and
"{T}, Sacrifice a Goblin: Goblin creatures get +2/+0 …" starts a second sentence after the colon, so
undoing the lowercasing at the text boundary would mean guessing which of a line's sentence starts
were proper nouns. It belongs to the leaf instead: `Primitives.subtype` reads the lowercased
spelling, and **only for a word the SDK names as a type**, so nothing is guessed and no common noun
acquires a second reading.

That gate is the whole rule, and the differential proved why. An earlier attempt retried the line
*as printed* when the ordinary reading declined — which reads position 0 with its capital intact, and
therefore reads "**Other** creatures you control get +0/+1." as creatures of a type called *Other*.
Byte-perfect in both directions, and about a tribe Magic does not have. It bought a few dozen cards
whose first word is a subtype nobody published a list for; declining those is the better half of that
trade, and "Other" is now a real prefix on the lord rules instead.

**Costs are an atom vocabulary.** `{2}{B}, {T}, Sacrifice a Goblin` is three costs, so `Costs`
became a list of atoms plus one comma-joined run — and `{1}, {T}`, which used to be a rule, stopped
being one. A cost is also the single clause Oracle capitalizes that is **not** a sentence start:
"Sacrifice a Goblin: …" is lowercased by the case pass at a line start and left alone after a comma,
so each verb atom is instantiated twice from one template and only the capitalized instance prints.

**Lords, and grants in both of their printed shapes.** "Sliver creatures get +1/+0." is one shape
with three members — a stat modifier, a keyword, or a whole quoted activated ability — over a group
`Filters` names. The quoted grant slots `Activated` unchanged, which is what makes
"All Slivers have "{T}: Regenerate target Sliver."" a row rather than a rule. The *unquoted* grant is
its twin: "Whenever a Sliver deals combat damage to a player, its controller may draw a card." is a
`GrantTriggeredAbility` whose noun lands on the grant and never on the event, and whose subject is
"its controller" because the sentence is written from the granting card's point of view rather than
the gaining permanent's. Those third-person clauses are reachable **only** from a grant, and that is
deliberate: outside one, "its controller" means the controller of whatever the sentence was just
talking about, so a global spelling would misread "Whenever a creature dies, its controller loses
1 life" as a sentence about you.

**Counted variables.** "…gets +X/+X until end of turn, where X is the number of Elves on the
battlefield" defines its number in a trailing clause, "…equal to the number of +1/+1 counters on it"
in a prepositional one, and "…for each +1/+1 counter on it" in a third. All three put a
`DynamicAmount` where a numeral would go, so `Amounts` is one file with a count vocabulary and the
verbs that slot it.

**Morph.** The keyword was already a `Keywords` row; the band added the trigger it pays off
("When ~ is turned face up, …", 27 of the set's cards) and the effects that turn other permanents
over. Amplify came with it, and it is the one line in the grammar whose two halves land in **two
different card slots**: the SDK spells it as a bare `Keyword.AMPLIFY` plus an
`EntersWithRevealCounters` carrying the printed number, so the line denotes a keyword *and* a
replacement effect and there is no `Numeric(AMPLIFY, n)` anywhere in the corpus.

**Two smaller pieces with wide reach.** A trigger line can denote **several** abilities, because
"Whenever ~ attacks or blocks" is two events with one payoff. And a sequence's target is declared at
its first mention, which is not always the *first* clause — Fleshformer prints "~ gets +2/+2 and
gains fear until end of turn. Target creature gets -2/-2 until end of turn.", where the introducing
clause is second. `Steps` now finds the owning clause by printability rather than assuming index 0,
and at most one position can satisfy it, so the split stays deterministic.

Whole-corpus coverage went from 4,287 cards to 6,157 in the same change, and the differential's
compared population from 1,636 to 2,387 — which is again the argument for picking a set as the target
rather than picking the number.

## The counters band

Four sentences — "Put a +1/+1 counter on target creature.", the same clause aimed at the source
("…on ~.") and at the target an earlier clause chose ("…on it."), and the entry replacement
"~ enters with two +1/+1 counters on it." Whole-corpus coverage went 6,157 → **6,335 cards**, the
differential's compared population 2,387 → **2,431**, and its confirmed count 2,383 → **2,425**.

**It is the first band chosen by ranking the backlog rather than by picking a set, and the ranking is
the part worth reading.** The token table's top row was `you` at 595 implemented cards — a trigger
*subject*, which the step triggers already proved over-promises: 410 cards declined on "At the
beginning of…" and adding every prefix moved whole-card coverage by 23, because a line dies on its
first unknown token and a trigger's real blocker is usually after the comma. So the ranking that
decides work is **cards whose line dies at the verb**, where everything before it already read, and
by that measure counters are the largest family in the corpus: **1,025 implemented cards carry a
counter line the grammar could not read, and 656 of them decline on nothing else**. The verb also multiplies rather than adds —
`Triggers`, `Activated` and the modal rules all slot `Steps.step` whole, so one clause vocabulary
arrives in every context already wired. That is the opposite trade from a prefix, and the two
worked examples now sit either side of it.

**Two leaves, and both of them own a spelling no rule above them can see.** `Primitives.counterKind`
reads the noun and is gated on `CounterType.KNOWN` — the SDK's own answer to "is this a counter" —
because `CounterType` is open and an ungated leaf would read *any* word as a kind and round-trip a
counter Magic does not have. That is `creatureSubtype`'s argument, and the "Elves" → `Elve` failure it exists to prevent.

The second leaf is the **indefinite article**, and it is inside the leaf for `statModifiers`' reason:
English picks "a" or "an" from the sound of the next word, so two rules — one per article — would
leave printing undetermined by the model, which is invariant 2 rather than a preference. It can be
one leaf because the corpus states the rule without an exception: across all 34,882 Oracle texts
**no counter kind is ever spelled both ways** — 223 kinds take "a", 38 take "an", disjoint. The
letter rule predicts all but three ("an hour", "an hourglass", "a unity"), only `hourglass` is a kind
the SDK names, and `token` re-reads what it writes on every call, so a wrong article could not
survive a corpus run.

**A two-word kind needed a lookahead, and the reason is a kernel property rather than a grammar
one.** "first strike" and "double strike" are counter kinds, and a leaf reads exactly *one* regex
match — `token` does not retry a shorter one when the gate rejects — so a greedy second word swallows
the template's own "counter" and declines every single-word kind. The noun's pattern therefore spells
out what it cannot be. Worth knowing before writing any leaf that can span a space.

**The band's real risk was the anaphor, and the machinery for it already existed.** "Put a +1/+1
counter on it" means the source in "Whenever ~ attacks, put a +1/+1 counter on it" and the *target*
in "Tap target creature an opponent controls and put a stun counter on it" — both readings round-trip
byte-perfectly, so nothing but the split could tell them apart. `SelfSteps.putCountersOnSelf` and
`Continuations.putCountersOnThatPermanent` are reachable from disjoint positions, exactly as
`SelfSteps.anaphoric` and `Continuations` have been since the differential caught "Untap target
creature. It gets +2/+4" meaning the wrong creature. This is the second sentence to need both, which
is the evidence that split generalized rather than patched one card.

**What the gate found: 44 newly-compared cards, 42 of them confirmed, and 2 divergences that are one
finding.** Landing on top of the divergence sweep is what makes that legible — against a baseline of
4 the band's own contribution is readable directly, where against 122 it would have been noise.

- **A card says "another" where its text says "an" — 8 cards.** Donatello, Way with Machines and
  Mm'menon, Uthros Exile both print "Whenever **an** artifact you control enters" and are authored
  with `binding = OTHER`, which excludes the source. The corpus maps the two spellings correctly
  almost everywhere — 33 cards print "an" and bind `ANY`, 40 print "another" and bind `OTHER` — so
  these are the exceptions rather than a convention, and a grep finds six more: Rimefire Torque,
  Airbender Ascension, Path of Discovery, Gossip's Talent, Death Match and Mana Echoes.
  **It is unobservable on all eight today**, and saying so is the honest half: every one of them is
  an enchantment or artifact triggering on a creature entering, so the source can never *be* the
  entering permanent and the binding never gets to matter. It is latent rather than harmless — an
  effect that makes Donatello an artifact as it enters is all it takes — and it is **not folded**,
  because folding would stop the gate noticing the first card where the binding is observable.

That is the whole of it: both new divergences are that one finding, and nothing else the band
brought into the population disagreed. A third — Invigorating Boon, the "you may on a triggered
ability" spelling — was divergent when the band was written against the pre-sweep baseline and is
not any more, because the sweep fixed that family while this was in flight.

**No new bug in a hand-written card**, and that is worth recording beside the aura band's same
result. Every bug this gate has found — Meteor Golem, Voltaic Construct, Dwarven Miner, Recollect
and Eternal Witness, and the 22 the sweep turned up — was a clause lost *inside a filter on a longer
sentence*. A counter sentence is short and has one filter, which is the same reason the auras added
none: there is very little in it to drop.

## The equipment band

`Equip {§}` was the **largest single sentence shape in the corpus** — 563 cards, against 342 for the
next one — and the last of Phase 1's two headline findings still declining. It is now read, together
with the two attached-permanent sentences an Equipment shares with an Aura. Whole-corpus coverage
went 6,335 → **6,400 cards**, byte-exact lines 22,944 → **23,861**, and the differential's compared
population 2,431 → **2,449**, every one of the 18 new cards confirmed.

**The band is two changes in two different files, and which half went where is the whole point.**

**The noun is normalization's.** An Equipment prints "Equipped creature gets +2/+0." for a model that
is *byte-identical* to an Aura's: the static's affected set is `GroupFilter.attachedCreature()` —
`Permanent` scoped to `AttachedTo` — which says "the thing this is attached to" and nothing about
auras, so Bonesplitter's golden and Holy Strength's carry the same `ModifyStats`. Which word a card
prints is a function of its type line, exactly like the self-reference noun, and the model has
nowhere to keep it. A second grammar rule would therefore have given one value two printed forms and
left `unparse` to choose — ambiguity by construction, which is invariant 2 rather than a preference.
So `Normalizer.canonicalizeAttachmentNoun` abstracts "equipped creature" onto "enchanted creature"
and restores the printed word positionally, and *every* static rule in `Statics` reads both card
classes without knowing there are two. `Statics`' KDoc predicted this pass before it existed; the
band carried the prediction out rather than revising it.

**The keyword is a line rule, because equip is lowered rather than stored.** "Equip {1}" is
`CardDefinition.equipCost` *plus* a synthesized activated ability carrying CR 702.6a's attach effect,
sorcery timing and target requirement. That is one printed line filling two slots in two different
objects, which is `Grammar.amplifyLine`'s shape and the reason `CardFragment` grew an `equipCost`
field — a fragment is the only place a line's two contributions can meet.

**The rule does not reproduce the lowering; it calls it.** `CardBuilder.equipAbility`'s body moved to
`ActivatedAbility.equip` in the same change, and both callers use it. A second copy in `grammar/`
would have agreed with the cards exactly until someone edited one of them, and the differential would
then have reported every Equipment in the corpus over a change nobody made to a card. It is the one
place the module's "build through an SDK facade" rule needed the facade to be *created* first, since
equip's curated surface was a DSL method a parser cannot call.

**`equipCost` is the first compared field outside `CardScript`.** Comparing only the ability would
confirm an Equipment that can never be equipped: `CardValidator` requires an Equipment type line
wherever the field is set and `CardLinter` reads it to decide whether a permanent can ever attach, so
a card carrying the ability without the cost is a different — and worse — card. The differential's
header now names it beside the script slots.

**The band is also the third worked example of a decline rank overstating its work**, and this time
the overstatement was measured in advance rather than after. Of a 400-card sample blocked by
`Equip {§}`, 248 declined on *nothing but* equipment-shaped lines — which predicted ~350 whole cards.
The actual figure is 65, and the gap is one word: the sample counted "Equipped creature gets +2/+2
and has trample **and** lifelink" as an equipment shape, and the grammar's joined sentence takes one
keyword rather than a run. So the prediction was right about which cards the band reaches and wrong
about which *lines* it finishes. The residue is now visible and small: 385 cards decline on nothing
but an "Enchanted creature …" sentence, and their tail is genuinely long — the largest single one is
10 cards ("doesn't untap during its controller's untap step"), and a keyword-run generalization of
the joined form is worth 22. There is no fourth large family hiding behind this one, which is the
useful half of the finding.

## The spell-cast band

"Whenever you cast a noncreature spell, …" — the spell-cast triggers, and with them the first noun
phrase the grammar has for a **spell** rather than a permanent. Whole-corpus coverage went
6,400 → **6,583 cards**, byte-exact lines 23,861 → **24,139**, and the differential's compared
population 2,449 → **2,495**.

**It is the second band picked by ranking the backlog, and the ranking method is the part that
changed.** The counters band ranked by "cards whose line dies at the verb"; this one ranks by *what
the grammar could not read* — every declined line is re-parsed, the parse's death offset taken, and
the **tail from that offset** is what the families are keyed on. That is the one key that neither
over- nor under-counts a prefix: a line that dies at "you cast" has already read "Whenever ", so the
family it names is the missing *event* rather than the word the report's table shows. By that
measure a spell-cast event is far and away the largest family in the corpus — **504 cards decline on
nothing but a spell-cast trigger**, against 263 for the next one, and 936 touch one.

**And it was measured before it was written, which is the habit the equipment band's overstatement
bought.** Substituting a known-good prefix ("When ~ enters, ") into all 712 of those cards' declined
lines and re-parsing says how many payoffs the grammar can already read: **252 of the lines and 234
whole cards**. The band delivered 183, and the residue is nameable rather than mysterious — the
`SpellCastPredicate` riders ("from your hand", "a kicked spell", "a spell that targets ~"), the
colour disjunction ("a blue or black spell"), "a colorless spell", and "your first spell during each
opponent's turn", which is not an each-turn ordinal at all. For comparison, the same measurement run
on modal spells — the family the token table and the shape table both rank first — says **126 whole
cards**, because a modal card is finished only when *every* one of its bullets reads.

**The whole band is rows plus one noun phrase, and no SDK change at all.** `SpellCastEvent`,
`NthSpellCastEvent` and `CastThisSpellEvent` were already modelled with curated facades in front of
them, so this is the cheapest thing the module can be doing: a grammar gap whose answer was already
written, and which the differential confirms the moment it parses.

- **The noun phrase is [`Spells`](src/main/kotlin/com/wingedsheep/assay/grammar/Spells.kt), and it is
  a family rather than rows in `Filters` because of the head noun.** A permanent phrase's head is the
  card type ("creature", "nonbasic land"); a spell phrase's head is the literal word "spell" with the
  card type in front of it as an adjective. `GameObjectFilter.Creature` is therefore printed
  "creature" in one file and "creature spell" in the other — one printed form per model in two
  disjoint positions, not two forms for one. The layers are a deliberate *subset* of `Filters`',
  because a spell has no controller, is never tapped or attacking, and has no power to compare: what
  is left is the three axes a card carries on the stack, its types, its colour and its mana value.
- **The subtype join is "or" here and "and/or" there, and that is not two spellings of one model.**
  `Filters.anySubtype`'s inner is a type noun, so the value it builds always carries a card-type
  predicate under the `Or`; this one never does. Deriving the join from the head noun would be a rule
  reading a templating habit instead of a model.
- **The caster is a field on the event, so "you" / "an opponent" / "a player" are three rows over one
  skeleton** — not a subject vocabulary in a slot, which would also let the rule print "each player
  casts", a sentence no card writes.
- **The effect clause is `Steps.triggeredStep`, for the filtered-trigger reason.** The event names an
  object of its own — the spell being cast — so "it" in the payoff is that spell, the third anaphor
  position exactly as a filtered enters-trigger is. "When you cast this spell" is the one row that
  takes the *source* cascade instead, and it has to: there the spell being cast **is** the source.
- **Widening `filteredTriggerRule` is what made the family rows.** Its `article: Boolean` became a
  noun-phrase parameter, so a cast trigger passes `Spells.indefinite` through the identical rule the
  enters and becomes-blocked triggers use, and nothing about the shape was copied.

**What the gate found: 46 newly-compared cards, and 4 divergences that are four different things** —
which is roughly the ratio the differential is supposed to have, and the first time a band has
produced one of each kind.

- **A parser bug of the reversible-but-wrong class — Storyteller Pixie.** The subtype layer read
  "an **Adventure** spell" as `Any.withSubtype(Adventure)`. The card is right and the grammar was
  wrong: CR 715.3 makes an Adventure spell one *cast as* an Adventure, which is what
  `SpellCastPredicate.CastAsAdventure` says in its own KDoc — "this is about how the card was cast,
  not what the card is" — and the same adventurer card cast as its creature half does not satisfy it.
  The reading round-tripped byte-perfectly and denoted a trigger the engine would never fire, which
  is precisely what the touchstone structurally cannot see. Fixed by spelling the phrase as a row of
  its own and having `Spells.spellSubtype` refuse the word, since one printed form with two models is
  ambiguity by construction rather than a preference.
- **A card bug of the bare-tribal-noun class — Adeliz, the Cinder Wind.** "Wizards you control get
  +1/+1" filtered on `Creature.withSubtype(Wizard)`; a bare tribal noun names every *permanent* with
  the subtype, which is the reading Zombie Master proves by printing both spellings on one card. It
  is the residue of the migration that closed that finding: Adeliz was not in the compared population
  then, and is now. Unobservable today, and fixed for the same reason the other 103 were.
- **A card bug of the "you may" class — Daring Archaeologist.** "You may return target artifact card
  from your graveyard to your hand" was spelled `optional = true` on the *target requirement*, which
  is the SDK's phrasing for "up to one target" — a strictly different ability, and exactly the
  conflation the trigger-`optional` collapse removed from the engine. The consent belongs on the
  ability. Fixed with the scenario test that asserts the observable halves: the requirement's minimum
  is 1, and declining asks for no target at all.
- **The standing `ManaColorSet.Specific` finding, recurring — Spider Manifestation.** "{T}: Add {R}
  or {G}." as one `AddManaOfChoiceEffect` where 165 cards write two abilities. The README's own note
  said none of the thirteen was compared "because each one's rider declines anyway"; this band read
  the rider. Read afterwards and classified a **card bug**: the note says `Specific` earns its place
  on the riders the two-ability form cannot express, and this line has no rider — the card was in the
  wrong group. Fixed to two abilities, with a scenario test. The finding below is unchanged and still
  not folded.

**Where the ranking points next.** On the same tail ranking, the row under `you cast` at 504 was
`When ~` at 263 and then a flat run — `enchanted creature` 183, `for each` 175, `Until end of` 170,
`Each player` 165 — and none of those is one sentence the way a cast trigger is. (Those counts are
the pre-band measurement and can only have risen, since a card blocked by two families was
sole-blocked by neither.) A flat tail is the shape the equipment band's residue had, and it is the
signal that the next target is a *set* rather than a family.

## Bloomburrow's second pass

The [Bloomburrow band](#the-bloomburrow-band) left the set at 60 of 280 and named what was next.
This is that list, worked from the top down, and it is the first band aimed at a set that already
has one — which makes it the cleanest measurement of what a *second* pass costs. The answer is
**rows in six existing families and no new machinery**: the set went 69 → **83 cards** and the
corpus 8,364 → **8,516**, against 27 added lines in `Triggers`, 17 in `Conditions` and 36 in
`Steps`.

**A trigger event with a number in it.** Expend is Bloomburrow's own keyword action — "you spend
your Nth total mana to cast spells this turn" — and `dsl.Triggers.you.expends(n)` is the whole spec, with
the watched player frozen at `Player.You` because that is the only subject Oracle prints. So it is
the first prefix in [`Triggers`](src/main/kotlin/com/wingedsheep/assay/grammar/Triggers.kt) that is a
`slottedTriggerRule` over a **number** rather than over a noun phrase, and the leaf is
[`Primitives.cardinal`](src/main/kotlin/com/wingedsheep/assay/grammar/Primitives.kt) rather than
`Cardinals.word`: Oracle writes "expend **4**" where it writes "draw **two** cards". Ten cards print
the family, at two thresholds, and nothing in the sentence says those are the only two — which is
the whole reason the threshold is a slot and not ten rules. Because the prefix slots `Steps.step`
whole, every one of those cards' payoffs arrived for free, and the two that did not (Byway Barterer's
"discard your hand. If you do, draw two cards", Muerra's play-from-exile) are ordinary step gaps
rather than expend gaps.

**The Bats' condition vocabulary.** Bloomburrow's white-black half checks the turn's life history
five different ways, and `Conditions` names all five, so all five are `constant` rows beside
`WasBargained` and `WasKicked` — the same durable-fact reads. The one worth stating is
`YouLostLifeThisTurn`: it is printed in the *present perfect* — "As long as **you've** lost life this
turn" (Essence Channeler) — where the other four are past simple, and the only other card in the
corpus whose text contains "you lost life this turn" is Ludevic, Necro-Alchemist, whose clause is
about a player *other* than you and is therefore a different model. So the perfect is not a second
spelling to choose between under the one-printed-form-per-model invariant; it is this condition's
only one, and the check was a corpus grep rather than a guess.

**The set-shaped pick that paid corpus-wide.** Two of the rows are the reason the corpus number moved
eleven times as far as the set number. "Each opponent loses 2 life" is a `countedStep` beside
"target player loses 2 life" and "~ deals 2 damage to each opponent" is a `countedStepPair` beside
"…to target opponent" — one verb over a recipient the model *names* instead of one it targets, which
is why they are rows rather than a player slot inside the targeted rules: a slot spanning both would
let the grammar print a targeted clause without its target requirement. Bloomburrow prints them on
five cards. The corpus prints them on six hundred.

**What it found.** Four hand-written cards, and three of them are one shape — the bare tribal noun
typed as `IsCreature` where the printed noun names only a subtype, the same class the 103-card
migration fixed everywhere the grammar could already see. Brambleguard Veteran's "Raccoons you
control", Obyra, Dreaming Duelist's "another Faerie you control" and Stromkirk Bloodthief's "target
Vampire you control" were all invisible before, because nothing had read a bare tribal noun in those
three positions. The fourth is Silverquill Charm holding the counter type as the string `"+1+1"`
rather than `"+1/+1"`, which `CounterTypeFilter.Named` fails *open* on — so it works today and would
stop working the moment anything compared the name. A fifth, Corpseberry Cultivator, is fixed only
half way and named below.

**Gift is what is left, and it is declined on purpose.** It is the set's largest family by a wide
margin — 22 cards, over the `Gift a card` keyword line and the `If the gift was promised, …` rider —
and the reason it is not here is a *shape* rather than an amount of work. The printed line denotes
two different models depending on the card's type. On a permanent it is
`KeywordAbility.Gift(kind)` plus the enters ability `giftEnterTrigger` lowers from it, which a line
rule can build by calling that lowering exactly as `equipLine` calls `ActivatedAbility.equip`. On an
instant or a sorcery there is no permanent to trigger off, so the promise is folded into the spell's
own resolution as `Patterns.Mechanic.giftSpell`'s two modes — with per-mode targets, per-mode prose
labels and a `ChooseOpponentForSourceEffect` spliced in — and `CardValidator` *rejects* the keyword
on a non-permanent. A line rule cannot tell those apart, because the fact that separates them is the
type line and the line grammar is deliberately type-line-blind (`Reminders` and `CardCompiler` are
the only things here that read one). Worse, the spell form is not a line construct at all: its model
has no keyword and no trigger, so line one's contribution depends on line two, and `CardFragment` is
a per-line value by design.

Both halves were written and both were reverted, and the differential is what settled it: with the
keyword line and the two gift conditions in, Nocturnal Hunger and Valley Rally started being read
*whole* — as an instant carrying a gift keyword the validator forbids, plus a resolution-time
condition the SDK's own KDoc says is permanents-only. That is the reversible-but-wrong class in a new
position, so gift stays declined and counted. It needs one of two things, neither of them Assay work:
a `KeywordAbility.Gift` the SDK admits on a spell (so both card types share one shape), or a
face-level rule that may read the type line.

**Two forage findings, both closed in the same change.** They were reported as standing findings
first and then fixed, and they are worth reading together because one was an SDK gap and the other
was a fold.

The gap: Corpseberry Cultivator prints "Whenever you forage, put a +1/+1 counter on this creature."
and the card folded that counter into its *own* forage's `afterEffect`, so a forage from any other
source did not grow it — there was no forage event in `EventPattern` to trigger off. There is now
(`Triggers.you.forages()`), and the shape it took is the transferable part: a keyword action that
is sometimes a **cost** and sometimes an **effect** cannot be observed from one place. The three cost
contexts share `ForageCostResolver.pay`, so the event is emitted there — as one wrapper over that
function's four exits rather than a line in each, so a mode added later cannot forget it. The effect
form lowers to generic gather/select/move and sacrifice effects with nothing forage-shaped to emit
from, so it carries a marker (`Effects.Foraged()`) *inside each of `Patterns.Mechanic.forage`'s two
modes* — which is also what gives the "only if it actually happened" property for free, since forage
has no "even if you can't" clause and a declined forage runs no mode. Waterbend is split the same
way; collect evidence gets away with one site only because its effect form delegates to its cost
resolver. Wiring a new event into the trigger path means **two** `when` branches in `TriggerIndex`
(the SDK pattern *and* the engine event), both of which fall through to `emptyList()`, plus
`TriggerMatcher` and `TriggerContext` — miss any one and the trigger compiles, ships and never fires.

The fold: the two cards printing "you may forage. If you do, …" held it two different ways — Bushy
Bodyguard as `Effects.May(forage(afterEffect = …))`, Treetop Sentries as
`ReflexiveTriggerEffect(forage(), optional = true, …)`. The printed text settles it and the corpus
agrees without being asked: **"If you do" is one resolution and "When you do" is CR 603.12's
reflexive trigger**, a second stack object with its own priority window. Across 87
`ReflexiveTriggerEffect` cards and 312 `Effects.May` cards, *zero* `Effects.May` card prints "When you
do" — so Treetop Sentries was not a style divergence but a rules bug, giving opponents a response
window the printed card does not create, and rendering its own prompt as "… When you do, draw a
card". It is a `Effects.May` now, leaving Curious Forager ("**When** you do, return target permanent
card…") as the set's sole and correct reflexive trigger. Two cards elsewhere in the corpus carry the
same contradiction and are named in the PR rather than fixed here.

With one canonical form to print, a forage band in the grammar is now writable — "you may forage.",
"you may forage. If you do, …" and "Whenever you forage, …" over four BLB cards. It is deliberately
not in this change: the band is Assay work and these two were card and engine work.

## The Bloomburrow band

Bloomburrow is 280 cards, every one of them implemented by hand here, which makes it the first set
picked *because* the goldens exist: every line it declines is a grammar gap whose known-good answer
is already written, and the differential confirms each one the moment it parses. The band took the
set 42 → **58 cards** and the whole corpus 6,583 → **7,177**, and it is four pieces of machinery plus
rows — the ratio the module's "cards covered per rule" curve is watching for.

**A granted keyword is a run, not a keyword.** `Keywords.keywordRun` spells "trample",
"lifelink and indestructible" and "trample, hexproof, and indestructible" as the list the model
actually holds, and every grant position slots it: to a target, to a group, to the source, to the
enchanted permanent. It *replaced* rules rather than adding them — `SelfSteps` carried a
two-keyword rule with no singular sibling, which is what a family looks like before it is one, and
`Statics.conditionalSelfStatic` collapsed a `pairForm` boolean into a three-member enum that also
gained the keyword-only sentence ("As long as you've lost life this turn, ~ has flying and
vigilance") for free. One grant is the bare effect and several are a composite, because that is what
`CompositeEffect` means and what every hand-written card holds; a rule that printed the singular as
a one-element composite would have disagreed with all of them.

**A token's count, colours and keywords are slots.** Six rows out of two axes — the count ("a",
a number word, "X") and the keyword rider — plus a colour *run* with `keywordRun`'s shape over
`Set<Color>`. The sets have no order and the printed sentence needs one, so colours print WUBRG and
keywords print in `Keyword`'s declaration order: both are `Color`/`Keyword`'s own, and a card that
built its set the other way round still prints the sentence Oracle prints. The predefined nouns
(Food, Treasure, Clue, Blood, Map, Lander, Shard) are a second family, each row calling the facade
the SDK publishes for it — with "investigate" deliberately left out, because CR 701.16a makes it the
same model as "create a Clue token" and two canonical spellings would leave printing undecided.

**An ability word is printed shape, and belongs to normalization.** CR 207.2c: *"they have no
special rules meaning and no individual entries in the Comprehensive Rules."* So `Landfall — `,
`Threshold — ` and `Valiant — ` come off the line, are recorded per line index, and go back on in
`restore` — the alternative being a grammar rule per ability word wrapping every sentence the grammar
already reads, which is the multiplicative cost "lift, don't re-spell" exists to refuse. The list is
**CR 207.2c's, verbatim, rather than a pattern**: CR 207.2d's *flavor* words have the identical
printed shape and are unbounded, and so is a Saga's `I —` and a Class's `Level 2 —`. Worth 106 cards
corpus-wide on its own, and it is what let the differential see the landfall bug below.

Then three rows: Valiant's trigger (one `TriggerSpec` the SDK already publishes), "deals N damage to
target opponent", and Threshold's graveyard count — which turned the hand-size comparison into a
two-member shape over (player, zone, direction).

**What it found.** Fifteen bugs in hand-written cards and one in `mtg-sdk`, every one surfaced by the
differential on the day a line stopped declining:

- **`Triggers.a(GameObjectFilter.Land.youControl()).enters()` was `TriggerBinding.OTHER`** — one facade, 29 cards. No landfall
  ability prints "another"; the distinction is invisible on a creature and load-bearing on a *land*
  with a landfall trigger, which under `OTHER` would silently not see itself enter.
- **Five more bare-noun-is-permanents cards** — Kargan Dragonrider, Corsair Captain, Lathliss,
  Inside Source, Voice of the Woods, all `IsCreature` where the printed noun names only a subtype.
  The same class the bare-tribal-noun migration fixed; these were never comparable before.
- **Sunstar Expansionist read its intervening "if" as a resolution-time gate** — "When this creature
  enters, **if** an opponent controls more lands than you, …" is CR 603.4, checked when the trigger
  would go on the stack *and* again on resolution, not a `Gate.WhenCondition` that always triggers.
- **Seven BLB cards printed text the card does not have** — five keyword runs in the wrong order
  (Scryfall prints "Reach, vigilance"), Hunter's Talent on the pre-Bloomburrow "enters the
  battlefield" wording, and Quaketusk Boar with no `oracleText` at all.
- **Shocking Sharpshooter restated a documented default** — `damageSource = Self` is what `null`
  already means for a permanent's own triggered ability. 72 other cards carry the same redundancy
  and will surface as the grammar widens; it is *not* folded, because the field means something
  when it is set to anything else.

**Where the ranking points next, inside this set.** Gift is the largest family left by a wide margin
— **17 BLB cards are sole-blocked by it** — and it is two halves rather than one: the `Gift a card`
keyword line and the `If the gift was promised, …` rider, the second of which needs its base clause
to read first. After it: the Class levels (`{3}{U}: Level 2`, 10 cards), modal spells (8), and
"Spend this mana only to cast …" (6).

That list is what [Bloomburrow's second pass](#bloomburrows-second-pass) worked, and gift is the one
row on it that came back with an answer other than a rule — see that section for why the printed
line means two models and the grammar declines it on purpose.

## The cost band

What you pay, everywhere you pay it. Whole-corpus coverage went 7,177 → **7,451 cards**, byte-exact
lines 24,993 → **25,377**, the differential's compared population 2,698 → **2,747** — and, being an
`mtg-sdk`-shaped band, it needed no new SDK type at all: every atom it reads was already in
`CostAtom`, waiting for a sentence.

**It is the largest band the tail ranking has produced, and the probe agreed with it before a line
was written.** Ranked by the parse's tail, the top rows are the modal bullets and a scatter of
trigger prefixes; the cost family does not appear as a row at all, because a cost is *the text before
a colon* and the tail keys on what came after. Ranking the colon lines directly — substituting `{T}: `
for every cost the grammar could not read and re-parsing — says **465 whole cards are blocked on
nothing but the cost clause**, against 104 for the modal band and 111 for cost reduction. A second
probe, greedy over the individual atoms, ranked the rows: "Discard a card" alone finishes 86 cards,
counter removal 49, the singular tap 35, "Sacrifice another" 35. The band delivered **274**, which is
the sum of exactly the rows that were written; the residue is named below and each piece of it is a
different band.

**One vocabulary, two contexts, because the SDK says so.** `CostAtom`'s own KDoc calls itself "the
one cost language": a payable thing is declared once and each *context* carries it through its own
`Atom` wrapper. Assay had it the other way round — `Costs` read a list of cost sentences for an
activated ability, and `Restrictions.additionalCostLine` was a separate rule that read
"sacrifice {filter}" and nothing else. Two vocabularies over one English. So `Costs.atoms` is now a
`Phrase<CostAtom>`, and the two contexts are two *lifts* of it. Adding "discard a card" to the
activation side gave "As an additional cost to cast this spell, discard a card." for free, and the
test for that property is one assertion in each of the two files.

**What is deliberately *not* an atom is the other half of the argument.** "Sacrifice ~", "Exile ~",
`{T}`, `{Q}`, "Exert ~" stay `AbilityCost` cases and are unreachable from the spell side — for the
reason `CostAtom` gives for keeping `excludeSelf` off it: *a spell being cast has no source
permanent*. That is a rule rather than a gap, and `RestrictionsTest` asserts the decline.

**Capitalization stopped being an `alternate` and became a parameter.** A cost atom is the one clause
Oracle capitalizes that is not a sentence start, so while costs lived in one position the lowercase
spelling could be an `alternate` — parseable, never printed. It no longer holds: in
"As an additional cost to cast this spell, **sacrifice** a creature." the lowercase form is
*canonical*. The vocabulary is therefore a function of its leading word's spelling, instantiated
twice, which is also what stops a row existing in one capitalization only.

**Three card bugs, all of the same kind, all invisible in play.** The differential went 0 → 3 the
first time the gate could read a cost's noun phrase, and every one of them was a hand-written card:

- **Wirewood Symbiote** and **Fungal Plots** spell "an Elf you control" and "two Saprolings" as
  `GameObjectFilter.Creature.withSubtype(…)`. A bare tribal noun means any *permanent* of that
  tribe — the same correction the 103-card migration made everywhere the grammar could already see,
  and these two survived it because their nouns were inside a **cost**, which nothing read until now.
  Unobservable today, since every printed Elf and Saproling is a creature.
- **Gene Pollinator** writes `Costs.TapAnotherPermanent()` for "Tap an untapped permanent you
  control" — a text with no "another" in it, and a filter left at the facade's unqualified default
  where the noun is "permanent". The `excludeSelf` restated what the co-paid `{T}` already
  guarantees.

**Where the ranking points next, in this family.** The same greedy probe names the rows left, and
they are three different bands rather than more rows:

- **The self costs that are activated from another zone** — "Discard ~" (25 cards) and
  "Exile ~ from your graveyard" (22). Both need `ActivatedAbility.activateFromZone`, which the cost
  clause *determines* — you cannot discard a permanent, and "from your graveyard" says where the card
  is. That makes the cost rule's result a pair of (cost, zone) rather than a cost, which is a change
  to `Costs.cost`'s type and to `Activated`'s four call sites: a band of its own, not a row.
- **The keyword-labelled costs** — "Exhaust — {5}{U}{U}" (6), "Power-up — {5}{G}{G}" (8),
  "Boast — {4}{R}" (7), "Max speed — {3}" (10), "Renew —", "Forecast —", "Waterbend". Each is a flag
  on `ActivatedAbility` plus a printed prefix; one shape, seven rows.
- **Filter gaps, not cost gaps** — "Sacrifice a Food" (14) and "Sacrifice another creature or
  artifact" decline in [`Filters`](src/main/kotlin/com/wingedsheep/assay/grammar/Filters.kt), not
  here: the artifact subtypes the SDK publishes no list for, and the type disjunction.
- **`{S}`** (20 cards) is an **SDK gap** — `ManaCost` cannot express snow mana, so `Primitives.manaCost`
  declines rather than inventing a symbol. That one is `add-feature` work.

## The spell-cost band

What a spell costs, and what changes it. Measured on its own against the 7,451 this band and the
modal band branched from, whole-corpus coverage went to **7,577 cards**, byte-exact lines 25,377 →
**25,551**, and the differential's compared population 2,747 → **2,795**; merged with the modal band
the two compose to 7,714 and 2,832. Like the cost band before it, no new SDK type:
`ModifySpellCost` already had every field.

**The probe picked it, and it picked it against both other rankings.** On the tail ranking the
family reads 265 cards blocked and 112 sole-blocked, which is fourth. What moves it to first is step
two — substituting a known-good line for the family's own span and re-parsing — because this family's
span is the *whole line*, so the substitution is exact rather than a prediction:

| family | tail rank `sole` | probe: whole cards finished |
|---|---|---|
| **`This spell costs …`** | 112 | **112** |
| modal (`Choose one —` + bullets) | 0 (363 reached) | 75 |
| `~'s power and toughness are each equal to …` | 67 | 68 |
| library look-at-top-N | 119 | 64 |
| `Whenever one or more …` | 130 | 32 |
| fronted `Until end of turn, …` | 186 | **0** |

That last row is the whole argument for step two in one line: the largest sole-blocked count in the
table finishes *nothing*, because every one of its payloads is a construct the grammar also lacks.

### The shape: one sentence, three vocabularies

`ModifySpellCost(target, modification, gating)` has three fields, and the printed sentence has
exactly three variable parts, so [`SpellCosts`](src/main/kotlin/com/wingedsheep/assay/grammar/SpellCosts.kt)
is their product rather than one rule per sentence:

```
  <subject> cost(s) <amount> less|more to cast <clause>.
     │                 │            │             └── nothing · if <condition> · for each <count>
     │                 │            │                 · if it targets <filter> · , where X is <var>
     │                 │            └── the direction: two SDK families, not a sign
     │                 └── generic or coloured: also two SDK families, split on the printed cost
     └── this spell · spells you cast · <quality> spells you cast · <quality> spells
```

The subject is a slot shared by every sentence, which is why "Creature spells you cast cost {1} less
to cast." cost one row rather than a parallel set — 148 cards arrived with the same five clauses the
`This spell` subject uses.

### Filters, instantiated a third time: spell position

A spell on the stack **is not a permanent**, and two rules follow from that fact rather than from a
spelling:

- A bare subtype in spell position means `Any.withSubtype`, not the battlefield noun phrase's
  `Permanent.withSubtype` — the reading the differential took 103 cards to settle for the
  battlefield. So `Filters.spellQuality` is the cascade instantiated for the position, exactly as
  `SelfSteps.retargetable` is instantiated per anaphor, and the bare-subtype row there is
  **canonical** where the battlefield one is an `alternate`.
- A `StatePredicate` — tapped, attacking, face-down — is a fact about a permanent, so a spell filter
  may not carry one. That guard is why Dream Chisel *declines*: its
  "Face-down creature spells you cast cost {1} less to cast." has a dedicated
  `SpellCostTarget.FaceDownYouCast`, and reading it as a creature filter with `IsFaceDown` on it is
  a different value that prints back byte-identically. The differential caught it; the guard closes
  it rather than folding it.

### The finding: `FixedIf…` restates `OnlyIf`, and the corpus is split

`CostReductionSource` carries `Fixed`, `FixedIfControlFilter`, `FixedIfCreatureAttackingYou`,
`FixedIfCreatureDiedThisTurn` and `FixedIfVoid`. Every one says "reduce by *n* when *P* holds",
which is what `ReduceGeneric(n)` under `CostGating.OnlyIf(P)` says — and the hand-written corpus
writes the same sentence both ways, 21 cards each.

The grammar emits **the gate**, and the reason is reach rather than counting: its condition slot is
the whole of `Conditions`, so one rule reads every "… if <condition>" sentence the grammar will ever
know, while the `FixedIf…` cases are five sentences that cannot become six without an SDK change.
The one exception is `FixedIfAnyTargetMatches`, which stays canonical for "if it targets …" because
what it tests — the spell's own target list — is not a `Condition` and has no gate spelling.

So seven goldens diverge on purpose, and that divergence *is* the finding: **the `FixedIf…` family
should fold into `OnlyIf`**, and until it does, two cards printing one sentence carry two models.
`Ghalta, Primal Hunger` is the same finding one level down — `TotalPowerYouControl` against
`TotalPropertyAmongPermanentsYouControl(Power, Creature)`, which the SDK's own KDoc already calls
the generalization of it.

### Leonin Vanguard: an intervening-if that lost its scope

Widening `Conditions` made this line readable, and the differential immediately reported it:

> At the beginning of combat on your turn, **if you control three or more creatures**, this creature
> gets +1/+1 until end of turn **and** you gain 1 life.

`Steps.conditionalClause` slotted a single atom and sat inside the clause run, so the condition
scoped the *first* clause and the second was joined after it. That round-trips byte-exactly and means
something else — and inside a trigger it means something else in the rules, because `Triggers` lifts
a **top-level** gate into `interveningIf` (CR 603.4, re-checked on resolution) and a gate buried
under a `Composite` is not top-level. The ability silently lost its intervening-if.

The fix is the one the pay-gates already carry, applied to the same shape: the rule's consequence is
a clause *run*, and the rule is sentence-terminal — out of `simpleClause`/`laterClause`, into
`clause`, with `gatedConsequence` as its slot so no second gate can open inside it. This is
Kalastria Highborn's lesson a second time: **a gate's scope runs to the end of the sentence.**

Making it terminal cost twelve cards of the shape "Counter target spell. **If you control a blue
creature, draw a card, then discard a card.**", which the ledger's diff reported the moment it was
re-baked — the artifact doing exactly the job it was committed for. The answer is not to relax the
rule but to name the position: `runEndingInScopedClause` is a run of ordinary clauses that *ends* in
a scoped one, with the scoped clause as the phrase's last slot so nothing can follow it. The
intermediate fix that only widened the full-stop join was wrong and the gate said so within one run
— "…draw a card, then discard a card." had two readings, the condition over both clauses or over the
draw with the discard joined after, which is the same scope leak one join further along.

### Card bugs it found, all of one known class

Five hand-written cards spell a **bare tribal noun** as `Creature.withSubtype` where the settled
reading is `Permanent.withSubtype` — the 103-card migration's rule, in positions that migration did
not reach (a cost gate's condition, a target filter, a lord's group). They are reported rather than
fixed here, because each lives in a different era module and the fix re-blesses the corpus-wide card
snapshot:

| card | where |
|---|---|
| Goblin Warchief [SCG] | "Goblins you control have haste" |
| Krosan Warchief [SCG] | the regenerate target |
| Grow Extra Arms [SPM] | the target filter |
| Tombstone, Career Criminal [SPM] | "target Villain card from your graveyard" |
| Dragon's Prey [TDM] | "if it targets a Dragon" |

### What is left in the family, with counts

- **The subject vocabulary** — "Instant and sorcery spells you cast" (20 lines) needs the type
  disjunction in its adjectival form; the bare colours ("Red spells", 25) and the remaining subtypes
  are rows in `Filters.spellQuality`, not new sentences.
- **`CostGating.NthOfTypePerTurn`** — "The first spell you cast each turn costs {1} less to cast."
  (6 goldens): a subject shape rather than a clause, and the `gating` field's third case.
- **The leading condition** — "If you weren't the starting player, this spell costs {1} less to
  cast." (3). Both orders exist for one model, so it is an `alternate` of the trailing form, exactly
  as the conditional statics do it.
- **`Conditions` itself** is the ceiling on the "if …" clause and always will be: 74 lines print a
  condition, and the grammar names eleven. Every row added there also enriches every intervening-if,
  every cast restriction and every conditional static — which is why it is the highest-leverage
  place left in this family and not a member of it.

## The modal band

"Choose one —" and the rows under it. Measured on its own against the 7,451 both this band and the
spell-cost band branched from, whole-corpus coverage went to **7,588 cards** and the differential's
compared population 2,747 → **2,784**; merged with the spell-cost band the two compose to 7,714 and
2,832, because they share no lines. It is also the first band that made the *line count go down*:
2,040 bullet rows stopped being counted as abilities of their own, because they never were any.

**The band is three changes, and only one of them is in `grammar/`.**

**A bullet is a continuation, so the split belongs to normalization.** Oracle lays one modal ability
out over several printed rows, and the ability split pass was reading each row as an ability — which
is how "• Destroy target artifact." came to be 2,015 declines under one dead token and hundreds of
tail rows, the case the ranking section names as the reason `TOKEN` exists at all. A lone bullet
denotes nothing; the thing it is a mode *of* is on the row above. So [`Normalizer`](src/main/kotlin/com/wingedsheep/assay/normalize/Normalizer.kt)
joins a bullet onto the line above it, and this is the one join whose inverse is **free**: the joined
line carries its own newlines and `restore` already joins lines with `\n`, so nothing is recorded and
nothing is replayed. Every other spelling — a spacer, a sentinel — would have needed an inverse to
get wrong.

**A bullet is also a sentence start, which is the third one.** `SentenceCase` already knew about the
line start, the ability cost's colon and the full stop; it now knows about `\n• `. That is what lets
the modal rules slot the existing effect vocabulary mid-sentence instead of needing a capitalized
copy of every verb — the same argument the full stop carried, and the file's own KDoc predicted this
shape ("if you find yourself wanting a capital inside a template, the answer is almost certainly
another sentence start"). The corpus states the rule too: of 2,121 bullet rows, every one opens on an
uppercase letter or a symbol and none on a lowercase letter.

**And a modal block is a *clause position*, not a line.** That is where the leverage is.
[`Modal`](src/main/kotlin/com/wingedsheep/assay/grammar/Modal.kt) is offered at `Steps.step`, beside
the sentence and the self-terminating clauses, so every context that already slots a step got modal
abilities without being told: **446** cards print one of the four headers as a whole line and
**204** print it after a trigger's comma ("When this creature enters, choose one —") or an activated
ability's colon ("Sacrifice this artifact: Choose one —"), and the second group cost nothing. A *mode* is one whole sentence from the
enclosing cascade, so every verb the grammar can read is a mode and a mode's targets come with it —
which is the shape `Mode` exists for, per-mode requirements being the SDK's own worked example
(Cryptic Command).

Because the family is a function of the cascade's sentence rule, it is instantiated once per anaphor
position, exactly as `SelfSteps.retargetable` is. And the bullets slot `sentence` rather than `step`,
so a mode is never itself modal — not a safety rail but the thing that makes the rule constructible,
since a family reaching the rule it belongs to is left recursion.

**Four headers, and two of them are disjoint by mode count.** `ModalEffect` says "how many" with two
numbers and English says it with four phrases: "Choose one" `(1, 1)`, "Choose two" `(2, 2)`, "Choose
one or both" `(2, 1)`, "Choose one or more" `(n, 1)`. The last two collide at two modes, so rather
than ordering an alternation they are made disjoint by what they can spell — "both" is a word about
exactly two things, and the corpus agrees without exception: all 56 cards printing "one or both" have
two modes and all 21 printing "one or more" have three or more. A three-mode `(2, 1)` is a model no
header can print and it declines.

**A mode's description is a fold, and it is a fold by construction rather than by accident.**
`Mode.description` is "Human-readable description of the mode", defaulting to `effect.description` —
presentation, never executed. Hand-written cards spell the printed row out with the card's own name
in it ("Boros Charm deals 4 damage to target player or planeswalker"), and the text reaching the
grammar has had that name abstracted to `~` before any rule sees it, so reproducing the row is
unavailable *by construction* and would put a tilde in a string shown to a player. The rule therefore
leaves the field at its default and never invents prose, and `Folds.dropModeDescriptions` drops it
from both sides — scoped to a `ModalEffect`'s modes rather than added to the presentation *key* list,
because `description` is not a rare name and `AlternativeCostEffect` carries one that is part of what
it does. Everything that decides what a mode *does* is still compared, and so are the count fields
above it, which is where two of the findings below came from.

**What it found: eight divergences, every one a card bug, and all eight are fixed here.** The band
brought thirty-seven more cards into the compared population and eight of them were wrong the first
time the grammar looked. Each fix is a card change, with a scenario test where the behaviour moved:

- **Winterflame** and **Scour for Scrap** fake "one or both" as *three* modes with `chooseCount = 1`
  — tap, damage, and a third mode that does both. `ModalEffect` has `minChooseCount` for exactly this
  (CR 700.2), and the hand-written spelling is a different card: it offers a mode the card does not
  print, and it reports one chosen mode where `SpellCastEvent.chosenModesCount` should say two. Both
  are now `chooseCount = 2, minChooseCount = 1` over the two printed modes, with
  `WinterflameScenarioTest` and `ScourForScrapScenarioTest` covering one mode, both modes, and the
  mode count itself.
- **Split Up** destroyed each half of the board with a `ForEach` over the group where every other
  sweep in the corpus gathers first and destroys the collection. That is not a spelling: gathering is
  what makes the creatures leave together, and one at a time changes what a dies-trigger sees. It is
  `Effects.DestroyAll` now, with `SplitUpScenarioTest` asserting both halves and a two-trigger sweep.
- **Bejeweled Warg** carried `countsAsModalSpell = false` on a printed "Choose one —" trigger. The
  field's own KDoc says `true` is for exactly that wording and `false` is for the non-modal mechanics
  that reuse the type (Gift); CR 700.2 makes a *spell or ability* modal on that wording, so the flag
  was saying something untrue about text that plainly is modal. It was also inert, since the only
  reader is the spell-cast path a triggered ability never reaches — which is why it survived review.
  Removed; the card's existing scenario test still passes unchanged.
- **Four cards are the bare-tribal-noun family again** — Bejeweled Warg's "target Wolf you control",
  Black Panther's "another nontoken Hero you control", Misery Charm's "target Cleric" and Vitality
  Charm's "target Beast", all `IsCreature` where the printed noun names only a subtype. The same
  class the 103-card migration fixed everywhere the grammar could already see; these four sat inside
  a modal block, which nothing read until now. All four now name `Permanent`, which is a filter edit
  and a re-bless — the treatment that migration established.
- **Misery Charm and Decoy Ploy** put no `IsPermanent` on "target Cleric card from your graveyard"
  where `TargetFilter.PermanentInYourGraveyard` — a facade that migration created, and whose KDoc
  says a bare tribal noun in front of "card" names any permanent card — says they should. Two cards
  on one side of a decided question and two (Angel of Flight Alabaster, Lord of the Undead) on the
  other. **The grammar was flipped to match the minority and the flip was reverted**: the SDK facade
  documents the reading and the migration created it, so reversing a decided question inside a
  band's PR would be the gate lying about which side is wrong. Both cards now go through the facade.
  Decoy Ploy's was the wider miss — `GameObjectFilter.Any` would let a Villain *instant* be chosen.

**One print mismatch, and it was not in this family.** A two-colour token line became reachable for
the first time and `Tokens` printed "white and green" where Exhibition Magician prints "green and
white". WUBRG is a *cycle*, and a printed pair starts at whichever colour leaves the other within two
steps forward — the adjacency Magic names its allied and enemy pairs by. A plain ordinal sort spells
five of the ten pairs backwards; the corpus writes all ten, 369 times between them, and agrees
without exception. Its one counterexample is prose rather than a token — Frenemy of the Guildpact's
reminder text naming "blue and green" as an example of an enemy pair — and reminder text is
stripped before any rule sees it.
Three or more colours is deliberately left alone, because eleven phrases is not enough to settle it
and two of them name the same three colours in different orders.

**Where the ranking points next, in this family.** The header is no longer what blocks a modal card —
the top rows keyed on a modal tail are now the modes' own *effect* vocabulary ("• Create a token
that's a copy of…", 103 cards; the damage-prevention modes, 57). What is left of the header itself is
the variants that reach a *different* `ModalEffect` field rather than a different count: "choose up to
one —" (27 cards), "Choose one. If [condition], choose both instead." (30), "choose one that hasn't
been chosen" and its this-turn sibling (20), and "choose one at random" (5), which has no SDK field at
all and is a finding rather than a gap in a rule.

## The counting band

*How many* — one vocabulary, and the three places a card puts it. Whole-corpus coverage
7,714 → **7,823 cards** (+109); the baked verdict ledger 7,513 → **7,618 whole**, with 105 cards
gained and **none lost**. No new SDK type, and the largest thing it changed is not a rule at all but
where a value is allowed to land.

**The band is the SDK's own factoring, read back.** `DynamicAmount` is the one language for "a
number the game works out", exactly as `CostAtom` is the one language for "a thing you pay" — and
the grammar had it the way the cost band found `Costs`: [`Amounts`](src/main/kotlin/com/wingedsheep/assay/grammar/Amounts.kt)
held a three-row `count` and **seventeen bespoke clauses**, each restating one verb over one
count. That is the mtgish curve in miniature. The fix is the cost band's: make the count a real
layered vocabulary and make each sentence a *lift* of it.

The vocabulary now layers the way [`Filters`](src/main/kotlin/com/wingedsheep/assay/grammar/Filters.kt)
does — one layer owning one field, never a combinator that can also print the others:

| Layer | Reads | Model |
|---|---|---|
| battlefield tally | "the number of Swamps you control" | `AggregateBattlefield(player, filter)` |
| zone tally | "the number of creature cards in your graveyard" | `AggregateZone(player, zone, filter)` |
| unfiltered zone tally | "the number of cards in your hand" | `AggregateZone(player, zone)` |
| aggregation | "the greatest mana value among artifacts you control" | the same aggregate, `aggregation` + `property` |
| counters on the source | "the number of +1/+1 counters on ~" | `EntityProperty(Source, CounterCount)` |
| player value | "your life total" | `LifeTotal(Player.You)` |
| multiplier | "twice …" | `Multiply(inner, 2)` |

### A `*` is half in the box and half in the text

The band's centre of gravity is the **characteristic-defining ability** (CR 604.3), and it is the
first line whose meaning does not land in `CardScript` at all. `Nightmare's power and toughness are
each equal to the number of Swamps you control.` is not an ability the engine executes — the SDK
puts it in `CardDefinition.creatureStats`, as `CharacteristicValue.Dynamic(…)`, which is what the
printed `*` means. So [`CardFragment`](src/main/kotlin/com/wingedsheep/assay/grammar/CardFragment.kt)
grew a fifth slot, one field per characteristic, and the compiler is where the two halves of a `*`
finally meet — the header knows there is a star and only the line knows what defines it.

Two fields rather than one `CreatureStats` because Yavimaya Kavu prints the halves on **separate
lines**, defining its power from red creatures and its toughness from green ones. A `CreatureStats`
needs both at once and neither line has both, so the fold is per characteristic.

The pairing in [`CardCompiler`](src/main/kotlin/com/wingedsheep/assay/compile/CardCompiler.kt) is
fail-closed in both directions, which is what makes it safe to have opened at all: a star with no
defining line still declines (as it always did), a defining line over a printed *number* declines
too, and the star's arithmetic is **checked rather than trusted** — Oracle prints Lhurgoyf's
toughness as `1+*` where the model spells it `*+1`, so the offset is compared as a number and
"…toughness is equal to that number plus 1" cannot compile onto a creature whose box says plain `*`.

The differential now compares the stat box as well, and that is where the band paid.

### Where the clause goes is decided by the model, not by rule order

A damage sentence puts its "equal to …" clause in two places and **both are real Oracle**: 195
printed lines trail it ("deals damage to target creature equal to the number of Mountains you
control") and 152 lead with it ("deals damage equal to its power to target creature"). Neither is a
minority spelling to decline — but two rules that can each print one model is printing decided by
alternation order, which this module treats as a latent bug rather than a preference.

The split the corpus actually draws is on the **shape of the amount**: a property read off an object
is a light noun phrase and leads; a tally is a heavy one and trails. That is a fact about the model,
so the two orders take disjoint halves of `DynamicAmount` and each refuses the other's — and the
*minority* order for each half is registered as an `alternate`, parsed and never printed, so a card
printing it comes back as a variant instead of declining. English is following the heavy-NP rule
here; `EntityProperty` is where the light ones live.

**Life is deliberately not in the band, and the reason is the same rule pointing the other way.**
"You gain 1 life for each creature you control" and "You gain life equal to the number of creatures
you control" are one model, and Oracle prints the first 131 times against the second's 23 — so the
"for each" family is already canonical there and adding the clause would be a second rule that can
print the same value. Making it an `alternate` does not work either: the "for each" rules only spell
*battlefield* aggregates, so a life gain counting a graveyard would parse with nothing able to print
it. The next step is to give "for each" the same vocabulary treatment this band gave "equal to", and
that is a band of its own rather than a row.

### Six card bugs, one of them a card doing something else entirely

The differential reported six divergences the day the grammar could read these lines, all six fixed
in the same change:

- **Revenant** counted creatures on the *battlefield* where its text says creature cards in your
  *graveyard* — a generated draft that nobody had reviewed, and a different card. It gets the
  band's one new scenario test, pinning the zone, the filter and whose graveyard is counted.
- **Heedless One, Nameless One, Reckless One** read "the number of Elves on the battlefield" as
  creatures. A bare tribal noun names every *permanent* with the subtype — the reading
  `TargetFilter.PermanentInYourGraveyard`'s KDoc settled and the 103-card migration established, and
  Zombie Master is the card that proves it deliberate. Filter edits plus a re-bless, no new tests.
- **Regal Bunnicorn** spelled its battlefield tally `Count(You, BATTLEFIELD, …)` where 603 goldens
  write `AggregateBattlefield` and 49 write the other. Same value, same evaluation, one printed form
  per model — so the grammar emits the majority spelling and this card moved to it.
- **Torrent of Fire** left the noun out of its aggregate, passing the default `Any` filter where the
  line prints "permanents". A no-op on the battlefield and still not what the card says.

The SDK now gives each tally one representation. `DynamicAmounts.count` and the query builders
both produce `AggregateBattlefield` for permanents and `AggregateZone` elsewhere. Assay reads and
prints those same trees.

### What is left in the family

The counts themselves. The top remaining tail row is `damage equal to …` at 116 cards, and its
examples are now all **entity properties** — "equal to its power", "equal to that creature's
toughness", "equal to the sacrificed creature's power" — which is 72% of every "deals damage equal
to" line in the corpus and 41% of the life ones. That is not another vocabulary row: "its" means the
source in one clause and the target in another, so it is a fourth **anaphor position**, and the
module's rule is to instantiate the vocabulary per position rather than to add an `oneOf` branch.
Sized by the probe at **47 whole cards**, and it is the natural next band.

## The top-of-library band

The top of the library — how many cards you see, what you keep, and where the rest go. Whole-corpus
coverage 7,823 → **7,910 cards** (+87); the baked verdict ledger 7,618 → **7,701 whole**, with 83
cards gained and **none lost**. No new SDK type, and the grammar shrank: four whole-sentence rules
became one three-layer vocabulary in a file of its own,
[`TopOfLibrary`](src/main/kotlin/com/wingedsheep/assay/grammar/TopOfLibrary.kt).

**It was picked by measuring, and the three families it covers are disjoint.** The tail ranking put
`cards of your …` (165 cards), `card of your …` (98) and `exile the top …` (90) at three separate
places in the list; the probe sized them at 64, 27 and 40 whole cards, and their blocked-card sets
turned out to share **zero** members — so 131 predicted against `enters tapped unless`'s 74, the next
best. Five other candidates were probed and dropped, and two of them are worth recording because the
tail rank ranked them *above* this one: the aura payoffs (`enchanted creature deals …` and its four
siblings, 404 cards between them) probe at **7–10 whole cards each**, because the missing piece is
never the attached-permanent subject — it is the payload behind it.

**The band is the SDK's own factoring, read back — the third time.** `Patterns.Library` publishes
these sentences as recipes whose *parameters are exactly the words that vary*: `keepDestination`,
`restDestination`, `restOrder`, `count`, `filter`. The grammar was calling them with every parameter
frozen, so `lookAtTopAndKeep` could spell hand-and-graveyard and nothing else — and "…and the rest on
the bottom of your library in any order", which the corpus prints far more often, was a rule nobody
had written rather than a *word* nobody had slotted. The fix is the cost band's and the counting
band's: three layers, every sentence a lift.

| Layer | Reads | Model |
|---|---|---|
| how many | "the top card", "the top four cards", "the top X cards" | `TopOfLibrary(count)` |
| where a pile goes | "into your hand", "onto the battlefield", "on the bottom of your library" | `CardDestination` |
| …and in what order | "…in a random order", "…in any order", and the empty suffix | `CardOrder` |

The count layer carries its own noun, which is what makes the grammatical number free: "the top
card" and "the top four cards" are one slot, and no sentence above it can get the agreement wrong.
The order layer is [`Filters`](src/main/kotlin/com/wingedsheep/assay/grammar/Filters.kt)' rule over a
different value — one printed suffix per `CardOrder`, the empty one included, so exactly one row can
express any given value and the printer never chooses.

### Three splits the model decides, not the alternation

- **"the rest" against "the other."** English writes "the other" when the remainder is exactly one
  card, and the corpus does it **16 times to 0**. So the two rules take disjoint halves of one value
  space on `count - keep == 1`; without that guard both could print Tower Geist and the alternation's
  *order* would pick, which this module treats as a bug that has not surfaced yet.
- **The impulse anaphor agrees with the count.** "That card" against "those cards" is decided by the
  number already in the sentence, so the rule *checks* the agreement rather than spelling it in two
  rows per duration — a second place that decides the number is a second place to get it wrong.
- **Which word order is canonical flips with the duration.** Every impulse duration is printed both
  ways, so neither is a minority to decline, but the majority changes: "this turn" **trails** 115
  lines to 40, while `UntilEndOfNextTurn` **fronts** 59 to 16 and `UntilNextEndStep` fronts 8 to 5.
  A template with the duration as a slot would print the minority spelling for two of the three.
  This is the counting band's damage-clause lesson arriving again, with a different field deciding.

### Eleven cards it found, and a fold

The band put `SelectFromCollectionEffect` under the differential for the first time, and every card
it newly compared that disagreed was wrong:

- **Prophetic Bolt** kept **all four** cards it looked at (`keepCount = 4` under a text that says
  "put one of those cards into your hand") and buried the rest in the graveyard rather than on the
  bottom of the library. Generated by `:mtgish-tooling` and never reviewed — precisely the failure
  mode [`../mtgish-tooling/README.md`](../mtgish-tooling/README.md) warns about, caught by running.
- **Stock Up** sent the remainder to the graveyard instead of the bottom of the library.
- **Impulse**, **Dig Through Time**, **Stock Up**, **Prophetic Bolt** and **Adventurous Impulse** all
  dropped `restOrder`, so "in any order" resolved as "in the order they were on top" — the controller
  never got the choice the card grants. Adventurous Impulse also dropped the reveal on the kept card.
- **Ashe, Princess of Dalmasca** and **Boughside Wanderers** dropped `showAllCards`, so a player told
  to "look at the top five cards" was shown only the ones they could take.
- **Alania's Pathmaker**, **Kulrath Zealot**, **Sizzling Changeling** and **Gundabad Opportunist**
  each restated `Patterns.Exile.impulse`'s pipeline by hand under a different collection key. Not a
  behaviour bug, but exactly what `mtg-sdk/AGENTS.md`'s "use the facades, not raw constructors" is
  for, and all four now call it.

All eleven are fixed in this change, and the differential is back to its 13 standing divergences with
**32 more cards compared** (2,854 → 2,886).

The one **fold** added is `selectedLabel`/`remainderLabel`, `prompt`'s two siblings on the same
object and documented by the SDK in the same words ("Shown in the UI"). It loses nothing: the labels
are *derived* from the two destinations by `defaultDestinationLabel`, and the destinations are still
compared, so a label that disagreed because the destination did is still caught — by the destination.
`showAllCards` is the nearest miss and stays compared, because it decides which cards the player is
shown rather than what they are told about them.

### What is left in the family, and the probe's fifth data point

+87 against a predicted 131 — the probe over-stated by 1.5×, which is the same direction and roughly
the same size as every band before it. The gap is legible rather than mysterious, and it is one thing:
`SelectionMode` has four cases and this band reads two of them. `ChooseExactly` and `ChooseUpTo(1)`
are in; "Put **up to two** of them into your hand" (`ChooseUpTo(n)`, 56 cards / 35 sole-blocked) and
"You may put **any number of** them into your hand" (`ChooseAnyNumber`) are not, and both rose in the
ranking *because* of this band — the lines now get further before dying.

Both are blocked on the same **SDK finding**, which is reported here rather than routed around:

- `Patterns.Library.lookAtTopAndKeep` hardcodes `SelectionMode.ChooseExactly` and takes no `filter`.
- `Patterns.Library.lookAtTopRevealMatchingToHand` hardcodes the hand as the kept card's destination,
  so "You may put a land card from among them **onto the battlefield** tapped" (~20 lines) has no
  recipe to call.

Both are one parameter each, and both are a *capability* change to `mtg-sdk` — `add-feature` work
with the SDK's own bar, not something this module may do on its own. Hand-building the pipelines here
instead would restate recipes the SDK already owns, which is the exact curve this file exists to stay
off. The other residue is genuinely different constructs: the whose-library slot ("of target
player's library", 21 cards), the single-card conditional ("Look at the top card. If it's a land
card, you may put it onto the battlefield tapped.", 88 cards / 68 sole), and the dynamic count
("Look at the top X cards of your library, **where X is** …", 38 cards).

## The conditional-tapped-entry band

The lands that enter tapped *unless* something is true — the check lands, the fast lands, the slow
lands, the Duskmourn cycle, and every one-off beside them. Whole-corpus coverage 7,910 → **7,967
cards** (+57); the baked verdict ledger 7,701 → **7,758 whole**, with 57 cards gained and **none
lost**. No new SDK type; one grammar template, four new rows in the condition vocabulary, and
two facade entries in `mtg-sdk` that name a composition the cards were already spelling by hand.

**It was picked by measuring, and it was the top of the list on both numbers.** The tail ranking put
`enters tapped unless …` at 107 cards blocked and **75 sole-blocked**, and the probe — substituting
"~ enters tapped." for the whole clause — also said **75 whole cards**, because all 107 of the
family's lines parse once the clause does. Every other family in the top twenty was probed in the
same run; the next best were `unless its controller pays …` (58), `Spend this mana only …` (57) and
`Prevent all damage …` (55), and the two families the tail rank put *above* this one both measured
near zero — fronted `Until end of turn, …` (188 sole-blocked) at **0**, and `As ~ enters, …` (54
sole-blocked) at 4, because every payload behind them is missing too.

**75 predicted, 57 delivered, and the gap is a list rather than a mystery.** The probe replaces the
family's whole clause with a known-good one, so its number is what the band is worth *if every
condition in it can be spelled*. Seventy-five of the 107 lines now read; the other 32 are the four
residue classes at the end of this section, and two of them are deliberate refusals rather than
unwritten work. That is the honest reading of this probe shape: it sizes the sentence, not the
vocabulary the sentence slots.

**The band is a frozen field, which is the top-of-library band's lesson on a different type.**
`EntersTapped(unlessCondition, payLifeCost)` has three printed shapes and
[`Replacements`](src/main/kotlin/com/wingedsheep/assay/grammar/Replacements.kt) was reading two of
them. The third was written off in that file's own KDoc — "an `unlessCondition` is an arbitrary
`Condition`, and the grammar has no condition vocabulary yet" — and by the time the spell-cost band
had built [`Conditions`](src/main/kotlin/com/wingedsheep/assay/grammar/Conditions.kt), that sentence
had stopped being true without anyone noticing. So the whole band is one template with
`Conditions.condition` in it, and the 107 lines spell 36 distinct clauses of which 35 belong to the
vocabulary, where every other position that takes a condition gets them for free.

### Two articles, and where the "or" lives

"You control a **Mount or Vehicle**" is one noun phrase and one filter with a subtype `Or` in it.
"You control a **Plains** or an **Island**" is two noun phrases with the verb elided, and it is a
disjunction of *conditions*. The hand-written cards drew the line in exactly that place before the
grammar did — Country Roads holds one `Exists` over a `Mount|Vehicle` filter, Sulfur Falls holds
`Any(Exists(land Island), Exists(land Mountain))` — so the second article is what keeps the two
rules disjoint, and it is a fact about the text rather than a convention this module invented. That
is what lets the rule be canonical in both directions instead of an `alternate`.

### "Other" is a field on the amount, and twenty cards were doing arithmetic instead

The fast lands say "unless you control two or fewer **other** lands" and the slow lands "two or more
other lands". Twenty goldens wrote that as *total lands ≤ 3* / *≥ 3* — the printed number plus one,
over a tally that excludes nothing. That is equal to the sentence only while the source is itself a
land already on the battlefield when the condition is checked, which is true of every card printing
the line today and of nothing the shape guarantees.

`DynamicAmount.AggregateBattlefield` has had `excludeSelf` all along, so the literal reading was
always available; `GameObjectFilter` has no self-exclusion, which is why the word belongs to the
*count* and the two rules are further corners of the existing `countAtLeast` shape rather than a new
one. The differential named all twenty the day the rows landed, and all twenty moved in the same
change through two new facade entries — `Conditions.YouControlOtherAtLeast` / `…AtMost`, naming an
existing composition rather than adding a capability, so the cards and the grammar rule are one
definition and neither can drift. `BloomingMarshScenarioTest` is the behaviour proof for the
`AtMost` half (the `AtLeast` half already had the five slow-land tests).

### What the gate found: 21 new divergences, and 21 fixed here

The band brought **199 more cards** into the compared population (2,886 → 3,085) and every card that
disagreed was one of two things. Twenty were the arithmetic above. The twenty-first was Cori Mountain
Monastery, which became comparable only because its tapped-entry line now reads — and it turned out
to hand-restate `Patterns.Exile.impulse` out of raw constructors under a different collection name,
the fifth instance of the class the top-of-library band found four of. Both are fixed here, and the
differential is back to its 13 standing divergences at **99.6% agreement**.

### What is left in the family, and the next band it named

Thirty-two of the 107 lines still decline, and the residue splits cleanly:

- **Two SDK gaps, reported rather than routed around.** "You have two or more opponents" (10 cards)
  and "your opponents control eight or more lands" (5) have no condition the SDK names, and a
  `Compare` assembled here would be a second spelling of something `Conditions` should own.
- **One refusal the module's own invariant demands.** "~ enters tapped unless **it's your turn**"
  (Horned Loch-Whale) declines even though the SDK names `IsYourTurn`, because
  `SpellCosts.leadingGate` already prints that value as the fronted "During your turn, …" clause and
  a second row would be a second printed form for one model. The row was written, and the
  `every spell-cost rule prints what it parses` meta-test rejected it within the same run — which is
  what that meta-test is for, and worth recording as the first time it caught a *cross-family*
  collision rather than a dead `match`.
- **One `Filters` layer, and it is the next band.** "You control a **legendary** creature" (6 cards
  here) declines because the grammar has no legendary layer — and **416 declined lines corpus-wide
  mention "legendary"**, which is a band of its own rather than a row to bolt onto this one. It is
  the documented shape: one layer that owns one field.
- **The rest are genuinely separate constructs** — the bare non-creature subtype ("an Equipment",
  which the `bareSubtype` gate declines on purpose), the colour disjunction over a permanent noun,
  and the two "you revealed a Dragon card this way **or** you control a Dragon" compounds.

## What Phase 1 already found

The report is two documents at once, and the second one is about `mtg-sdk`:

- **Two keyword abilities of identical shape are modelled two different ways.** `Enchant creature`
  (1,289 cards) is an aura's attachment restriction and `Equip {2}` (621 cards) is a
  `CardDefinition.equipCost` field — neither is a `KeywordAbility`, so neither had anything to
  parse *into*. They were the two largest keyword-only decline families in the corpus.
  **Only one of them turned out to be a sentence.** Enchant is a plain `TargetRequirement` in a
  plain `CardScript` slot, so the aura band reads it as an ordinary filtered target and the whole of
  `Filters` arrives with it — "Enchant land" and "Enchant creature you control" are rows in a list,
  not rules. Equip is not the same shape at all: it lowers at authoring time into `equipCost` *and*
  a synthesized activated ability with its own timing, effect and target requirement, so reading it
  means reproducing a lowering rather than a sentence, and it reaches past `CardScript` into a slot
  `CardFragment` did not model. That is why the pair stopped being one finding — and the equipment
  band below is what closing the second half cost: a new `CardFragment` field, a shared factory in
  the SDK, and a normalization pass, against the aura band's one rule.
- **`PROTECTION_FROM_EACH_OPPONENT` and `ProtectionScope.EachOpponent` are two spellings of one
  thing.** Registering both would be genuine ambiguity, so the grammar deliberately spells it only
  one way (see `Primitives.protectionScope`).
- **The printed separator is not recoverable from the model.** ~31 older cards print
  "Flying; banding"; a flat `List<KeywordAbility>` has no room for the separator, so they come back
  as `VARIANT`. Same class as line grouping, which normalization owns instead.
- **Reminder text is a function of the ability *and* the card's types.** Printed glosses say "this
  creature" / "this artifact" / "this land", which a `KeywordAbility` alone cannot produce —
  `Reminders.gloss` takes the noun as a parameter for exactly that reason.
- **~40 keyword abilities have no `Keyword` enum constant at all** — Exalted, Infect, Echo,
  Soulshift, Bloodthirst, Scavenge, Backup, Megamorph, Unleash, Extort, Evolve, Myriad, Unearth,
  Mentor, Afterlife, Enlist, Champion, Eternalize, Skulk, Melee, Battle cry, Reinforce,
  Dethrone, Phasing, Cumulative upkeep, … — ranked by cards blocked in the report's bottom table.
  Devoid was one of them until `Keyword.DEVOID` landed; it is now a plain `simple(…)` row in
  `Keywords.SIMPLE_KEYWORDS`, which is what closing any of these costs.

## The prevention band

Damage prevention, as one SDK type and the product of its fields. Whole-corpus coverage 7,967 →
**8,042 cards** (+75); the baked verdict ledger 7,758 → **7,829 whole**, with 71 cards gained and
**none lost**. No new SDK type and no new SDK field; one new grammar file, and two whole-sentence
rules deleted from the files they had accreted in.

**It was the second-best family on the probe and the best one available.** The tail ranking's top
rows were probed in one run: `Prevent all damage …` measured **55** whole cards and
`Prevent all combat …` **46**, against `Spend this mana only …` at 56, `life equal to …` at 52 and
`unless its controller pays …` at 40. The two prevention rows are one construct and disjoint
families, so the band was worth what they add up to and nothing else in the top forty came close.

**101 predicted, 75 delivered — and the reason is a new one.** The rule of thumb from the spell-cost
band was that the probe is exact when the family *owns the line*, and this family does: the
substitution replaced whole prevention sentences and every other line on those cards had to parse
too. It still overstated by a quarter, because a family that is one SDK type's **product** has
members the type cannot reach. Roughly forty of the corpus's prevention lines carry no duration at
all ("Prevent all damage that would be dealt to ~.") and are not this type — a permanent's standing
prevention is `ReplacementEffect.PreventDamage` over an `EventPattern`, a vocabulary the grammar
does not have yet — and the rest name things the fields cannot hold: noncombat damage, players as a
recipient group, damage divided among any number of targets. **Read a whole-line probe as exact only
when the construct behind the line is uniform.**

### The shape: four axes, and where each one lives

`PreventDamageEffect(target, recipientGroup, amount, scope, direction, sourceFilter, …)`. The printed
sentence has a variable part for each, and
[`Prevention`](src/main/kotlin/com/wingedsheep/assay/grammar/Prevention.kt) is their product rather
than a rule per combination:

- **`scope`** is one word, so it is a slot — "damage" or "combat damage" — in every sentence.
- **`amount`** changes the quantifier ("all" versus "the next 2" versus "the next X") and `null` is
  one of its values, which a slot cannot carry: a `build` returning null means the surface denotes
  nothing, so `Phrase<DynamicAmount?>` would make "all" unparseable. Three instantiations of the
  shape instead, over disjoint halves of `DynamicAmount` so printing stays determined by the model.
- **`direction`** changes the clause frame, so it is three frames rather than a word.
- **`target`** is a recipient vocabulary — the noun phrase, the `EffectTarget` behind it, and the
  requirement the script declares for it, moving together. Written once and instantiated per anaphor
  position, exactly as `SelfSteps.retargetable` is: `Continuations` takes the "that creature" member
  and nothing else, which is what stops a line whose whole content is a dangling reference.
- **`sourceFilter`** is a **layer**, never a member of a frame. One optional suffix ("… by attacking
  creatures", "… by a source of your choice", "… by creatures") owns that field and strips precisely
  it before delegating, and it refuses any inner clause that is not `ToTarget` — otherwise a
  group-sourced shield would have two printed forms, one from the layer and one from the silencing
  frame.

The fourteen prevention facades in `Effects` are the finding, not the build path. Each freezes a
different subset of the same six fields — `PreventAllCombatDamage()`, `PreventCombatDamageToAndBy`,
`PreventAllDamageDealtBy`, `PreventNextDamage` — so they are points on the product this file spans,
and picking one per combination would be a `when` over the model reproducing a mapping nobody wrote
down. The type is the curated surface here, exactly as `Replacements` argues for the
replacement-effect constructors.

### The redundancy report found the rule this band generalized

`Combat` carried `"prevent all damage that would be dealt to you this turn by attacking creatures"`
as a whole sentence. The new layer reads the same text into the same model, and two rules producing
one model for one text is grammar **redundancy** — reported, not gated, and the leading indicator of
a hard ambiguity. It went from 0 to 2 in the same run that added +75 cards, which is what surfaced
it; deleting the old rule put it back to 0. **After generalizing a family, read the redundancy
number, not just the coverage number** — it is the only signal that says the sentence you just made
composable was already spelled somewhere else.

### Two collisions the SDK cannot see, and one it can

- **The Fog has two English sentences and one model.** `PreventDamageEffect(scope = CombatOnly)`
  leaves `target` at its `EffectTarget.Controller` default, and `PreventDamageExecutor` reads exactly
  that configuration as *global* prevention rather than as a shield over the controller. So "prevent
  all combat damage that would be dealt to you this turn" (Inkshield, Take the Bait) denotes the same
  value as "prevent all combat damage that would be dealt this turn" and cannot be told apart from
  it. The Fog rule owns the value, every recipient frame refuses it, and the two cards that mean the
  narrower thing decline and are counted.
- **"By attacking creatures" is spellable twice** — as `PreventionSourceFilter.AttackingCreatures`
  and as a `FromGroup` over the same three words. The dedicated case is what the hand-written cards
  carry (Deep Wood), so the group layer refuses that filter outright and the `FromGroup` spelling of
  it has no printed form. Same class as `PROTECTION_FROM_EACH_OPPONENT`: two SDK spellings of one
  thing get one rule and a note.
- **The silencing frame's canonical word order flips with the scope.** Oracle writes `FromTarget`
  as "prevent all combat damage that would be dealt **by** target attacking creature this turn" and
  as "prevent all damage target creature **would deal** this turn", and the majority flips with the
  kind of damage — the passive leads 11 lines to 3 for combat damage, and the active is the only
  spelling the corpus uses for damage in general. Each rule takes the half it wins and refuses the
  other, and the minority spelling for each half is an `alternate`. That is the top-of-library band's
  duration finding one field over: the canonical order *is* decided by the model, just not by the
  field you would guess.

### What the gate found, and what the residue is

The band brought **60 more cards** into the compared population (3,085 → 3,145) and every one of them
agreed — the differential stayed at its 13 standing divergences and 99.6%. That is the less common
outcome and it is worth stating plainly: `PreventDamageEffect` was already under comparison through
the two rules this band replaced, so the fields were being checked before the sentences generalized.

Three cards moved from `LINE_DECLINED` to `LINES_DO_NOT_FOLD` — Restrain, Azorius Ploy, Festival of
the Guildpact. That is not a regression but a **second** gap surfacing behind the first: each prints
two effect paragraphs on two lines ("Prevent all combat damage … this turn." / "Draw a card."), and
`CardFragment.merge` refuses two lines that both claim to be *the* spell effect, because a
`CardScript` has one `spellEffect` and concatenating them would invent an order nothing checked. The
57 cards in the differential's `lines do not fold into one card` bucket are that same shape, and it
is a band of its own.

The rest of the residue is named above: the duration-less statics waiting on an `EventPattern`
vocabulary, `PreventionScope`'s missing noncombat case, a recipient set of *players* that a
`GroupFilter` cannot hold, and the divided-damage sentence. One more is a `Filters` gap rather than a
prevention one — "creatures your opponents control" (Thwart the Enemy, and 86 cards corpus-wide) has
no controller layer yet, which is the same shape as the `legendary` layer the tapped-entry band
measured at 416 lines.

## The batch-trigger band

CR 603.2c's "one or more". Whole-corpus coverage 8,046 → **8,076 cards** (+30, over the fronted
duration band it merged with); the baked ledger 7,833 → **7,863 whole**, 30 in and **none out**; the
differential's divergence count 13 → **14**, the four new ones being card bugs fixed in the same
change. No new SDK type and no new SDK field; rows in
[`Triggers`](src/main/kotlin/com/wingedsheep/assay/grammar/Triggers.kt) over one generalized shape,
two noun phrases in [`Filters`](src/main/kotlin/com/wingedsheep/assay/grammar/Filters.kt).

**It was the tail ranking's number-one family and the probe cut it by an order of magnitude.**
`one or more …` blocked **355 cards**, was the sole blocker of **140**, and owned **359 declined
lines** — the largest family in the report by every column. The probe over its own span
(`^Whenever one or more [^,]*, ` → `When ~ enters, `) put the payoff at **89 lines and 35 whole
cards**. The gap is the family's payoffs, not its prefixes: sub-family by sub-family the probe read
26 of 68 combat-damage lines, 17 of 34 leave-your-graveyard, 14 of 34 counters-placed — and **6 of
48** attack lines and **2 of 24** enters lines, because what follows a batch trigger is
overwhelmingly "that many", "them" and "those creatures".

**That is the band's real finding, and it is about the collection.** A batch names a *set*: the
engine hands the resolving ability a captured collection, and Oracle's payoffs address it in the
plural. The grammar has no vocabulary for that, and the whole residue of this family sits behind it —
261 lines still open, led by 56 combat-damage payoffs. The batch **collection** is the next band, and
it is worth more than any of the trigger prefixes were.

### The controller clause belongs to the sentence, not to the noun

Every batched `EventPattern` in `mtg-sdk` folds an *absent* `controllerPredicate` to "you control" —
`PermanentsEnteredEvent` and `CreaturesYouControlDiedEvent` say so in their KDoc and their detectors
do it, and `OneOrMoreDealCombatDamageToPlayerEvent` is scoped to the observer before its filter is
consulted at all. So the bare plural noun does not mean here what it means on the battlefield, and
`Filters.plural` is the wrong slot: it would print "creatures you control" from `ControlledByYou`,
which is a second spelling of what the event already says. The answer is the spell-cost band's —
**a position can need its own instantiation of `Filters`** — so `Filters.pluralSubject` is a third
instance of the cascade that stops one layer below the controller clause, and each scope is a row:

| Printed | `controllerPredicate` | Facade |
|---|---|---|
| "one or more creatures **you control** die" | *absent* | `OneOrMoreCreaturesYouControlDie` |
| "one or more creatures die" | `ControlledByAny` | `OneOrMoreCreaturesDie` |
| "one or more creatures **your opponents control** die" | `ControlledByOpponent` | `OneOrMoreCreaturesAnOpponentControlsDie` |

Three printed forms, three SDK facades, one row each — and `ControlledByYou` has no printed form,
which is the `ManaColorSet.Specific` treatment and the same membership check: a card in the minority
whose line otherwise reads is a card to look at. Crossed with the family's "other"
(`excludeSource` / `excludeSelf`) that is one six-row product per family rather than six rules.

### The rider was worth more than any single family

"This ability triggers only once each turn." is `TriggeredAbility.oncePerTurn`, a rider on the
*ability* and part of no event — so **one rule reaches every trigger sentence the grammar can read**.
It had to be written here because the fail-closed reconstruction each trigger family performs
compares the whole model: until this rule existed a capped ability *refused to print*, so every card
carrying the rider declined no matter how ordinary its trigger was. 49 of this family's own lines
carry it, and so do a hundred-odd outside it.

Two things fell out of it immediately. The rider made four previously-unreadable lines readable, and
**all four were card bugs the differential then caught** — three of the bare-tribal-noun family
(Flying Octobot's "another Villain you control", Mary Jane Watson's "a Spider you control", Invasion
Tactics' "Allies you control", all reading `Creature` where a bare tribal noun names *permanents*)
and one real rules bug: Stocking the Pantry and Terrasymbiosis both print "Whenever **you** put one
or more +1/+1 counters…" and both used the shared `PlusOneCountersPlacedOnYourCreature` facade, which
leaves `placedBy` null — the passive wording, which fires on an opponent's placement too (CR 122.6).
All five fixed here.

And it moved the fail-closed meta-test's witness. `TriggersTest` asserted that an ability carrying
`oncePerTurn` refuses to print; that assertion is now false *because the rider is spelled*, so the
witness moved to `triggersOnce` ("This ability triggers only once."), which is still nobody's row.
**A fail-closed test names a field no rule spells, so it has to move every time a band spells one.**

### Two write-offs, and one finding left standing

**Attacks are out on purpose.** "Whenever one or more Merfolk you control attack" is `YouAttackEvent`
and looks like the family's second-biggest row, but eight of its printed lines say "attack **a
player**" — a narrowing (`AttackPredicate.DefenderIsPlayer`) that lives only on the per-creature
`AttackEvent`, so the two English sentences would collapse to one model and printing would be
underdetermined. The probe reads 6 of 48 lines behind it regardless. "During your turn" is the other:
it is `triggerRestriction = Conditions.IsYourTurn`, a clause nobody has written, at 7 lines.

**`OneOrMoreDealCombatDamageToPlayerEvent` is the one event in the family with no `dsl.Triggers`
facade.** The five hand-written cards using it write the raw `TriggerSpec` and so does the rule, which
keeps the grammar and the cards one definition — but naming it is the right change, and it is an
`mtg-sdk` one.

**Ghoulish Procession stays divergent, and it is an engine gap.** "Create a 2/2 black Zombie creature
token with decayed" is a keyword on the token per CR 702.147, so the grammar reads
`CreateTokenEffect.keywords` — but the engine realizes Decayed's "can't block" and its
attack-sacrifice trigger only off `CounterType.DECAYED`, so the keyword alone is inert and the card
writes `initialCounters = {decayed: 1}`. The card's spelling is the one that *works* and the
grammar's is the one the text states; neither is right to change on its own, so the gap is reported.
Same shape as the display-only keywords the report's bottom table already ranks. *(Closed since: the engine now
realizes Decayed off the projected keyword, and the card writes `keywords = [DECAYED]`.)*

## The fronted duration

"Until end of turn, target creature gets +3/+3." — the same sentence the grammar already read, with
its duration at the other end. Whole-corpus coverage 8,042 → **8,046 cards** (+4); the baked ledger
7,829 → **7,833 whole**, four cards gained and **none lost**. No new SDK type, no new grammar family
in the usual sense: one kernel capability, one derivation, and one line on each of thirteen rules.

**The number this band is worth is the one it measured, not the one it moved.** "Until end of …" is
the second row of the tail ranking — 265 cards blocked, 189 sole-blocked, 267 lines — and every
ranking the module has is over the text a line *dies on*, which here is its first clause. So the
probe was run the way [ranking a band](#ranking-what-to-write-next) prescribes, with one wrinkle:
the family's construct is not a prefix that can be substituted for, it is a *position*, so the
measurement moves the duration to the back of each declined line and re-parses. Five of 266 lines
come back readable. The other 261 decline again on what follows:

| what the payload says | lines |
|---|---|
| "becomes a 5/5 green Plant creature …" — animating a permanent | 54 |
| granting a quoted ability — `"When ~ dies, …"` | 42 |
| "has base power and toughness 4/4" | 32 |
| pumping by a count — "+1/+1 for each creature you control" | 14 |
| a colour, a type removal, a blocking restriction, a damage rider, … | 119 |

That is the band's actual product: **four named families, ranked, each of which lands in both word
orders the day it is written.** A family that is a clause position measures its payload rather than
itself, and the four cards this one finished are the ones whose payload was already in the grammar.

**The probe was exact for once, and the reason is worth keeping.** Every previous band overstated —
234 predicted against 183 delivered, 101 against 75 — and the modal band understated because its
payoff sat in lines that had never declined as a family. This one predicted 5 lines and 4 whole
cards and delivered 5 and 4, because the substitution is not an approximation of the construct here:
moving a word is exactly what the rule does. **A probe that performs the family's own transformation
rather than standing in for it has no gap to be wrong in.**

### The position, and why it is not thirteen more rules

Oracle prints this duration trailing 5,370 times on 4,862 cards and fronted 823 times on 810 — one
model, two spellings, and by the sixfold majority the trailing one is canonical. The fronted form
therefore has to *parse and never print*, which is what `alternate` has always been for. What it
could not be is thirteen sibling rules: the fronted spelling of "target creature gets +3/+3 until
end of turn" needs the identical `build` and `match`, and a second copy of a rule's two halves is the
drift the whole bidirectional discipline exists to prevent — they agree until someone edits one.

So the kernel grew the one generic thing it was missing: `PhraseBuilder.alsoSpelled(template, name)`
registers an additional surface template on the *same* rule, sharing its closures and alternate by
construction. It knows nothing about durations;
[`Durations`](src/main/kotlin/com/wingedsheep/assay/grammar/Durations.kt) owns the word and the
derivation, and each durational rule adds a single self-derived line:

```kotlin
phrase("target {filter} gets {mod} until end of turn", name = "pump target") {
    frontedDuration()   // ← derives "until end of turn, target {filter} gets {mod}" from the template above
    …
}
```

Two details in the derivation are load-bearing. It **requires** a trailing duration rather than
quietly doing nothing, so a rule that is not durational fails at construction — every rule is built
during object initialization, which makes that the first thing a test run reports. And it fronts
into the template's **last sentence**, not onto its front: "Choose a creature type. Each creature you
control becomes that type until end of turn." fronts as "Choose a creature type. Until end of turn,
each creature you control becomes that type.", which is what the duration scopes over and what
Oracle prints. Prefixing the whole template would have read a sentence no card prints.

**Two rules keep their fronted literal, and that is the corpus's decision rather than an
inconsistency.** `Combat`'s attack-and-block tax and `TopOfLibrary`'s two cross-turn impulse
durations print fronted on *every* card that has them, so there the fronted form is canonical and
belongs in the template. Which order is canonical is a fact about the duration — "this turn" trails
115:40 while `UntilEndOfNextTurn` fronts 59:16 — and this band changes nothing about that; it only
gives the one duration whose majority is trailing its minority spelling.

## The entry band

"When ~ enters …" and "As ~ enters, …" — the tail ranking's **first and second** families, 230 and
210 cards blocked, 131 and 54 of them solely. They are one band because they are one moment: CR
614.1c's "as" happens *during* the entry and CR 603.2's "when" happens after it, and the grammar had
a rule for the bare form of each and nothing for what the corpus actually prints around them.
Whole-corpus coverage 8,076 → **8,102 cards** (+26); the baked ledger 7,863 → **7,888 whole**,
25 cards gained and **none lost**; byte-exact round-trips 26,196 → 26,264, alternate spellings
1,423 → 1,436. The differential's compared population rose to 3,412 and its divergences 14 → **15**,
which is the finding below. No SDK change: rows and slots in
[`Replacements`](src/main/kotlin/com/wingedsheep/assay/grammar/Replacements.kt) and
[`Triggers`](src/main/kotlin/com/wingedsheep/assay/grammar/Triggers.kt).

### The join: one printed sentence, two abilities, and a table that was measured

`Triggers` already had the shape — `pairedTriggerRule`, written for "Whenever ~ attacks or blocks",
whose KDoc says a `TriggeredAbility` watches one event and Oracle's "or" here joins two. It had one
row. What was missing was not machinery but the *list*, and the list is a corpus question rather than
a design one, so it was counted before it was written:

| the join | lines | how the corpus spells it |
|---|---|---|
| enters or attacks | 164 | "Whenever" |
| attacks or blocks | 41 + **14** | 14 older cards say "When" — Mardu Blazebringer, Windscouter |
| enters or dies | 25 + **6** | 6 predate the word and spell CR 700.4 out — Ichor Wellspring |
| enters or leaves the battlefield | 14 | "When" |
| enters or is turned face up | 7 | "When" |

The two bolded columns are `alsoSpelled`, the kernel capability the fronted-duration band added:
same rule, same `build`, same `match`, a second surface that parses and never prints. That is what
keeps "is put into a graveyard from the battlefield" from being a sixth rule whose two halves agree
until someone edits one of them.

**The cross product was not written, and the reason is the module's own rule.** Ten self-events would
be forty-five joins; the corpus prints five. What is left out is left out for stated reasons rather
than for scale: "or specializes" (5) and "or the creature it haunts dies" (7) name events with no
`TriggerSpec`; "or transforms into <name>" (7) names one event per card; and "blocks or becomes
blocked by a creature" (39) is not a second *self*-event at all but a filtered one, so it belongs to
a rule that can slot the filter.

### The finding: `AnyOf` is a second SDK spelling of the join, and it is not folded

`dsl.Triggers.or` lowers to `EventPattern.AnyOf` — **one** ability watching both events — and
Rakish Scoundrel's golden uses it, with a KDoc arguing that one printed ability should fire once.
It is a good argument. It is also the minority: for "enters or is turned face up" the split is 3–3
(Gadget Technician, Offender at Large, Rakish Scoundrel against Ponyback Brigade, Efreet Weaponmaster,
Culvert Ambusher), and across every other join in the table it is 0–60. So the grammar prints the
majority, Rakish Scoundrel is the differential's fifteenth divergence, and **the fold list does not
grow**: two abilities and one `AnyOf` ability are genuinely different models — they differ the moment
anything copies, counts or removes an ability — and folding them would be the gate agreeing with
itself. A `match` that accepted both would be worse still: two readings of one text is the definition
of `AMBIGUOUS`.

### The product: eight noun phrases where there were two constants

`EntersWithChoice`'s own KDoc says it "replaces the former EntersWithColorChoice,
EntersWithCreatureTypeChoice, and EntersWithCreatureChoice with a single parameterized type", and the
grammar was holding two frozen calls of it — `choose a color`, `choose a creature type`. The same
move the top-of-library band made on `Patterns.Library` applies here, with the axes split by *how
Oracle spells them*:

- **The kind of choice is a noun phrase**, so it is a rule parameter and each is a row: a color, a
  creature type, another creature you control, a basic land type, an opponent, and `CardNamePool`'s
  three — a land card name, a nonland card name, a card name.
- **Who chooses is one word position**, so it is a slot: "choose" against "an opponent chooses", one
  vocabulary the whole noun list shares. Callous Oppressor is the only card that needs it today and
  it costs one rule rather than eight.
- **A chosen number carries data past the kind**, so CR 614.1c gets a rule of its own with the two
  numerals as `minValue`/`maxValue` — Shapeshifter, Talion.
- **`lookAtOpponentHand` is a flag whose spelling the corpus decides.** Every line that has the look
  also says "any card name"; every line without it says "a card name". So Sorcerous Spyglass is one
  sentence with the flag set, not a prefix on the plain rule — a prefix would print "look at an
  opponent's hand, then choose a card name", which no card says.

**Three write-offs, each with its reason, each asserted as a decline in `ReplacementsTest`.**
`ChoiceType.MODE` (~40 lines) carries an `id`, a `description` and an `iconKey` that the printed
"choose Khans or Dragons." does not contain — Outpost Siege's golden spells all three — and a
reconstruction built from invented fields is the reversible-but-wrong class in its purest form. A
bare "choose a number." (4 lines) has nothing to say about the bounds, and `0`/`0` would mean "always
zero". `allowedCreatureTypes` (2 lines) wants a capitalized creature-type run with an Oxford "or"
that no vocabulary here has yet.

### What is left in the family

"As ~ enters, …" dissolved as a decline family: 34 of its 231 declined lines now parse and the rest
re-keyed onto whatever follows them. "When ~ enters …" fell 230 → **177 cards** and "~ enters or …"
183 → **21**. Two things account for most of the residue, and neither is a rule this band should have
written:

- **The reveal lands** (~22 lines) — "As ~ enters, you may reveal a Faerie card from your hand. If
  you don't, ~ enters tapped." Secluded Glen, Game Trail, and the Lorwyn and Zendikar duals.
  `EntersTapped` has `payLifeCost` and `unlessCondition` and no third field for this, so it is an SDK
  change and an `add-feature` rather than a row here.
- **"When ~ enters the battlefield, …"** (~90 lines) — the pre-2024 templating, which Wizards never
  re-issued for the cards that still carry it. 194 corpus cards have the phrase and **185 of them are
  Un-sets, Mystery Booster playtest cards, Alchemy or tokens**; the probe says 8 of the ~100 lines in
  this family would parse if the spelling were accepted. A normalization for it would be correct and
  would buy almost nothing, which is why it is recorded here rather than written.

The genuinely open row is the one the ranking now puts first in this family: "When ~ enters **and**
whenever you cast …" and "When ~ enters **and** at the beginning of your upkeep, …" — a join over two
*different* trigger prefixes rather than two self-events, which wants a rule that slots the trigger
vocabulary on both sides.

## The step-trigger band

"At the beginning of **each opponent's end step**, …" — the third row of the tail ranking, and the
fourth time the answer has been *the SDK already factored this and the grammar was calling it with
every argument frozen*. Whole-corpus coverage 8,102 → **8,105 cards** (+3); the baked ledger
7,888 → **7,891 whole** — Goblin Pyromancer, Parasitic Bond and Wanderlust — with **none lost**; the
"At the beginning …"
decline family **197 cards / 106 sole-blocked / 200 lines → 20 / 20 / 20**, and the twenty that remain
are a different construct entirely (`Other enchantments have "At the beginning of your upkeep, …"` —
a *granted* ability, not a prefix). MISMATCH, AMBIGUOUS and redundant readings stay at 0; the
differential's 15 divergences and 3,412 compared cards are unchanged, so nothing here changed what an
already-readable card means.

**The frozen arguments.** `dsl.Triggers.<player>.beginningOf(step)` is the SDK's one language for
"at the beginning of a step" — its own KDoc says to "reach for this factory for any other combination
of (step, player, binding)" — and `YourUpkeep`, `EachEndStep`, `BeginCombat` and the rest are calls to
it with all three fixed. [`Triggers`](src/main/kotlin/com/wingedsheep/assay/grammar/Triggers.kt) was
calling *the constants*: thirteen whole-prefix rules, one per printed sentence. So "at the beginning
of each opponent's end step" was not a rule nobody had written, it was a **pair of words nobody had
slotted** — the [top-of-library band](#the-top-of-library-band)'s lesson on a `TriggerSpec` instead of
on a `Patterns` recipe.

[`Phases`](src/main/kotlin/com/wingedsheep/assay/grammar/Phases.kt) is that pair of words, and
`Triggers` now slots it exactly once, so the plain step trigger and the graveyard-zoned one ("At the
beginning of your upkeep, **if ~ is in your graveyard**, …" — Ghastly Remains) share every spelling.

**The whose-turn layer is `Player.possessive`, not a table.** Every word this position needs —
"your", "each player's", "each opponent's", "the chosen player's", "enchanted player's" — is already
derived by the SDK so that zone and step descriptions do not each restate it. The rule takes the
`Player` and asks how it is spelled, which makes the grammar and the model one definition; a table
copied in here would agree exactly until someone added a `Player`. What the layer does *not* do is
range over the whole type: `possessive` is total ("target player's", "defending player's") and a step
whose turn belongs to a *target* is a sentence no card writes, so the membership is an explicit list.
**The derivation owns the spelling; the family owns the membership.**

**Three frames, because English has three.** The possessive form is the only one that takes the
whose-turn layer as a slot. `Player.Each` is spelled *both* ways and the majority flips with the step
— "each upkeep" 100:83 over "each player's upkeep", "each end step" 98:23, and 0:13 for the draw
step, where only the possessive form is ever printed — so it is one rule per step with its own
`alsoSpelled` list, exactly as [the top-of-library band](#the-top-of-library-band)'s impulse durations
are. `Player.Each` is consequently absent from the possessive slot, which is what leaves exactly one
rule able to print each of those models. And beginning-of-combat names the *phase*: Oracle puts whose
turn it is in a trailing clause ("combat on your turn", "combat on each opponent's turn"), so
`Step.BEGIN_COMBAT` is absent from the step noun and reachable only there — which is what stops the
possessive frame inventing "your combat".

**The binding is the third argument, and it is the aura frame.** "At the beginning of the upkeep of
enchanted creature's controller" is `phase(Step.UPKEEP, Player.You, ATTACHED)` — the SDK's own worked
example, and what Unstable Mutation's and Lingering Death's goldens write. `Player.You` there is not
an approximation: the binding is what re-scopes "you" to the attached permanent's controller, so an
`ATTACHED` step has no second player it could name.

### What the prefixes read, exactly

| | occurrences | spellings |
|---|---|---|
| read before | 2,572 | 12 |
| read now | **2,720** | **25** |
| still declining | 179 | 20 |

The thirteen new spellings are each opponent's end step and draw step, each player's draw step and
first main phase, the chosen player's upkeep, enchanted player's upkeep, combat on each opponent's
turn, the two attached frames, and four second spellings that parse without printing — "the end step"
(pre-2015 templating for `Player.Each`; Skizzik's golden reads it as `Triggers.anyPlayer.beginningOf(Step.END)`), "each of
your postcombat main phases", "each of your upkeeps" and "precombat main phase".

The 179 that remain are four groups, and only the first is a band:

| what it is | occurrences |
|---|---|
| **delayed triggers** — "the next end step", "your next upkeep", "that turn's end step", "combat this turn" | 132 |
| a non-creature attachment noun — "enchanted **land**'s controller" | 9 |
| an anaphoric controller — "its controller's upkeep", "its owner's upkeep" | 10 |
| not real Magic, or not one step — playtest cards, Archenemy schemes, "each of your main phases" | 28 |

The delayed trigger is a `CreateDelayedTriggerEffect` inside a resolving effect, so it is a *clause in
a sentence* rather than a line prefix, and reading it as an ordinary step trigger would mean a
permanent that sacrifices itself every turn. The attachment noun is printed shape decided by an Aura's
`enchant` line: `normalize/` canonicalizes the attachment *adjective* ("equipped" → "enchanted") and
fixes the noun at "creature", so widening it is a normalization change reaching every "enchanted
creature" in the grammar. Both are write-offs with an expiry date, in the sense
[the conditional-tapped-entry band](#the-conditional-tapped-entry-band) records.

### The payload was the point, and now it is visible

+3 whole cards is what this band *moved*, and it is the [fronted duration](#the-fronted-duration)'s
lesson a second time: **a family that sits at the front of its line measures its payload, not
itself.** The tail ranking keys a line on the text it dies at, so an opening clause is where every
unreadable sentence dies — 197 cards "blocked" were mostly cards whose payload the grammar cannot read
either. The probe said so before the band was written: substituting a known-good prefix into all 200
declined lines leaves **17** parsing.

What changed is that those cards are now keyed on the thing that actually blocks them, and the
ranking says what it is. The family that inherited them leads the table:

```
  cards  sole   lines  tail                       example
  171    79     173    .                          At the beginning of the end step, sacrif
```

— "sacrifice ~." as a bare step, which the grammar reads only as "sacrifice ~ **unless you pay** …".
`SacrificeSelfEffect` beside `SacrificeEffect` is two SDK spellings to classify before that row can be
written, which is the shape
[`Steps.sacrificeFiltered`](src/main/kotlin/com/wingedsheep/assay/grammar/Steps.kt) already records
for the filtered half. Behind it are the triggering **player** as a subject ("that player draws an
additional card" — nearly every each-player step has one, and the grammar has
`Player.TriggeringPlayer` in eight bespoke clauses and no vocabulary), and the delayed trigger above.
Each of those lands on all twenty-five step spellings the day it is written, which is what this band
buys.

### One finding for the engine

`Player.EnchantedPlayer` on a `StepEvent` — the ten Curses that say "At the beginning of enchanted
player's upkeep, …" — is expressible in `mtg-sdk` and is what the grammar reads. The engine's
`TriggerMatcher.matchesPlayerForStep` handles `You`, `Each`, `EachOpponent` and `ChosenOpponent` and
falls through to `else -> true` for everything else, so a Curse's upkeep trigger would fire on *every*
player's upkeep. That is an engine gap rather than an SDK one, so it is reported here rather than
routed around: no Curse has a golden today and none of them reads whole yet, so nothing is currently
relying on it.

## The target quantifier

"Destroy **up to one** target creature." — and every other word English puts in front of "target".
Whole-corpus coverage 8,111 → **8,186 cards** (+75); the baked ledger 7,897 → **7,969 whole** (+72,
with **none lost**); 99 more lines round-trip byte-exact, 17 more normalize as a variant, and 116 fewer
decline. MISMATCH, AMBIGUOUS and redundant readings stay at **0**. The differential compares 25 more
cards (3,765 → 3,790) and its divergences go 35 → 43 — eight new ones, all classified below, none a
parser bug, and the original 35 are the same 35 by name.

Read in two halves: the table itself is +61 cards over two families, and slotting it into the four
remaining target-taking sentences is +14 more. The second half is what tested the first — the claim
that a quantifier is a *row* only means something if a sentence that never had one can take the rows
unchanged, and one of those four (the compound) matched a hand-written card's model byte-for-byte on
the first try.

The family was the top of the tail ranking read five ways: `up to one …` at 174 cards / 99
sole-blocked, `up to two …` at 61 / 38, `Up to two …` at 27 / 25, `up to three …` at 23 / 17 and
`up to X …` at 19 / 12 — five rows of one construct, which is itself the signal that what was missing
was a *position* rather than five rules.

### Six rows, because the noun disagrees in number

Every prefix this grammar has factored so far became a **value in a slot** — the trigger join's
`Prefix`, the fronted duration, `Phases`' whose-turn layer. This one cannot, and the reason is one
word to the right of it. "Up to one target **creature**" and "up to two target **creatures**" put the
noun in different numbers; [`Filters`](src/main/kotlin/com/wingedsheep/assay/grammar/Filters.kt) keeps
its singular and plural as two separately-instantiated cascades because English pluralization is a
table column and not a suffix rule; and a `{filter}` slot is one phrase fixed at declaration time. A
slotted quantifier would have to leave the noun's number undetermined, which is exactly what the round
trip forbids.

So the quantifier is a **row**, a rule that uses it is a *family* of rules, and
[`Targets.quantifiers`](src/main/kotlin/com/wingedsheep/assay/grammar/Targets.kt) is the table:

| printed | noun | requirement |
|---|---|---|
| `target creature` | singular | `TargetPermanent(filter)` |
| `up to one target creature` | singular | …`optional = true` |
| `two target creatures` | plural | `count = 2` |
| `up to two target creatures` | plural | `count = 2, optional = true` |
| `up to X target creatures` | plural | `optional = true, dynamicMaxCount = XValue` |
| `any number of target creatures` | plural | `unlimited = true` |

The rows are exhaustive over the *printed* forms rather than over the SDK's fields. "One or two target
creatures" is a `minCount` below its `count` and is a seventh row nobody has needed yet
(`Combat.returnOneOrTwoTargets` still spells it whole); "target creature an opponent controls" is a
filter, not a quantifier; a `sameController` or a `totalAtMost` is a rider on the noun phrase
and belongs to a layer above the list, exactly as `Filters`' controller clause does.

### `plural` is one column with two consequences

A plural quantifier is exactly one that admits more than one target. That single fact decides both
halves of the model: the noun comes from `Filters.plural`, *and* the effect is written once per chosen
target (`ForEachTargetEffect` over `ContextTarget(0)`) instead of once against the requirement. A
singular row — bare "target creature", or "up to one target creature", which caps at one and merely
permits none — keeps the `BoundVariable` reference every single-target rule already used. There is no
row where the two come apart, which is why it is one column and not two, and why the
`effectOver`/`memberOf` pair that performs the wrapping lives once beside the table rather than in each
verb.

`up to X` is the row worth a note. `dynamicMaxCount` caps the count and says nothing about the
minimum, so `optional = true` is not redundant beside it — without it an X of zero would fizzle the
cast.

`DynamicAmount.XValue` rather than `CastX` is **not** a majority-spelling choice, and calling it one
would be the wrong lesson to leave behind: the SDK draws a semantic line between the two and calls it
load-bearing. `XValue` resolves from the transient resolution context and is populated only while the
object carrying it resolves; `CastX` is the durable, object-scoped reading that rides onto the permanent
a spell leaves behind. So the right one follows from *where the requirement sits*. A spell effect
(Doppelgang, Icy Blast) resolves with that context live → `XValue`. A trigger whose trigger carries the
announced X — cycling, "when you cast this spell" — is also `XValue`, because `TriggerDetector` routes
the announced `{X}` into the trigger's context for exactly that reason (Valor's Flagship reads it that
way, and Rampaging War Mammoth is the line this row wins). A trigger reading the X off the permanent
*afterwards* — Lost in the Maze's "When ~ enters, tap X target creatures" — must be `CastX`, and
`XValue` there is silently zero. This row only ever lands in the first two positions; a row that could
reach the third would have to translate at the lift, and no `DynamicAmount` exists at all for "the X of
an arbitrary activated ability", so that position needs SDK vocabulary before it needs a template.

Only the *bare* wording maps, for two different reasons. "…, where X is the number of verse counters on
~" defines X from the board rather than from the cost — a different `DynamicAmount` behind a trailing
clause `Amounts` owns. "Tap **X** target creatures", no "up to", declines for a stronger reason: it
means *exactly* X where this row means at most X. The corpus prints 40 such lines and models them with
this very requirement, because `TargetObject.minCount` is a plain `Int` that cannot take a
`DynamicAmount` (Icy Blast's KDoc records the approximation). Reading that wording here would be a
lossy normalization rather than a variant, and giving it a rule of its own would make two printed forms
denote one model — the redundant-reading class the gate holds at zero. It stays declined until the SDK
can tell the two requirements apart.

### Two templates, because English agrees past the noun

Five of the seven verbs spell one template. Two do not: "return target creature to **its owner's
hand**" pluralizes to "… to **their owners' hands**", and the agreement reaches past the noun phrase,
where the `Filters` cascade cannot follow it. So the shape takes a singular and a plural template, and
that is also what made the third spelling cheap — Oracle prints the plural possessive **both** ways,
"their owners' hands" 110 times against "their owner's hand" 55, so the minority is
`PhraseBuilder.alsoSpelled` on the same rule (parsed, never printed) rather than a rule of its own.
Scapegoat's "Return any number of target creatures you control to their owner's hand." reads as a
`VARIANT`: the model survives, only the spelling is normalized.

### Six families slot the table, which is the argument that it is one

`quantifiedPermanentSteps` covers the seven one-verb sentences — destroy, regenerate, exile, tap,
untap, return to hand, put on top of library — and the **pump** sentence is the second, sharing
nothing with them but the noun phrase: it carries a fronted spelling, a stat modifier, and a verb that
agrees in number ("Up to one target creature **gets** +2/+0", "Up to two target creatures **each get**
+2/+1"). A quantifier written into one shape would have had to be written into the other. What the two
share instead is the table and the effect-wrapping pair.

Four more followed, and they are the check on whether a row really is a row:

- the **keyword grant** ("Any number of target creatures **each gain** double strike until end of
  turn." — Phalanx Formation), same agreement as the pump one verb over;
- the **compound** ("Up to two target creatures each get +1/+1 **and gain** lifelink until end of
  turn." — Cutthroat Maneuver, Coordinated Assault, Windborne Charge), where every quantified line the
  corpus prints is *plural*, and where both halves are per-target so the whole composite goes inside
  one iteration rather than the iteration being split in two. Oracle attaches the "each" once to the
  pair, so the second verb is bare "gain";
- **damage** and **counters**, which take only the *singular* rows.

That last pair is the interesting one, because a table that claims to be exhaustive has to be able to
say **which rows a sentence takes**. `Targets.singularQuantifiers` is that declaration, and the
criterion for using it is sharp: a family takes the whole table when its plural changes only the
*noun*, and the singular rows alone when its plural is a **different sentence**. Damage over several
targets is not "deals 3 damage to up to two target creatures" — English writes it "divided as you
choose among …", a different requirement (`DivideDamage`). Counters over several targets is not "put a
+1/+1 counter on up to two target creatures" — English writes "on **each of** up to two target
creatures", the distribute sentence and its own family. Handing those two the plural rows would not
merely win nothing; it would read a distribute model as a sentence that means something else, which is
the reversible-but-wrong class the fail-closed matching exists to catch. So the subset is a
declaration with a reason attached, and the singular rows alone are worth 30 printed lines (19
counters, 11 damage).

Between them the four added **+14 whole cards** (8,172 → 8,186) with the gate still at 0/0/0: Abandon
Reason, Burning Sun's Fury, Chainsaw, Coordinated Assault, Cryogen Relic, Cutthroat Maneuver,
Invigorated Rampage, Karfell Kennel-Master, Press the Advantage, Quickbeam, Stress Dream, The Art of
Tea, Wild Pack Squad, Windborne Charge — and Invigorated Rampage picked the compound up inside a
*modal bullet*, which is the modal band and this one composing with nothing said between them.

### The eight new divergences, classified

| card | what differs | class |
|---|---|---|
| Calamitous Tide, Essence Fracture, Second Breakfast | the card unrolls its multi-target effect as a `Composite` of `BoundVariable("creature[0]")`, `…[1]`; Assay writes `ForEachTargetEffect` | second SDK spelling — majority printed, minority reported |
| Offender at Large | `EventPattern.AnyOf` versus two abilities | the entry band's standing finding, new member |
| Seize Opportunity | a stored-collection *name* (`impulseExiled` vs `exiledCards`) | pre-existing gate gap, exposed |
| **Quickbeam, Upstart Ent** | the trigger filter: Assay reads "another Treefolk you control" as `IsPermanent`, the card narrows it to `IsCreature` | **card bug** — the bare-tribal-noun migration's own class, a leftover |
| **Stress Dream** | `order: ControllerChooses` on the bottom-of-library move, in the sentence's *other* clause | pre-existing `TopOfLibrary` rule gap, exposed |
| **Cryogen Relic** | `Effects.AddCounters("STUN", …)` where `CounterType.STUN` is the string `"stun"` | card-side spelling; harmless, `fromName` uppercases |

The four sentences that took the table added the last three, and **all three agree on the requirement
the quantifier produced** — the divergence is elsewhere in the card every time, which is the evidence
that the rows transplanted cleanly. Quickbeam is the one worth acting on and the strongest of the
three: its effect *and* its `count = 2, optional = true` requirement match Assay byte-for-byte,
including the `ForEach(Targets)` wrapping the whole `Composite` rather than two iterations — an
independent hand-written confirmation of the compound's model — and the only thing left over is a
trigger filter narrowed to `IsCreature`, which means a Treefolk *artifact* entering does not trigger
it. It is not fixed here: it is a card in another set and would pull that set's snapshot into a grammar
PR, which is the same reason the three indexed-unroll cards are named rather than cleaned up.

The first is the interesting one and it is **not** a card bug: `EffectContext.buildNamedTargets`
publishes `"$id[$i]"` for every position of a multi-count requirement, so the indexed unroll is a
supported spelling that resolves to nothing for a position nobody chose. It is a *minority* one — six
occurrences across five sets, against a corpus that writes the iteration everywhere else, including
for "destroy two target lands" — so the grammar prints `ForEachTargetEffect` and the gate names the
three cards. They are a safe mechanical cleanup, and until then the unroll is fixed at the declared
count in a way the iteration is not.

Seize Opportunity is worth stating separately because it is **not** about quantifiers at all: the two
models agree on the "up to two" mode exactly, and differ on the name of a collection its *other* mode
stores. A collection name is arbitrary in the same way a target slot's name is, and
`Differential.normalizeSlots` normalizes the second but not the first. That is a gap in the gate rather
than in either model, and this band is the first thing to have driven a card into it — and then Stress
Dream and Cryogen Relic drove two more, which turns a one-off into a pattern worth naming: **a band
that finishes a card's last declining line inherits every unnormalized field in its other clauses.**
The gap to close is `normalizeSlots`, which already covers target slot names and covers neither
collection names, ability ids, nor the `order` field.

### What the band uncovered, in order

The ranking's five quantifier rows collapsed — `up to one …` from 174 cards to **17**, `up to two …`
from 61 to 22, and `up to three …`, `up to X …` and `Up to two …` off the table entirely. What replaced
them is the payload behind the prefix, which is the product:

| tail family | cards | sole | what it needs |
|---|---|---|---|
| `any number of …` | 123 | 76 | divided damage, distributed counters, players, graveyard-zoned targets — the row is now everything the table's sixth row does *not* reach |
| `, where X …` | 59 | 50 | a trailing clause defining X for a target **count**, i.e. `dynamicMaxCount` fed from `Amounts`' existing vocabulary |
| `one other target …` | 50 | 34 | the `other` modifier, which has two SDK spellings to classify first — `TargetFilter.other()` and the `TargetOther` wrapper |
| `each of up …` | 29 | 16 | "put a +1/+1 counter on each of up to X target creatures" — the distribute sentence |
| `choose up to …` | 28 | 18 | the *modal* quantifier, which `Modal`'s KDoc already records as not a row of its header |

The `, where X …` row is the band's own residue and the cheapest of the five: the prefix now reads and
only the clause that defines the number is missing. `any number of …` is the honest one to read
twice — the table's sixth row cost two lines and finished no card, because the corpus writes that
quantifier almost entirely in sentences no verb here covers. It is in the table because the table
claims to be exhaustive over printed quantifiers, not because it paid.

## The trigger join

"When ~ enters **and** whenever you cast a spell with mana value 5 or greater, draw a card." — Up the
Beanstalk, and the top row of the tail ranking by every column: **177 cards, 88 sole-blocked, 179
lines**. Whole-corpus coverage 8,105 → **8,111 cards** (+6); the baked ledger 7,891 → **7,897 whole**
— Bant, Grixis and Naya Sojourners, Necklace of Girion, Shrine of Burning Rage and Up the Beanstalk —
with **none lost**; 12 more lines round-trip and 13 fewer decline. MISMATCH, AMBIGUOUS and redundant
readings stay at 0. The differential compares one more card (3,764 → 3,765) and confirms it, and its
35 divergences are the same 35 by name, so nothing here changed what an already-readable card means.

**The join is the product that [the entry band](#the-entry-band)'s table deliberately was not**, and
the difference is in the printed sentence rather than in the model. Both produce two
`TriggeredAbility`s from one line. Oracle *contracts* five pairs of self-events into a single trigger
word — "enters or attacks", "attacks or blocks", "enters or dies" — and that is a counted list,
because a cross product of the vocabulary would have been forty-odd rules for five sentences. The
"and" join is different: each half prints **its own trigger word** ("and whenever …", "and at the
beginning of …", "and when …"), so the halves are complete clauses, and one rule that slots the
vocabulary on both sides *is* the family. 112 corpus lines, 31 of them opening with "When ~ enters".

### The prefix became a value

`Triggers` held forty-odd rules of the shape `"$surface, {effect}"`, and there was no way to say "a
trigger's `when` clause" — which is exactly what a join needs twice. Spelling the prefixes a second
time for the join was the one thing this module may not do, so the file now has three pieces where it
had one:

- `Prefix` — a `Phrase<TriggerSpec>` plus the effect cascade its payoff takes. The cascade cannot
  travel *inside* the prefix, because it is a property of the event: a trigger whose event names an
  object of its own reads "it" as that object (`Steps.triggeredStep`) and every other trigger reads it
  as the source (`Steps.step`).
- `sentence(prefix)` — `"{trigger}, {effect}"`, the one fail-closed reconstruction every family now
  shares. It reads the event straight off the ability rather than comparing it against a constant, and
  nothing is lost by that: `TriggerSpec` is exactly `(event, binding)`, so the spec a printed ability
  denotes is *total*, and whether this prefix can spell it is the prefix's own `match` to refuse.
- `event` — the prefixes as one alternation, which is the whole of the join rule.

The rows themselves did not change: `triggerRule`, `filteredTriggerRule`, `slottedTriggerRule`,
`batchProduct`, `nthCastRule` and `countersPlacedRule` all return a `Prefix` now and read the same
surfaces they did. The one trigger sentence that is *not* a prefix plus a payoff stayed a whole-line
rule — the graveyard-zoned step trigger, whose rider lands on the ability's `activeZones` rather than
on the event, so it cannot be joined either.

**The payoff is `Steps.step`, and for a join that is the only sound reading.** Two different events
share one effect, so an "it" resolved to a triggering object would mean a different thing under each
of them. The source anaphor is the one that stays true for both: Hoarder's Overflow's "When ~ enters
and whenever you expend 4, put a stash counter on **it**" means the source under either event.

**A pair the contracted table owns is declined in both directions.** `[EntersBattlefield, Dies]`
prints "when ~ enters or dies" and must not also be printable as "when ~ enters and when ~ dies", so
the guard is on the *pair* rather than on the alternation's position — "one printed form per model"
is a property of the model, and `oneOf` ordering deciding it is the thing invariant 2 forbids. No
corpus line writes a contracted pair the long way, so the guard costs nothing. A join of an event with
itself is declined for the same reason and a simpler one: it denotes two identical abilities.

### The ranking's number-one row was a template literal

This is the part worth more than the +6 cards. A `TemplatePhrase` fails at the start of the literal it
could not match, and the old rules made the whole `when` clause *and its comma* one literal —
`"when ~ enters, "`. So every line that began "When ~ enters" and then did anything else declined at
**offset 0**, and `DeclineKey.TAIL`, which keys a family on the text from the decline onward,
collapsed 179 unrelated lines into one family named after a prefix the grammar had read since Phase 1.
177 cards, 88 of them sole-blocked — the largest row in the table, and not a piece of work at all.

Splitting the prefix off moved those declines to the end of the prefix, where the construct that
actually blocks them starts. The family did not shrink; it **dissolved**, into per-payload rows the
ranking can act on:

```
before                                        after (the same lines, re-keyed)
  cards sole lines tail                          cards sole lines tail
  177   88   179   When ~ enters …               15    4    15    the battlefield, create …
                                                 14    11   14    the battlefield, choose …
                                                 …and ~100 more rows
```

Tail families went 10,086 → 10,202 for that reason. The lesson generalizes past this band: **a rule
whose template swallows a whole clause into one literal makes its declines unreadable to the ranking**,
and the fix is the same one that enables reuse — make the clause a slot. The
[fronted duration](#the-fronted-duration) and [step-trigger](#the-step-trigger-band) bands each found
the tail ranking over-stating a front-of-line family; this one found *why* it happens, and it is a
property of the grammar's own factoring rather than of the key.

### The probe under-stated, for a reason that names its blind spot

The feasibility probe over the family predicted 9 parsing lines and **3** whole cards; the band
delivered 12 and **6**. Only the second time a probe has erred low, and the reason is new: it
substitutes a known-good prefix into the lines of *one family*, so it can only see the payoffs behind
that family's key. Three of the six cards are the Sojourners cycle, whose join opens "When you cycle
~ …" and was keyed elsewhere entirely. **A rule with more than one slot reaches more than one family,
and a family-scoped probe is a floor for it** — the same shape as
[the modal band](#the-modal-band)'s under-statement, where the family was a clause position rather
than a line.

### What is left in the family

82 join-shaped lines still decline, and because the rule reads both halves out of the vocabulary the
residue classifies itself — substitute a known-good half and see which side was the blocker:

| what blocks it | lines |
|---|---|
| the **second** half is an event with no rule | 41 |
| **both** halves read — the payload is the blocker | 20 |
| neither half reads | 16 |
| the **first** half is an event with no rule | 5 |

Seventeen of those 41 are one sentence: "Whenever an enchantment you control enters and whenever you
**fully unlock a Room**, …", whose first half the grammar already reads. That is the next row and it is
one prefix — written once, it lands on every context that slots an event, the join included, which is
precisely what a prefix vocabulary buys. Behind it the second halves are singletons ("when you
sacrifice it", "whenever you expend 4", "whenever it attacks while saddled", "whenever you solve a
Case", "whenever a player taps a Mountain for mana"), and the 20 payload-blocked lines are the ordinary
backlog — amass, seek, conjure, heist, "choose left or right".

One structural gap worth stating rather than discovering twice: the trigger cap rider
("This ability triggers only once each turn.") wraps a **single** ability —
see [the batch-trigger band](#the-batch-trigger-band) — so a two-ability line cannot carry it. Three
corpus joins print it, all of them blocked on their event as well, so it costs nothing today; the fix
is to move the rider up to the line, where it would reach the contracted pairs too.

## The final period

`.` — the tail ranking's number-one family, **179 cards, 87 sole-blocked, 181 lines**, and the only
one on that table that names no construct. Under `--rank tail` the key is the text from the decline
onward, so a family called `.` is every line where the grammar read the whole sentence and then
refused the full stop: it wanted *more*, and English had stopped.

That makes it a ranking of one defect shape rather than of one piece of work. A rule whose template
spells an **omissible** modifier as required text can only read the decorated sentence, and Oracle
prints the bare one just as often:

```
At the beginning of the end step, sacrifice ~.        ^ expected " unless you pay "
~ gets +1/+0 for each artifact you control.           ^ expected " on the battlefield."
Put a +1/+1 counter on up to one target creature.
  Target player gains 2 life.                         ^ expected ". " | ", then " | several clauses
```

Whole-corpus coverage 8,186 → **8,234 cards** (+48); the baked ledger 7,969 → **8,015 whole**, with
**none lost**; 50 more lines round-trip and 83 fewer decline. MISMATCH, AMBIGUOUS, non-invertible
normalization and redundant readings all stay at **0**. The differential compares 22 more cards
(3,790 → 3,812) and its divergence list is the same 43 rows by name once five card bugs it caught on
the way are fixed — so nothing here changed what an already-readable card means. The family itself
falls to **99 cards / 41 sole / 101 lines**, eleventh on the ranking.

Three causes, and they are worth keeping apart, because only one of them is what "an optional clause"
sounds like.

### A rider is not part of the sentence

`SelfSteps` had four rules for "sacrifice the source **unless** …" — pay a cost, discard a card,
sacrifice N of something, discard at random — and none for "Sacrifice ~." The bare sentence is the
one 20 lines print (Ball Lightning, Spark Elemental, Hell's Thunder, and the artifacts that eat
themselves for a mana cost), and it is not a special case of any of the four: `SacrificeSelfEffect`
alone is a different value from the `PayOrSufferEffect` a rider builds, so the two spellings cannot
collide and one row closes it. **+6 whole cards**, and the diagnosis is the general one — an "unless"
clause is something English *adds* to this sentence, so a template that contains it can only read the
sentence that has it.

### A layer with no empty row

`Amounts.scopes` is new and it is the band's real content. **Where a battlefield tally counts** is
one layer with three rows, and *five* families each froze a different subset of it:

| Family | ` on the battlefield` | ` you control` | (absent) |
|---|---|---|---|
| `Amounts.battlefieldCount` — "the number of Elves …" | ✓ | ✓ | — |
| `Amounts.drawForEach` — "Draw a card for each …" | — | ✓ | — |
| `Statics.selfPumpPerCount` — "~ gets +1/+1 for each …" | ✓ | — | — |
| `Steps.gainLifeForEach` — "You gain 1 life for each …" | ✓ | — | — |
| `SpellCosts.perUnitSource` — "…costs {1} less for each …" | ✓ | ✓ | — |

Every one of them is the same clause behind a different head, so the layer is published once and each
family maps over it. Nim Lasher is what a frozen row costs: "~ gets +1/+0 for each artifact you
control." is that family's sentence with the *other* row on the end, and it died on the full stop
where the literal " on the battlefield." was expected.

**The empty row is a row.** English omits the clause — "you gain 1 life for each attacking creature"
— and means the whole battlefield, so the bare form is a second *spelling* of the "on the battlefield"
model rather than a model of its own: it parses and never prints, and a card printing it comes back as
a variant. Making the bare form canonical instead would trade the same number the other way and turn
every card that spells the clause out into a variant.

**A counted noun phrase says where it counts exactly once**, and that is what keeps three rows
unambiguous. The clause and the noun phrase's own controller layer are the same layer: "for each
creature you control" could be read as the ` you control` row over a scope-free filter *or* as the
empty row over a filter that already carries the controller, and two readings with two models is the
ambiguity this grammar never resolves by ordering an alternation. So a row with a surface of its own
refuses a filter that carries a controller, and the empty row refuses only the *you-control* one —
which leaves "for each creature an opponent controls" reaching the model through the noun phrase,
where the layer has no row and the model says exactly that.

One frozen constant came off the same rule while it was open. `Statics.selfPumpPerCount` required the
printed modifier's two halves to be equal, on the reasoning that "the printed pair can only spell one
multiplier" — but "+1/+0" spells two, and eleven of the family's twenty-one lines are asymmetric. The
pair is now two numbers, each lowered the way the corpus lowers it: `Fixed(0)` for zero, the bare
tally for one, a `Multiply` above that. That is Nim Lasher's own golden, and getting it wrong would
have reported a divergence on every card the rule reads.

### A fail-closed fold whose write-off had expired

"Destroy target land. ~ deals 13 damage to target creature." — two clauses, each parsing on its own,
each calling its slot `target`, because that is the only name any rule in this grammar mints. Folding
them unchanged gives one script two requirements with one name and two effects reading it: a model in
which the second target cannot be referred to. `Steps.merge` refused, and its KDoc named the fix —
"the gap it names is a slot-name **generator** in `Targets`". [`Targets.slot`](src/main/kotlin/com/wingedsheep/assay/grammar/Targets.kt)
has been there since [the Legions band](#the-legions-band) and had no caller.

It has one now. The numbering is positional, requirement `k` gets `Targets.slot(k)`, and **the first
declarer keeps the bare name** — so every line the grammar read before this folds through exactly the
code it did, and the change is reachable only where the fold used to return null. `match` inverts it
by trying each way the requirements could have been introduced: a distribution is a strictly
increasing list of clause indices, because a target is declared at its first mention and no rule
declares two, and the split is decided by printability and full reconstruction exactly as the
one-requirement version was.

The rename itself goes through the serialized form
([`Slots`](src/main/kotlin/com/wingedsheep/assay/grammar/Slots.kt)) because an `Effect` is a deep
sealed tree with no visitor — the same reason `Differential.normalizeSlotNames` does, aimed the other
way. Two things keep it from being an approximation: the keys are **named**, not guessed (an `id`
field, and the `name` of an object whose discriminator is `BoundVariable`), and **every rename is
verified by undoing it**, so a lossy encode fails closed to a decline instead of quietly changing a
model.

What still refuses is narrower and genuinely undetermined. A clause that declares nothing and reads
the slot anyway is a `Continuations` clause — "… **Untap that creature**." — which this grammar reads
as the *first* target while English resolves it to the most recent mention. With one declared target
those agree; with two they do not, and nothing in the printed line chooses. And
`runEndingInScopedClause` keeps the one-declarer guard outright: a scoped clause takes the rest of the
sentence as its consequence, so whether a target on the far side of the join is inside that scope is
not in the text either.

**+15 whole cards** — Into the Maw of Hell, Lost in the Mist, Aether Helix, Essence Capture,
Suffocating Blast, Trap Essence, Explosive Entry, Vibrant Outburst, Manticore of the Gauntlet, Gurmag
Rakshasa, Combat Tutorial, Crawl from the Cellar, Lorehold Command, and Gollum's Adventure half — and
every future rule that wants a second target now has somewhere to put it.

### Five card bugs on the way out

Every one of the differential's new rows was the card, and all five are the classes this gate exists
to find:

- **Nim Shambler** and **Guidelight Synergist** wrote the battlefield tally as
  `Count(You, Battlefield, …)` where the corpus writes `AggregateBattlefield(You, …)` 603 times
  against that spelling's 49 — the minority spelling `Amounts` already declared non-canonical. Guidelight Synergist also spelled "+1/+0"'s zero half as a multiply by zero.
- **Airborne Aid** ("Draw a card for each **Bird** on the battlefield") and **Crawl from the Cellar**
  ("up to one target **Zombie** you control") read the bare tribal noun as *creatures*. Oracle's bare
  noun is every permanent of that type, which is the migration
  [`DynamicAmounts.permanentsWithSubtype`](../mtg-sdk/src/main/kotlin/com/wingedsheep/sdk/dsl/DynamicAmounts.kt)
  exists for.
- **Orim's Prayer** narrowed "each attacking creature" to `EachOpponent`. The two agree in every
  reachable position — a player is never attacking while being attacked — but the printed noun phrase
  has no controller clause and the literal reading is what the text says.

Guidelight Synergist is a generated card, so the **emitter** was fixed rather than only its output:
`mtgish-tooling`'s self-buff renderer now emits the aggregate and `Fixed(0)`, and its committed golden
moved with it. Fixing the card alone would have left the next render wrong.

### What is left in the family

101 lines, and unlike the 181 they are mostly *not* the same shape. In descending order:

| Lines | Family | What it needs |
|---|---|---|
| 32 | "Exile ~." / "Mill three cards." | the effect that shares its spelling with a **cost** — the grammar reads "Exile ~" only as a cost atom, so the line dies expecting `", "` or `": "` |
| 19 | "Destroy target **Aura**.", "…if you control a **Desert**." | the non-creature subtypes as bare nouns — Aura, Equipment, Vehicle, Gate, Desert, Attraction, Spacecraft, Powerstone. The bare-tribal-noun vocabulary reached creature types and stopped |
| 14 | "Prevent all damage that would be dealt to ~." | a prevention shield with **no duration**, which is a static rather than a one-shot — a different `CardScript` slot, not a missing word |
| 9 | "~ deals X damage to each creature with flying." | the group recipient's controller layer, which is a required choice with no third row |
| 6 | "Destroy target creature **and** target land." | two targets in **one** clause. The fold above numbers two clauses; this is one sentence with two, and no rule declares two |
| 4 | "Destroy all artifacts **and** enchantments." | the plural filter's own join |
| 3 | "…exile a creature you control." as an additional cost | a sacrifice-shaped exile cost; only the graveyard one exists |
| 2 | "…a permanent with mana value 1." | the comparator layer with no *exactly* row |
| 3 | "{0}: ~ gains flying." | a keyword grant with no duration — permanent, so again a different value rather than a missing clause |
| 9 | singletons | Ensoul Ring's "Enchant nonland permanent.", Namor's CDA, Skulduggery's two targets in one clause, Soulcipher Board's "and the other" |

The two worth taking next are the top two, and they are opposites: "Exile ~." is 32 lines of one
missing rule, and the bare subtypes are 19 lines of a vocabulary migration that has already been done
once for a different noun.

## The functional zone

`~ from your …` — **131 cards, 74 sole-blocked, 131 lines**. Second on the tail ranking by cards
blocked and first by `sole`, which is the column that decides work: the row above it was `Devoid` at
134 cards and 16 sole, and that one closed on `main` while this was in flight. The sentence behind
almost all of them is one of three:

```
{2}{B}: Return ~ from your graveyard to your hand.                       63 lines
{1}{B}: Return ~ from your graveyard to the battlefield.                 19
{1}{B}: Return ~ from your graveyard to the battlefield tapped.          19
```

The decline sits on `~`, immediately after `Return`, which reads like a missing verb and is not one.
The grammar has moved the source to a named zone since the first `SelfSteps` rules ("exile it",
"return it to its owner's hand", "put it on top of its owner's library"). What it had never read is a
sentence that **prints where the card is coming from** — and that phrase is the family, because of
where the second half of it lands in the model.

Whole-corpus coverage 8,250 → **8,344 cards** (+94); the baked ledger 8,030 → **8,124 whole**, with
**none lost**. MISMATCH, AMBIGUOUS, non-invertible normalization and redundant readings all stay at
**0**. The family falls to **10 cards / 0 sole / 10 lines** — every one of them "Remove ~ from your
deck before playing if you're not playing for ante", which is a different construct wearing the same
first three words.

### One printed phrase, two SDK fields, and CR 113.6m decides which is derived

"From your graveyard" says two things:

- **at resolution**, that the move happens only if the card is still there — `MoveToZoneEffect.fromZone`,
  the guard whose absence [the graveyard rules](src/main/kotlin/com/wingedsheep/assay/grammar/Graveyard.kt)
  already record as tried-and-kept;
- **at activation**, that the ability can be used while the card sits in the graveyard —
  `ActivatedAbility.activateFromZone`, `TriggeredAbility.activeZones`.

Only the second was blocking. `Activated.abilityFor` reconstructs the whole ability and compares it,
so an activation zone the sentence could not spell made *every* one of these lines refuse to print,
whatever its effect clause said. That is what 74 sole-blocked cards were waiting on, and it is why the
family's headline is a verb and its content is a field.

The obvious fix is to carry the zone up from the clause to the ability — a value threaded through
`Steps`. It does not survive contact with the corpus: the trigger members of this family print the
move **inside a gate** ("Whenever a land you control enters, you may return ~ from your graveyard to
the battlefield." — Bloodghast; "…you may pay {B}. If you do, return ~ from your graveyard to your
hand." — Lingering Phantom, Shambling Cie'th, Killian's Confidence), so the carrier would have to
thread through every wrapper in the cascade and change the type of the slot ten rules take.

The rules text says not to carry it at all:

> **CR 113.6m** An ability whose cost or effect specifies that it moves the object it's on out of a
> particular zone functions only in that zone, unless its trigger condition or a previous part of its
> cost or effect specifies that the object is put into that zone…

So `Recursion.functionsIn` **derives** it, exactly as `Activated.producesMana` derives mana-ability-ness
from CR 605.1a — this module's "a value the SDK carries twice is derived, not spelled" with the
derivation written down in the Comprehensive Rules. One function, called from both `abilityFor`s, and
the trigger half came free with the activated one because a derivation walks *down* into the gate
instead of asking the gate to hand something up.

Two properties worth naming. It **cannot change an existing reading**: no rule the grammar had ever
built a `fromZone`, so before this band the derivation returns `BATTLEFIELD` on every line in the
corpus. And its "unless" clause is load-bearing rather than decorative — it is the Ojer cycle. "When
Ojer Taq dies, return it to the battlefield transformed" carries the same graveyard source and
functions on the **battlefield**, because the dies trigger is what put the card in the graveyard; a
derivation that read only the effect would make the ability wait in a zone it can only reach by having
already fired. Both halves of the exception are implemented — the trigger event, and a cost that
sacrifices or exiles the source.

### The product: one SDK type, reached through two frozen constants

`MoveToZoneEffect` is a destination, a `ZonePlacement`, a library position, a counter to land with and
the guard. [`Recursion`](src/main/kotlin/com/wingedsheep/assay/grammar/Recursion.kt) is its product
with the printed source zone: a **move table** and two riders.

The table's rows spell the whole span from the verb to the destination noun, and the verb is part of
the row rather than a word in front of a destination slot — English agrees on the *pair*. A card comes
back "from your graveyard **to** the battlefield" and goes "from your hand **onto** the battlefield",
and the same destination takes both spellings depending on which verb opens the clause, so a slotted
destination would leave the verb and its preposition undetermined by the model. That is [the target
quantifier](#the-target-quantifier)'s argument one axis over. Where two spellings do denote one model
— "Put ~ from your graveyard onto the battlefield" against "Return ~ from your graveyard to the
battlefield", 1 printed line against 48 — the minority is an `alternate`: it parses and never prints.

The riders are rows with a genuinely **empty** surface, which is the whole point of making them rows:
`ZonePlacement.Default` is what Oracle says by saying nothing, and a rule that had spelled " tapped"
as required template text is precisely the shape that put 19 bare "…to the battlefield." lines in
[the final period](#the-final-period). The counter rider is the corpus's spelling and not the SDK's
shorter one — eight cards write `Composite(move, AddCounters(…, Self))` and none writes
`MoveToZoneEffect.entryCounters` for this sentence.

And a row **declares which riders it takes**. "To your hand" is never printed tapped and never lands
with counters, so it is offered neither; the library row fixes its own `ZonePlacement.Top` instead.
Offering every rider to every row would print sentences Oracle does not have.

### The restriction sentence the family ends on, and the join it does not

The probe is what said to write this second half. Substituting a known-good clause for the move
measured **66 of 131 lines and 36 whole cards**; extending the substitution to swallow the trailing
`Activate only …` sentence measured **92 lines and 59 cards**. `Restrictions.oneActivation` had four
rows, and two were missing:

- **"during your upkeep"** — one printed phrase and *two* model restrictions, so it is an
  `ActivationRestriction.All` rather than two rows of the comma-joined run. Spelling it as two rows
  would print "Activate only during your turn, during your upkeep."; the corpus is 6–2 for the `All`,
  and the two are fixed here.
- **"if {cond}"** — which is the whole `Conditions` vocabulary, reached the way the casting line's
  twin already reaches it.

What is deliberately **not** in is the `" and only "` join — "Activate only if there are four or more
card types among cards in your graveyard **and only** as a sorcery." It is not a missing row. The
sentence joins its restrictions two ways, `", "` and `" and only "`, and nothing in a two-element
restriction list says which one to print: "Activate only during your turn, before attackers are
declared." and "Activate only during your upkeep and only if X." are both lists of two. That is a hard
ambiguity, and this grammar does not resolve one by ordering an alternation. It needs the separator to
become a property of something in the model, which is a piece of design rather than a row.

### What the differential found: 18 cards missing a guard, and four other bugs

Divergences went 43 → 63 the moment these lines became comparable, and every new row was the same
thing: a golden with `activateFromZone = Graveyard` and **no `fromZone` on its effect**. Six cards
write the guard, eighteen did not, and the eighteen have a live bug rather than a shorter model —
`ActivateAbilityHandler` checks the activation zone when the ability is *activated* and nothing
re-checks it on resolution, so a Reassembling Skeleton exiled from the graveyard in response to its
own ability came back anyway. From exile.

Two of them could not have written it: `Effects.PutOntoBattlefieldFromGraveyard` — the facade that
exists to carry this guard, and whose own KDoc says so — had no `tapped` parameter. So the five cards
printing "return this card from your graveyard to the battlefield **tapped**" reached past it, four
for plain `PutOntoBattlefield` and one for a raw `Effects.Move`, and lost the guard on the way. A frozen facade parameter is a card's missing
word, the same finding [the top-of-library band](#the-top-of-library-band) made about a different one.
`Effects.ReturnToHandFromGraveyard` is new beside it, for the destination that had no guarded facade
at all.

Four card bugs came with them, each of a class the module has seen before:

| card | what the golden said | what the text says |
|---|---|---|
| Nim Devourer | `ForceSacrifice(PlayerRef(You))` | the bare imperative is `SacrificeEffect` — `Effects.SacrificeOwn`, whose KDoc already records this split |
| Nim Devourer | `[DuringStep(UPKEEP), OnlyDuringYourTurn]` | the flat pair against the corpus's 6–2 `All` |
| Gangrenous Goliath | `Creature.withSubtype("Cleric")` | "three untapped **Clerics** you control" is any permanent — the bare-tribal-noun reading again |
| Mox Jasper | `ControlCreatureOfType(DRAGON)` | "if you control a **Dragon**" is any permanent; `ControlPermanentOfType` is the facade |
| Killian's Confidence | `sourceFilter = Creature.youControl()` | `OneOrMoreDealCombatDamageToPlayerEvent` reads "…**you control** deal combat damage", so the predicate said it twice |

The list ends at **44**: the standing 43, unchanged by name, plus one.

### The one divergence left, and why it stays

**Urban Retreat** prints "Put this card from your hand onto the battlefield." and its golden carries
`ZonePlacement.Tapped`. Not a card bug: the land's own "This land enters tapped." is an `EntersTapped`
self-replacement, and the engine's *effect-based* entry path does not re-apply a permanent's own
self-replacement — removing the explicit placement fails `UrbanRetreatScenarioTest:148`, which is how
that was checked rather than assumed. So the card compensates, the grammar reads what the line says,
and the two disagree for a reason that lives in the engine's replacement path.

That is worth its own change and not this one: making an effect-based battlefield entry apply the
card's self-replacements touches every `MoveToZone(→ BATTLEFIELD)` in the engine, and the
replacements that would then double-apply are not all idempotent the way "tapped" is.

### What is left, and what it names

52 of the family's 131 cards are read whole — against 74 sole-blocked, the 1.4× overstatement the ranking notes predict — and the residue is almost all one thing:

| lines | example | what it needs |
|---|---|---|
| 13 | "Activate only if you attacked this turn.", "…and only as a sorcery." | the restriction separator above, plus four `Conditions` rows (attacked this turn, gained life this turn, an opponent lost life this turn, you control a legendary creature) |
| 9 | "Remove ~ from your deck before playing if you're not playing for ante." | the ante rules, which the engine does not model |
| 3 | "Put ~ from your graveyard into your library third from the top." | an ordinal leaf for `positionFromTop`; the table's row is written and its number is not spellable |
| 3 | "…to the battlefield attached to target creature you control." | the aura return — a second effect type, and a target declared inside the move |
| 2 | "…tapped. It gains "If ~ would leave the battlefield, exile it instead…"" | a quoted grant after the move, and a cost reduction on the ability |

And the cheapest thing this band named is not in the family at all. CR 113.6m reads the **cost** as
well as the effect, and `from your graveyard: …` still sits on the ranking at **64 cards / 50 sole-blocked**: "Exile ~ from your graveyard: Create two 1/1 red Elemental creature tokens."
(Seasoned Pyromancer). The derivation is already written for it; what is missing is one word in the
SDK — `AbilityCost.ExileSelf` is a `data object` with no zone on it, so a rule cannot yet say *which*
zone the source is exiled from. That makes it the rare band whose grammar half is a single `Costs` row
behind a one-field SDK change.

## The dynamic counter count

`X +#/+# counters …` — **125 cards, 58 sole-blocked, 125 lines**, third on the tail ranking. The
decline sits on the `X`, which means the grammar had read everything in front of it: "~ enters with ",
"put ", "{X}, {T}: put up to ". What it could not read was the count itself.

```
~ enters with X <kind> counters on it.                                        70 lines
put X <kind> counters on <something>…                                         47   (32 with a where-clause)
~ enters with X <kind> counters on it, where X is <amount>.                    16
~ enters with a number of <kind> counters on it equal to <amount>.             15
```

### The finding: the counter count never got its "equal to" sibling

`Steps.countedStepPair` is this module's own generator for a quantity English writes two ways — a
numeral template and an `equal to …` sibling from one call site, disjoint by domain so printing stays
decided by the model. Every counted verb in the grammar has been through it. The three counter
positions never were:

| position | rule |
|---|---|
| a chosen target | `Steps.putCountersOnTargetPermanent` |
| the source or an anaphor | `SelfSteps.putCounters` |
| as it enters | `Replacements.entersWithCounters` |

All three took `Cardinals.word` and nothing else, and the reason was the SDK type rather than the
grammar: `AddCountersEffect.count` and `EntersWithCounters.count` are both plain `Int`. The dynamic
siblings were already there — `EntersWithDynamicCounters(count: DynamicAmount)`, and
`AddDynamicCountersEffect` behind `Effects.AddDynamicCounters`, which had **zero callers here**. So
this is the frozen-facade shape the module keeps finding: the difference between "put two +1/+1
counters" and "put X +1/+1 counters" was never a rule, only an argument the facade already took.

### Two rows, three surfaces

The two clause spellings are *one rule*, not two, because they are one model with a word in a
different place — which is exactly what `alsoSpelled` is for, and why the reader and the fail-closed
reconstruction cannot drift apart between them. `Amounts.equalTo` owns the derivation the way
`Durations.fronted` owns fronting, and *requires* both markers, so a template it does not apply to
fails during object initialization rather than quietly registering a spelling no card prints:

```
{self} enters with X {kind} counters on it, where X is {amount}.     <- canonical
{self} enters with a number of {kind} counters on it equal to {amount}.   <- parses, never prints
```

Which of the two prints is a corpus count and nothing deeper — 48 printed lines put the clause behind
a comma against roughly half that many behind the noun — so a card printing the other comes back as a
**variant** rather than a decline. `Undergrowth Scavenger` and `Rhizome Lurcher` are what that looks
like.

The kind stays a slot, which is why the band reached four tail families rather than the one it was
named for: 18 of the 70 printed "enters with X … counters" lines name a kind other than +1/+1, and
`charge`, `fire`, `gem` and `ice` sat in their own rows.

### The bare `X` is a position, and only one of the three has it

"~ enters with X +1/+1 counters on it." names no count at all — the X is the one announced for the
spell. `Targets.upToXTargets` had already written down when that reading is legal (`XValue` needs the
resolution context live; `CastX` is the durable object-scoped one), and this band adds a fourth case
to the same rule rather than a new rule:

- **the enters-with replacement, self** — `EntersWithReplacements` builds
  `EffectContext(xValue = spellComponent.xValue)` during the permanent spell's own resolution, so the
  context *is* live. `XValue`, and the ten hand-written cards with scenario tests asserting the counts
  agree.
- **the same effect's `otherOnly` branch** — builds a context with **no** `xValue` and gates on
  `if (!effect.otherOnly) continue`. `XValue` there is silently zero; that sentence needs `CastX`.
- **a step** — `Triggers` and `Activated` lift these clauses, and "whenever ~ attacks, put X +1/+1
  counters on ~" carries no announced X. There is no `DynamicAmount` at all for the X of an arbitrary
  activated ability.

So the bare row is the enters position's alone and the two step positions take only the defined
clauses, whose amount is a board tally and means the same wherever the clause is lifted to. A
declaration with a criterion, the way `Targets.singularQuantifiers` is — and the tests pin it, because
the cheap thing to do later is widen it.

### The differential found the same shape one level down

Reading the step clause made **Servant of the Scale** comparable for the first time, and it diverged:

```
When ~ dies, put X +1/+1 counters on target creature you control,
where X is the number of +1/+1 counters on ~.
```

`Amounts.counterCount` reads `EntityProperty(Source, CounterCount)`, and `DynamicAmountEvaluator`
resolves that from **live** state — `counterCountOf` looks the entity up and answers 0 when it is not
there. In the position Oracle usually prints this clause the source is already dead, so the grammar's
model evaluates to nothing. The card knows: it writes `Effects.MoveAllLastKnownCounters` and its own
KDoc argues the equivalence.

That is the bare-`X` problem again with a different value in it, so it gets the same answer.
`Amounts.namesX` refuses the live tally rather than emitting a model that reads zero, and the
translation belongs at the lift in `Triggers`, the one place the position is known — the SDK already
has `DynamicAmount.LastKnownSourceCounters` waiting for it. The refusal is narrow: every other row of
`Amounts.count` reads the board or a zone and means the same wherever it lands.

### Results

**+19 whole cards** (8,344 → 8,363), 76 lines, and the family fell from **125 cards / 58 sole / rank
3** to **4 cards / 0 sole / rank ~1,861** — the four left are `Put up to X +1/+0 counters on ~`, a
player-chosen number rather than an amount, which is a different SDK shape. Byte-exact readings rose
73 and normalized variants 19, which is the `equal to` spelling arriving. Ambiguity, redundant
readings and invertibility all stayed at zero.

The probe had said 33 whole cards for the named family, against 19 delivered — the usual direction,
and this time the gap has a name: two thirds of the where-clause amounts ("the amount of life you've
gained this turn", "the total toughness of other creatures you control", "the greatest number of cards
an opponent has drawn this turn") are rows `Amounts.count` does not have yet. The surface is written,
so each row added there now reaches all three counter positions without being told.

One fix outside the grammar, in the SDK. `CounterType.fromName` special-cased `+1/+1` and `-1/-1` and
fell through to `valueOf` for everything else, so the other four stat kinds answered null — `"+1/+0"`
uppercases to `"+1/+0"`, which is not an enum constant. All six exist in the enum *and* in `Counters`
*and* in `CounterTypeFilter`; only two were reachable by name. The map is now derived from `Counters`
so a seventh cannot be added to one and missed in the other. Both engine callers treated null as
fail-closed (`RemoveAllCountersOfTypeExecutor` no-ops, `StateProjector` empties the affected set), so
the fix only widens what already worked.

**What it named next.** Six of those 18 non-+1/+1 lines still decline, and on nothing this band owns:
`oil`, `study`, `echo`, `void`, `scream` and `isolation` are counter kinds `CounterType` does not name,
so `Primitives.counterKind`'s gate rejects the word. That gate is the right place for it, so the fix
is SDK vocabulary, one justified `CounterType` constant per kind, and six cards behind it.

## The chosen count

`any number of …` — **123 cards, 83 sole-blocked, 123 lines** at the head of this work, fourth on
the tail ranking. It is the first band picked off that ranking whose probe came back *empty*, and
that is the finding rather than a reason not to write it.

### The measurement: the count finishes nothing on its own

Substitute a known-good cardinal for the family's own span — "any number of" → "three" — and re-parse
every declined line behind it. Three of 123 lines get further. **Zero whole cards.**

```
Look at the top five cards of your library. Put any number of permanent cards from among them …
Look at the top five cards of your library. Put three         permanent cards from among them …   still declines
When ~ dies, discard any number of cards, then draw that many cards plus one.
When ~ dies, discard three         cards, then draw that many cards plus one.                      still declines
```

This is [the fronted duration](#the-fronted-duration)'s lesson on a *word* rather than on a clause:
a family that is a **position** measures its payload, not itself. And the payload here is not a
scattering of unrelated sentences — it is one construct, printed in every line the substitution
failed on. "…then draw **that many** cards", "for each creature sacrificed **this way**", "~ deals
**that much** damage". Whatever verb chose the set, the next clause counts it. **1,118 declined lines
in the corpus carry "this way" and 644 carry "that many" or "that much"** — the collection
vocabulary [the batch-trigger band](#the-batch-trigger-band) named and did not write, reached from a
fourth direction.

So what this band ships is the **count**, in every position the SDK has a value for it, and what it
delivers is not whole cards. It is the ranking: the family fell to **77 cards / 52 sole / 77 lines**
and off the top of the table, because 46 lines stopped dying on the count and started dying on the
clause that is actually blocking them. Whole-corpus coverage moves 8,363 → **8,364** (+1), which is
the number this band is honest about rather than the one it claims.

### "any number of" is never a slot — it is a different value in every position

The word looks like it should slot wherever a number word slots. It is the one thing it must never
be. `Cardinals.word` is a `Phrase<Int>` over numbers a card *fixes*; a count the player chooses is a
different SDK **value** each time, and reading the phrase into the counted rules would have printed
one model out of two rules:

| position | SDK value | before |
|---|---|---|
| target | `TargetRequirement.unlimited` | already a [target quantifier](#the-target-quantifier) row |
| activation / additional / payable cost | `CostAtom.VariablePermanents(minCount = 0, …)` | **the type was referenced nowhere in the grammar** |
| a counter cost | `CostAtom.RemoveCounters(count = XValue, self = true)` | reachable — see the finding below |
| an effect | `SacrificeEffect(any = true)` | not written |
| a pipeline selection | `SelectionMode.ChooseAnyNumber` | not written |

The cost row is [the cost band](#the-cost-band)'s frozen-facade finding a sixth time and in its
strongest form. `CostAtom.VariablePermanents`' own KDoc calls `action`, `xMeasure` and `minMeasure`
"three orthogonal axes [that] cover the printed shapes"; the grammar had never called it at all, so
"sacrifice one or more creatures" was a sentence nobody had written rather than a *word* nobody had
slotted. [`VariableCosts`](src/main/kotlin/com/wingedsheep/assay/grammar/VariableCosts.kt) is the
type's product, and `Costs` lifts it into all three contexts `CostAtom` names — which is how
Phyrexian Dreadnought's "sacrifice it unless you sacrifice any number of creatures with total power
12 or greater" costs one `PayCost` lift rather than a rule.

Which axis is a row and which is a slot is decided the way [the entry band](#the-entry-band) states
— by how Oracle spells it:

- **The verb is a row**, because it is not one word. A sacrifice names no controller (CR 701.17a
  lets you sacrifice only what you control, so the clause would be redundant); an exile and a tap
  both name one; only a tap says "untapped" (CR 701.26a). Three frames, not one template with a
  verb in it.
- **The count is a slot**, because it *is* one word position and the noun beside it does not move:
  "any number of creatures" and "one or more creatures" agree in number. That is exactly the test
  the target quantifier's six-row table *fails*, and it is why that one is a table and this one is
  not.
- **The measure is a layer**, one row per printed clause, each owning `xMeasure` and `minMeasure`
  together. Not two axes: the value space is not their product. An absent clause is `COUNT` with no
  floor, and a floor is only ever printed by a measure that names itself — splitting them would make
  `TOTAL_POWER`-with-no-floor spellable, and that rule would then print bare, a second printer for
  the bare form.

And `excludeSelf` is spelled in **two places** — "one or more **other** artifacts you control" in
front of the noun, "untapped creatures you control **other than ~**" behind the controller clause —
decided by the verb. So it belongs to the frame rather than to a layer of its own; a shared "other"
layer would have printed the wrong one for one of the two.

### The finding: two printed forms of one cost value

"Remove **any number of** charge counters from ~" (the mana batteries, the storage lands, Geistflame
Reservoir) is the *same* `CostAtom.RemoveCounters(count = XValue, self = true)` the grammar already
prints as "Remove **X** charge counters from ~". Both are CR 601.2b counts announced by the payer as
the ability is activated, and the SDK has one value for them.

What differs is only how the *rest of the ability* refers back to the number — "Add X mana …"
against "…for each charge counter removed this way" — and that is a property of the effect, a
different slot of the script. So it is one rule with a second surface (`alsoSpelled`), not a sibling
that could print it: registering two printers for one model is what invariant 2 forbids and what the
ambiguity gate catches. "Remove X" stays canonical because it is the majority *and* because it is
the form whose payoff sentence the grammar can already read.

That one line is worth more than the rest of the band put together in ranking terms. It moved
**17 lands** — eleven storage lands and six mana batteries — from "blocked on the cost" to blocked on
exactly one sentence:

```
{T}, Remove any number of storage counters from ~: Add {W} for each storage counter removed this way.
{T}, Remove any number of charge counters from ~: Add {B}, then add an additional {B} for each charge counter removed this way.
```

**18 lines, and they are the cheapest cards left in the whole family** — see below for why they are
not in this band.

### What declines, and why each one is the honest answer

Four variable-count costs the corpus prints that no SDK field can hold, reported rather than
approximated into the nearest one:

| lines | printed | what it would need |
|---|---|---|
| ~24 | "exile any number of cards from your graveyard" | `CostAtom.ExileFrom.count` is an `Int`; `CollectEvidence` is this sentence with a total-mana-value floor but carries **no filter**, so The Capitoline Triad's "historic cards … with total mana value 30 or greater" has nowhere to go either |
| 6 | "exile any number of red cards from your hand" (the Adversary cycle) | the same shape one zone further; there is no variable-count hand cost at all |
| ~10 | "discard any number of cards" | `CostAtom.Discard.count` is an `Int` |
| 6 | "you may pay {1}{G} **any number of times**" (the Adversary cycle again) | a repeated cost, which is not a count of objects and has no value anywhere |

### What is left, and the band it names

77 cards, and the residue is one thing wearing five verbs:

| what blocks it | example |
|---|---|
| the "…this way" / "that many" collection | "Tap any number of untapped creatures you control. You gain 4 life for each creature tapped this way." |
| the counted mana add (18 lines) | "Add {W} for each storage counter removed this way." |
| the plural library search | "Search your library for any number of Goblin cards, reveal them, then shuffle and put those cards on top in any order." |
| `SearchDestination` has no exile | "Search your library for any number of land cards, exile them, then shuffle." |
| phasing, which the grammar has no verb for | "…any number of other target creatures you control phase out." |

The first two are one band and it has a **name and a shape**: X is *announced*, not spelled. CR
601.2b makes a variable cost's chosen number the ability's X, so "for each storage counter removed
this way" is `DynamicAmount.XValue` — but only inside an ability whose cost announced one. Coalition
Relic prints the identical clause after an *effect* ("At the beginning of your first main phase,
remove all charge counters from ~. Add one mana of any color for each charge counter removed this
way."), where the same words mean a collection count instead. Registering the spelling unscoped would
read one as the other, silently, in the class of bug this module exists to make impossible — so it is
**deliberately not in this band**. What it needs is a fail-closed guard where an ability is
assembled: a script that reads `XValue` and a cost that declares none refuses to build. That is one
capability, three guard sites, and it is what turns those 17 lands and the 6 batteries into whole
cards.

The third is the other cheap one and it is the frozen-facade lesson again:
`Patterns.Library.searchLibrary` builds `SelectionMode.ChooseUpTo(count)` with no way to reach
`ChooseAnyNumber`, and the *plural* search sentence is unwritten at any count — "search your library
for three creature cards, put them onto the battlefield, then shuffle" declines exactly where "any
number of" does. Seven sole-blocked cards sit behind it (both Recruiters, Iname, Scouting Trek and
the three "cards named ~" tutors), and the band is the count slot plus five destination rows. Note
that Scouting Trek is *implemented* and does not use the recipe, so writing it will produce a
differential divergence to classify before it produces a card.

## The combat restriction

"Can't be blocked" led the tail ranking by every column — **122 cards, 79 sole-blocked, 122 lines**
— and it is the first band whose ranked construct the grammar could already read. Three times, in
three places, each frozen into a whole sentence:

| where | what it read | what it could not |
|---|---|---|
| `Grammar.flagLine` | `~ can't be blocked.` | any other subject, any condition, any clause position |
| `Statics.blockerRestriction` | `~ can't be blocked by {blockers}.` | the attached permanent, a group, `except by` |
| `Statics.groupCantBeBlockedExceptBy` | `{filter} can't be blocked except by {blockers}.` | the source, the attached permanent |
| `Steps.targetCantBeBlocked` | `target {filter} can't be blocked this turn` | every other quantifier, the source, the anaphor, a group |

Five rules for three of the combinations Oracle prints. The SDK had never been the problem: every
`CantBlock`, `CantBeBlocked`, `CantBeBlockedBy`, `CantBeBlockedExceptBy`, `CantBeBlockedByMoreThan`,
`CantBeBlockedByFewerThan` and `CanOnlyBlockCreaturesWith` carries the affected set as one
`GroupFilter` field and differs only in what it forbids, and `CantBeBlockedByFewerThan` — menace
generalized past two — had a caller in three hand-written cards and none in the grammar. So the band
is the product, in both slots the type list spans.

### The subject is one axis, and it is the SDK's own field

Three spellings, three **disjoint** `GroupFilter` values, so printing is decided by the model and not
by an alternation's order — the property every `oneOf` here is written to have:

| printed | value | printed lines with "can't be blocked" |
|---|---|---|
| `~` | `GroupFilter.source()` — `Scope.Self` | 279 |
| `enchanted creature` | `GroupFilter.attachedCreature()` — `Scope.AttachedTo` | 25 |
| `{filter}` (a plural noun phrase) | `GroupFilter(f)` — a battlefield scan | 10 |

Crossed with seven restriction rows (bare, `by {blockers}`, `except by {blockers}`, `by more than one
creature`, `by more than {n} creatures`, `except by {n} or more creatures`, `can't block`, `can block
only {blockers}`), that is one shape and a table where there were five rules. The subject's
fail-closed half is worth naming because it is done **once for the whole value** rather than per
field: the candidate slot bindings are fed back through the subject's own builder and the result
compared, so an `excludeSelf`, an `excludeTarget`, a `chosenSubtypeKey` or a `Scope.SoulbondPair` —
every field a printed subject says nothing about — refuses to print instead of being dropped.

### The hole in the product is deliberate, and it is what the card bugs were hiding in

The source's bare "~ can't be blocked." is **not** offered as a static, and the reason is the
two-spellings rule: 19 hand-written cards spell that sentence as `flags(AbilityFlag.CANT_BE_BLOCKED)`
against 6 that write `CantBeBlocked()`, so registering a source-scoped bare row beside
`Grammar.flagLine` would be two rules for one text — `AMBIGUOUS` by construction.

The attached and group subjects have no such competitor, and that asymmetry is the whole finding. A
card-level flag lands on the permanent **the card is**, so on an Aura or an Equipment it grants the
evasion to the enchantment or artifact — which never blocks and is never blocked. Three shipped cards
were carrying that no-op: **Cloak of Mists**, **Whispersilk Cloak** and **My Precious**. All three
now write `CantBeBlocked(GroupFilter.attachedCreature())`, and each has a scenario test that fails on
the old reading.

A fourth card had the same bug by a different route. Every ability in
`mtg-sdk`'s `BlockingStaticAbilities.kt` defaults its `filter` to `GroupFilter.source()`, while
`GrantKeyword` and `ModifyStats` — the statics an attachment is otherwise made of — default to
`GroupFilter.attachedCreature()`. **Air Bladder** took the default for "Enchanted creature can block
only creatures with flying." and restricted the Aura; the line beside it, "Enchanted creature has
flying.", took the opposite default and was right. Two neighbouring families with opposite defaults
for the same omitted field is not something a card author can be expected to remember, so the
warning now lives in the SDK KDoc next to the types.

### The durational half is a row of the grant family whose surface is irregular

"Target creature can't be blocked this turn." is `GrantKeywordEffect` — the *same* effect "gains
flying until end of turn" builds — over `AbilityFlag.CANT_BE_BLOCKED` instead of a `Keyword`. Only
the surface differs, and the reason is a fact about the SDK's two keyword vocabularies rather than
about this sentence: a CR 702.x keyword is a **noun** a creature can be said to gain, while an
`AbilityFlag` names a whole sentence and has no noun, so Oracle prints the flag as its own predicate
with the duration spelled "this turn". That makes it a row, not a second grant vocabulary — and once
it is a row, the four restrictions beside it (`can't block this turn`, `can't attack this turn`,
`can't attack or block this turn`, `can't be blocked this turn except by …`) are rows of the same
table, each one SDK effect.

The table is instantiated in the three positions the module already keeps apart, exactly as
`Prevention.clausesFor` and `SelfSteps.retargetable` are: every quantifier English prints in front of
"target", the source-and-pronoun subject (which is also what lets "~ gets +1/+0 until end of turn and
can't be blocked this turn." read as the two clauses it is), and the "that creature" anaphor. The
pronoun is **deliberately absent** from the anaphor position: nine printed lines say "It can't be
blocked this turn." about a permanent the same clause animated ("{1}{U}{B}: Until end of turn, ~
becomes a 3/2 blue and black Elemental creature. It's still a land. It can't be blocked this turn."
— Creeping Tar Pit), and reading those as the target would be byte-perfect and about the wrong
creature.

Moving `effectOver`/`memberOf` out of `Steps` and onto `Targets.Quantifier` is what let a second
family take the whole table without a second copy of the iteration-space decision. It is the same
knowledge `Quantifier.requirement` already is: what one quantifier *denotes*.

### The measurement, and the four times the probe overstated

The band's honest sub-band table, each row measured with the transformation that row's rule actually
performs:

| sub-band | lines | readable after the substitution | whole cards |
|---|---|---|---|
| `except by {blockers}` | 20 | 12 | 7 |
| `except by {n} or more creatures` | 8 | 8 | 6 |
| the durational table | 52 | 22 | 12 |
| the other subject positions | 10 | 2 | 1 |
| conditioned (`as long as` / `if` / `unless`) | 31 | **2** | **1** |

The first probe run substituted a known-good stand-in (`can't be blocked by Walls`) for the whole
`except by …` span and reported **18** cards; the exact one, which changes only the two words the rule
changes and keeps the printed filter, reports **7**. Fifth time, same direction, same cause — *a probe
that performs the family's own transformation has no gap to be wrong in; one that stands in for it
does.*

The band delivered **+93 whole cards** (8,653 → 8,746) against a table summing to ~28, and the
difference is the durational rows for the *other* three restrictions: "can't block this turn" alone is
59 printed lines across its own decline families, which this family's ranking never counted.

### What the differential found

21 more cards became comparable (3,851 → 3,872) and every one of the five new divergences was a card
bug:

| card | bug | class |
|---|---|---|
| Cloak of Mists | the evasion was a card flag on the Aura | attachment scope |
| Air Bladder | `CanOnlyBlockCreaturesWith` took the `source()` default | attachment scope |
| Invisibility | `Creature.withSubtype(Wall)` where a bare tribal noun is `Permanent` | the bare-tribal-noun migration |
| Rocksteady, Crash Courser | the same, in the subject noun phrase | the bare-tribal-noun migration |
| Relentless X-ATM092 | "Return this card **from your graveyard**" with no `fromZone` guard | the functional-zone band's class, card 19 |

Whispersilk Cloak and My Precious carry the same attachment-scope bug and are *not* comparable —
their line is "Equipped creature can't be blocked **and has** shroud", a static clause run the grammar
does not read — so those two were found by grepping the flag rather than by the gate. That is worth
recording: a family's own findings are not bounded by what the gate can currently compare.

After the fixes the differential is back to its baseline **44** divergences at **988.6‰** agreement,
with none of them new.

### What is left, and the band it names

The family fell to **63 cards / 44 sole / 63 lines**. Its largest remaining sub-band is the
conditioned form, and the honest reading of it is the band's second finding: 31 lines, an upper bound
of 19 cards, and **2 of 29 conditions readable**. "As long as defending player controls an untapped
land", "as long as you've drawn two or more cards this turn", "if you've cast two or more spells this
turn", "as long as there are eight or more permanent cards in your graveyard" — the payload is
`Conditions`, and `CantBeBlockedIfDefenderControls`, `CantBeBlockedIfCastSpellType`,
`CantBeBlockedUnlessDefenderSharesCreatureType` and `CantBeBlockedWhilePropertyAtMost` are sitting in
the SDK waiting for it. Writing the conditional wrapper here would have bought one card; naming the
condition vocabulary is what the 31 lines are actually for.

Two smaller residues, both `Filters`:

- the blocker slot's missing noun phrases — "creatures with flying **or reach**" (3 cards, a keyword
  disjunction beside the colour and subtype ones `Filters` already layers), "artifact creatures
  **and/or** white creatures" (3, a join of noun phrases), `legendary` (the known 416-line supertype
  layer), and `Vehicles`;
- "**Each** creature you control can't be blocked by more than one creature." (3 lines) — "each" as a
  plural subject quantifier, which `Filters.plural` does not spell.

And one static clause run: "Enchanted creature **can't be blocked and has** shroud", "Enchanted
creature **gets +2/+0 and** can't be blocked" — the `Statics.pumpAndKeyword` shape generalized to a
run of restriction clauses, about 10 lines. That one is a `Statics.line` question rather than a
member of this family.

## The card's mana value

`card with mana …` — high on the tail ranking when it was picked, and its shape is the one worth
carrying forward, because the construct the ranking named is not what was blocking it.

### The diagnosis is a word, and `assay parse` states it

```
Search your library for a creature card with mana value 3 or less, put it onto the battlefield, then shuffle.
                                  ^ expected " with mana value " | " with " | " you control" | " card, put it onto the battlefield, then shuffle" | …
```

The grammar has read "creature **with mana value 3 or less**" since the counting band. What it could
not read is the same clause one word to the right, because every card-position rule spelled the head
noun in **its own template** — `"return target {filter} card from your graveyard to your hand"`,
`"search your library for {filter} card, …"`. That puts "card" in the *sentence* and freezes the noun
phrase at its type: a suffix clause attaches behind the head noun, and in card position there was no
head noun inside the phrase for it to attach behind. One printed word, and a family near the top of
the ranking.

So the change is two pieces, and the second is the one that pays.

### The mana-value qualifier is a 3×3 table with two empty cells

| | equal | at most | at least |
|---|---|---|---|
| a numeral | `mana value 3` | `mana value 3 or less` | `mana value 3 or greater` |
| the announced `X` | `mana value X` | `mana value X or less` | — |
| a clause | `mana value equal to …` | `mana value less than or equal to …` | — |

English **postfixes** the comparison to a number and **prefixes** it to a phrase: "3 or less"
against "less than or equal to the number of lands you control". Nothing in the model chooses between
them — `ManaValueAtMost(3)` has one printed form and `ManaValueAtMostDynamic(…)` has another — so the
comparison cannot be a slot over one template. A slot would make "mana value less than or equal to 3"
a second spelling of the first row, which is printing left undetermined. It is three generators over
one comparison list instead, each taking only the comparisons its value shape has a spelling for.

The equality row is that observation at its limit: **equality's postfix form is the empty string.**
"Mana value 3" is not an abbreviation of a comparison Oracle left out — the bare numeral *is* how the
equality is written, which is why `""` is a row of the table rather than a case above it. Both empty
cells are the SDK's and both are visible in the corpus: one card prints "mana value X or greater" and
there is no `ManaValueAtLeastX` for it to be, and no card at all prints a clause with "or greater".
Across the whole Oracle bulk the seven filled cells cover all but a handful of the places a
mana-value qualifier appears, and the handful is "mana value 4 or 5" (Transit Mage and three
siblings) — a *disjunction* of two equalities rather than a comparison, which declines as the
different construct it is.

Its SDK finding is one missing call. `CardPredicate.ManaValueEqualsDynamic` exists, the engine
evaluates it, and `manaValueAtMostDynamic` has a fluent builder — the equality sibling did not, so
Talion, the Kindly Lord reaches past the facade to the raw constructor. Naming an existing
composition is the one kind of `mtg-sdk` change this module may make on its own, and this is one.

### `card` is a layer, and where it sits is the finding

[`Filters.cardNoun`](src/main/kotlin/com/wingedsheep/assay/grammar/Filters.kt) is a fourth
instantiation of the noun cascade, beside `plural`, `pluralSubject` and `spellQuality`, with the head
noun *inside* it. Its place in the layer list is the whole point:

> the layers above it are modifiers English writes **in front** of a head noun; the layers below it
> are clauses English writes **behind** one.

A position that prints a head noun therefore splits the cascade in exactly one place, and every
suffix layer reaches card position without being told — keyword, power, and mana value all at once.
Three details follow from the split rather than being chosen: the type phrase stays **singular in
both numbers** because Oracle inflects only the head ("creature cards", never "creatures cards" —
which the noun-in-the-template shape *could* print, and the counted library search did); the article
derives from the printed form of the whole card noun, so "**a** creature card" and "**a** card" come
from one function; and the **controller layer is absent**, because an object in a library or a
graveyard is owned rather than controlled and every sentence here says which zone in its own words.

The migration is what made it a refactor rather than an addition: every template across `Library`,
`Graveyard`, `Costs`, `SpellCosts`, `TopOfLibrary`, `Amounts` and `Conditions` that spelled the noun
itself gave the word back to the noun phrase, and **three rules were deleted** because they became
rows of it.
`Graveyard.returnAnyCardToHand` was exactly the general rule with `Any`; `Costs.discardCard` and
`exileAnyFromGraveyard` were `constant`s for models that are *definitionally* `Discard(Any, 1)` and
`ExileFromGraveyard(1, Any)`. Each had a KDoc paragraph explaining that `Filters` had no noun for
`Any` — true when written, and the kind of write-off [the conditional-tapped-entry
band](#the-conditional-tapped-entry-band) says has an expiry date.

### The residue named a defect one layer over, and paid again

With the mana-value clause readable, the family re-keyed onto `with mana value …` — and its top
example was not a new construct:

```
When ~ enters, exile target creature an opponent controls with mana value 3 or less.
```

The cascade had `controlledBy` as its **outermost** layer, so it printed "creature with mana value 3
or less an opponent controls". Oracle puts the controller clause in *front* of the quality clause on
all but fourteen cards in the corpus — so the grammar had been reading the fourteen and declining the
rest. The two layers commute in the model (`controllerPredicate` is its own field, not a member of
`cardPredicates`), so only English was ever at stake, and swapping them paid a second time over with
the divergence set unchanged. The rare order stays readable as an `alternate` over a quality
vocabulary that excludes the bare pass-through — which is what keeps "creature you control" at
exactly one reading and the redundancy count at zero.

That is the general lesson: **a band that makes one layer reachable will measure the layer next to
it.** The residue is not a smaller version of the family; it is whatever the family was hiding.

### What the gate found: card bugs, most of them one misreading

Every new divergence the band produced was a bug in a shipped card. Most share a single misreading,
and it is the sharpest thing here: **"mana value N or less" implemented as "fetch N cards".**

| Card | Printed | Shipped |
|---|---|---|
| Bog Glider | a Mercenary permanent card with mana value **2 or less** | up to **2** Mercenaries, any mana value |
| Rathi Intimidator | a Mercenary permanent card with mana value **2 or less** | up to **2** Mercenaries, any mana value |
| Defiant Falcon | a Rebel permanent card with mana value **3 or less** | up to **3** Rebels, any mana value |
| Zur the Enchanter | an enchantment card with mana value **3 or less** | up to **3** cards, **no filter at all** |

All four are mtgish-generated, and the emitter has since grown the guard that would have refused
them — `"ManaValueIs" in blob` declines the whole search to SCAFFOLD — so these are stale output
rather than a live generator defect. The mechanism is worth knowing anyway: the emitter reads a
search's count with `findInteger(args)`, which walks the *whole* args subtree for the first integer,
and on these cards the only integer in the IR is the mana-value threshold sitting in the filter.

The rest are one each of shapes this module has already named. Unearth and Disembowel simply dropped
the cap (Unearth returned any creature card from your graveyard; Disembowel destroyed any creature
whatever X was paid) — the class [the top-of-library band](#the-top-of-library-band) records, where
**a field the grammar cannot produce is a field nothing is checking**. Teshar, Ancestor's Apostle was
missing the `fromZone = GRAVEYARD` guard, one more instance of [the functional
zone](#the-functional-zone)'s finding, visible only now that the clause in front of it parses. And
Star Charter restated `Patterns.Library.lookAtTopRevealMatchingToHand` — the recipe whose own KDoc
names that card — by hand instead of calling it, and lost the `revealed = true` on the move to hand
doing so, so a card the text says to *reveal* went to hand unseen. All are fixed here and the
divergence set is back to the entries that predate this change.

### What is left in the family

The family is off the tail ranking entirely. What still declines with a readable mana-value clause is
the sentence around it, and three positions account for most of it:

- **the spell position** — "Counter target spell with mana value 4 or greater." The frozen-facade
  lesson once more: `Filters.spellQuality` carries the table already, and `Stack`'s counter rules
  simply do not slot it. The caret lands at the end of "Counter target spell".
- **the clause values `Amounts.count` cannot spell** — "less than or equal to **~'s power**" (Carmen
  and Winter Soldier), "your devotion to black", "1 plus the sacrificed creature's mana value" (the
  Birthing Pod cycle). Each is a row in the count vocabulary, not a row here.
- **the destinations** — "from your hand onto the battlefield", "from among them onto the
  battlefield", "from your graveyard rather than pay this spell's mana cost". `Patterns.Library`
  parameters nobody has slotted yet, exactly as [the top-of-library
  band](#the-top-of-library-band) found them.

One kernel primitive came out of this band and belongs to the next family that needs it.
[`deferred`](src/main/kotlin/com/wingedsheep/assay/syntax/Phrase.kt) resolves a slot on first use
rather than at construction, because a qualifier can be measured by a count and a count is taken over
a noun phrase — `Filters` → `ManaValues` → `Amounts` → `Filters` is a genuine cycle in English, and
the JVM answers an initialization cycle by handing back a half-built object whose slot reads `null`.
Duplicating either vocabulary to break it is the one thing this module exists to prevent, so the
indirection is in the kernel and knows nothing about mana values.
## The life amount, and the possessive that names an object

"…life equal to …" — the tail ranking's **number two when it was picked**: **114 cards, 81 of them
solely, over 115 lines**, second only to the bare `.`. It is not one construct. It is three
independent layers stacked behind one caret, and separating them is most of the work.

```
When ~ dies, each opponent loses 5 life. You gain life equal to the life lost this way.
                                                  ^ expected a number
```

The caret is not on "life equal to" at all — it is on the word after the *verb*. Seven life rules
were `countedStep`s, whose only variable is a numeral, while the damage verbs beside them had been
`countedStepPair`s (numeral **and** "equal to …" clause, from one call site) since the counting band.
So the family is the seven sentences having no clause form, and everything the clause would say is a
second question.

Whole-corpus coverage went 9,511 → **9,538 cards read whole**; declined lines 34,535 → 34,495. The
baked verdict ledger moved 9,228 → **9,255 whole**: thirty cards in, three out, and all three of
those are a pre-existing wrong reading this band's own guard caught (below). The
differential is the number that matters here and it did not move: **54 divergences before, the same
54 after**, card for card — with two more cards compared and agreeing. Both of the divergences this
band *did* introduce were bugs in it, and both are below.

### The collision the old KDoc deferred, and why the domain split beats both alternatives

The rows were not `countedStepPair`s for a stated reason, and it was a real one:

> "You gain 1 life for each creature you control" and "You gain life equal to the number of creatures
> you control" are one model, and Oracle prints the first 131 times against the second's 23 — so the
> "for each" family below is the canonical spelling, and adding the clause here would be a second
> rule that can print the same value.

The KDoc then weighed two ways out and rejected both. Refusing the clause loses the 23 lines. Making
the whole clause an `alternate` loses more: `gainLifeForEach` spells only *battlefield* aggregates, so
a life gain counting a graveyard would parse with nothing able to print it. Its conclusion was that
the fix is to give the distributive form the full `Amounts.count` vocabulary — a band of its own.

There is a third way, and it is the module's own first-listed answer to ambiguity applied to the
**amount** instead of to the sentence. Split the domain: the distributive keeps the tallies it can
print, the "equal to" clause keeps everything else, and the lines that print the clause over one of
those tallies read through an `alternate` and print back as the distributive. Neither half loses
anything, because **each value has exactly one printer**.

The detail that makes the partition total is which set the predicate names. It is what the
distributive can **print**, not what it can read, and those differ: `Amounts.scopes`' bare row is an
`alternate` — English omits the clause and means the whole battlefield — so a tally only that row
could spell has no canonical printer over there and has to stay this band's. Testing `Scope.canonical`
is the whole of it, and without that test a handful of aggregates would round-trip into a model
nothing could print back.

### The possessive is a product, and the SDK had already factored it

The clause form on its own is worth about 35 of the family's lines — the counts `Amounts.count` could
already spell. The other 136 are one construct:

| | power | toughness | mana value |
|---|---|---|---|
| the source (`~'s`, "its", "this creature's") | 503 | 133 | 157 |
| a chosen target ("its", "that creature's", "that card's", "that spell's") | | | |
| the triggering object ("its") | | | |

`DynamicAmount.EntityProperty` is an `EffectTarget.SingleEntity` × an `EntityNumericProperty`, and English
spells it as exactly that product: a possessive naming the object, then the noun naming the
characteristic. So the grammar is the product too — two tables, one rule — which is three rows and a
possessive vocabulary rather than the twenty-one printed phrases they cross into. The rows are
measured: over the Oracle bulk, power 503, mana value 157, toughness 133, and nothing else reaches
double figures.

**"…equal to its mana *cost*" is not a row**, though it is printed 44 times. It is not a number: it
names the symbols to pay, and every one of those lines is an alternative-cost sentence ("…you may pay
life equal to its mana value rather than paying its mana cost"). Reading a cost as a quantity is
precisely the value-the-sentence-does-not-say this module refuses.

### One word, five objects, and the position is the only thing that says which

The layer cannot be a row of `Amounts.count`, and the corpus is what forces it. "Its" names a
different object in every sentence it stands in:

| card | "its" | |
|---|---|---|
| Syr Ginger, the Meal Ender | the source it sacrificed | `Source` |
| Divine Offering | the artifact the clause before it destroyed | `Target(0)` |
| Grim Feast | the creature its filtered trigger matched | `Triggering` |
| Dark Confidant | the card it just revealed | — |
| Tribute to Hunger | the creature an opponent sacrificed | `Sacrificed(0)` |

Nothing in the words says which. So this is `SelfSteps.retargetable`'s treatment one layer down:
`Amounts.propertyOf(possessive, reference, tag)` is a shape, the three instantiations go exactly where
their **nominative twins** already live — the source beside `SelfSteps.anaphoric` in a first clause,
the target beside `Continuations` in a later one, the triggering object beside `SelfSteps.triggering`
inside a filtered trigger — and the sentences, their scripts and their fail-closed reconstructions stay
one piece of code.

A row in `count` would also have collided with what is already there: `counterCount` slots
`Primitives.self`, so inside that vocabulary "it" **already** denotes the source, and a second anaphor
in the same alternation is two readings of one text.

The possessive vocabularies are spelled rather than derived from the nominative ones. "It"
possessivizes to "its" with no apostrophe while `~` and "that creature" take one, so a lowering that
appended `'s` would print "it's power" — a different word. Which spelling is canonical is
`targetPronoun`'s measurement re-taken in the possessive: "its ⟨characteristic⟩" 525 lines against the
demonstratives' 149, so the pronoun prints and the four nouns parse.

### A later position is two lists, not one

The target reading went into `Cascade.laterAtom` and the target-position cards still declined on their
own full stop. `laterClause` — the vocabulary for a later clause of an ordinary sentence run — does not
slot `laterAtom`; it builds its own list, and `Continuations.all` appears in **both**. A rule registered
in one of the two later positions is registered in half of them, and the symptom is a caret at the end
of a line that has otherwise parsed.

### The differential caught two, and one of them was byte-perfect and wrong

**Tribute to Hunger.** "Target opponent sacrifices a creature of their choice. You gain life equal to
**that creature's** toughness." The line declares exactly one target and it is the *opponent*; the
noun the possessive names is the creature they sacrificed, which the SDK spells
`EffectTarget.SacrificedAsCost`. The reading round-tripped byte-perfectly and meant a player's toughness.

`renumbered`'s existing dangling-anaphor guard could not see it: `EffectTarget.ContextTarget(0)` is an
**ordinal into the line's requirements**, not a slot name, so `Slots.references` walks straight past
it. The target reading therefore needs a guard of its own, and it is the same guard one axis over —
the line must declare exactly one target, and that requirement must be one that can never resolve to
a player. It is an allow-list, so a requirement the SDK adds later has to be admitted on purpose. The
sacrificed-object anaphor is a position of its own, and the ranking now names it directly.

**Ravenous Amulet.** "{4}, {T}, Sacrifice ~: Each opponent loses life equal to the number of soul
counters on ~." A gap in `Amounts.counterCount` that this band merely made *reachable*: it reads the
source's **live** tally, and the ability's own cost has already sacrificed the source, so the amount
resolves to zero. `Amounts.namesX` records exactly this and refuses the value in the trigger position,
because "which of the three a line means is decided by the ability it is lifted into, and a step cannot
see that." The activated-ability fold is a second such position, so it refuses too. Deriving the
translation instead is the better answer and is work of its own — it has to run in both directions,
since a golden carrying the last-known value must come back as the live one before `Steps.step` can
print it.

P/T needs no such rule, and the asymmetry is the engine's rather than a guess:
`DynamicAmountEvaluator` has an explicit last-known fallback for power and toughness, keyed on the
source and triggering ids, and none for `CounterCount` — `counterCountOf` reads the live
`CountersComponent` and answers 0 when the entity no longer has one. So Syr Ginger's "{2}, {T},
Sacrifice ~: You gain life equal to its power." reads as written, and the counter form cannot.

**The refusal then found three more of the same defect**, which is what re-baking the verdict ledger
is for. Shrine of Burning Rage, War Dance and Glittering Stockpile each sacrifice the source in the
cost and read its counters in the effect, and each had been counted as *read whole* while denoting a
value that resolves to zero. None of the three is hand-written, so nothing shipped wrong — but three
byte-perfect wrong readings is a better description of the ledger's old number than the ledger gave.
They are the only cards this band moves **out** of `whole`, against thirty moved in.

### The SDK finding is one missing name

`DynamicAmounts` names the source/target/triggering grid against power/toughness/mana value, and it
was **eight cells of nine** — `sourceManaValue()` had no name while its eight neighbours did. Naming an
existing composition is the one kind of `mtg-sdk` change this module may make on its own, and this is
the second time a band has found the grid's one empty cell (the card's-mana-value band found
`ManaValueEqualsDynamic` the same way). An axis that is complete in eight of nine places is a table
someone filled in by hand.

### What is left

The three atoms this band deliberately did not take, in the order the corpus ranks them:

- **The sacrificed-object anaphor** — a fourth instantiation of `propertyOf` at a position the grammar
  does not have yet. This is where the family's own residue went: with the three positions readable,
  the ranking re-keys the rest onto `the sacrificed creature's` at **25 cards, 19 of them solely, over
  26 lines**, which is the decomposition confirming itself.
- **The "this way" back-reference** — "the life lost this way" (18), "the damage prevented this way"
  (8), "the damage dealt this way" (6). Not a board read at all: it names what the clause before it
  did, which is `Effects.DrainLife` and `ContextProperty`, a different model and a different band.
- **The damage verbs' empty `leading` vocabulary.** `countedStepPair`'s property-first order — "~ deals
  damage equal to its power to target creature" — has been a live rule with nothing but `counterCount`
  to fill it. `propertyOf` now exists; instantiating it there is a few lines and reaches 195 printed
  lines the split was written for.

## The mana spend restriction

"Spend this mana only to cast creature spells." — the tail ranking's **top family by every column**:
**116 cards, 64 of them solely, over 118 lines**, and a probe that agreed at **62**. Whole-corpus
coverage went 8,748 → **8,806** (+58); the baked verdict ledger 8,519 → **8,576 whole**, with 57 cards
gained and **none lost**. No new SDK type and no SDK change at all: one new grammar file, one new
clause in `Mana`, and two spellings that were frozen in the rule beside it.

### It is not a sentence. It is a field on the sentence before it

Every printed instance is a *second* sentence following an "add …" clause, and what it denotes is the
`restriction` field on that clause's effect — one field on each of `AddManaEffect`,
`AddColorlessManaEffect`, `AddManaOfChoiceEffect` and `AddDynamicManaEffect`. That is why it could not
be a clause in `Steps`' run: a run member is a `CompositeEffect` element, and this is not an effect.
The rule spans **both sentences** (`"{add}. {spend}"`), which is `Grammar.amplifyLine`'s shape one
slot in — the fragment is the only place a line's two contributions can meet, and the clause is the
only place a sentence *pair's* can.

Putting it on the clause rather than in `Activated` is what made the family cheap. The same two
sentences are printed after an activated ability's colon, after a trigger's comma, after a loyalty
ability's `+1:`, as a bare spell effect, and inside a granted ability's quotation marks. All five slot
`Steps.step`, so all five inherited the rule without being told — and the choice form
("Add {U} or {R}. Spend this mana only to cast a noncreature spell." — The Emperor of Palamecia) needed
one extra rule, because that line is two abilities sharing both a cost and a restriction.

The strip is what keeps the fail-closed property. `Mana.production`'s leaf re-reads what it writes, so
a restricted effect prints "{G}", reads back bare, compares unequal and refuses; the any-colour and
combination rules refuse one by reconstructing the whole script. That behaviour was already there as a
guard, and this band made it load-bearing in the other direction: the wrapper hands the inner clause an
effect with the restriction removed, so a rider or a non-default expiry still refuses rather than
printing a bare sentence and dropping it.

### The axis cannot be a filter, and that is a fact about the SDK

Every other "what does this apply to" family in this grammar slots `Filters`. This one cannot:
`ManaRestriction` is a **closed vocabulary of spend contexts**, not a `GameObjectFilter`, so a filter
slot would have nowhere to put its value. That is not a gap. A spend context is not a set of objects —
"turn permanents face up", "unlock a door" and "activate equip abilities" name special actions and cost
payments no object filter describes — and the two contexts that *are* about a card's characteristics
are exactly the two the SDK parameterizes.

So the grammar becomes the same product the SDK is:

| axis | printed | SDK |
|---|---|---|
| card type × {spells, abilities, both} × negated | "artifact spells or activate abilities of artifacts", "noncreature spells" | `CardTypeSpellsOrAbilitiesOnly` |
| subtype list | "Dragon spells", "Mount or Vehicle spells", "a Dragon spell or an Omen spell" | `SubtypeSpellsOnly` |
| one subtype, spells *and* abilities | "Dragon spells or activate abilities of Dragons" | `SubtypeSpellsOrAbilitiesOnly` |
| mana-value floor × `{X}` clause × creature-only | "spells with mana value 5 or greater or spells with {X} in their mana costs" | `SpellsWithManaValueAtLeast` |
| eleven parameterless contexts | "creature spells", "activate abilities", "unlock a door" | the atoms |
| the join | "cast an enchantment spell, unlock a door, or turn a permanent face up" | `AnyOf` |
| the one negative sentence | "This mana can't be spent to cast a nonartifact spell." | `CannotCastSpellsOtherThan` |

**The negative is a different sentence, not a negated spelling of the positive one**, and the SDK is
emphatic about why: every "spend only to …" clause is a whitelist that blocks each spend it does not
name, while "can't be spent to cast a nonartifact spell" blocks exactly one thing and leaves activating
an ability, paying a ward cost and turning a permanent face up legal. Both wordings exist over the same
card types — "Spend this mana only to cast a **noncreature** spell" (The Emperor of Palamecia) against
"This mana can't be spent to cast a **nonartifact** spell" (every Powerstone) — so the two sentences
carry a distinction the words are the only record of.

### The declared empty cell, and the guard it puts on the join

`CardTypeSpellsOrAbilitiesOnly(CREATURE, allowSpells = true, allowAbilities = false)` and
`CreatureSpellsOnly` mean the same thing and would print the same words. All 15 hand-written cards that
print "cast a creature spell" use the second and none uses the first, so the card-type row **declares
that cell empty**: the product covers every type but creature in its spells-only column, and the atom
covers creature. Same treatment `Mana` gives `ManaColorSet.Specific` and `Filters` gives the bare
subtype — one text, one model, resolved by measuring the corpus rather than by preference.

The consequence is the interesting half, and the gate found it. "Cast artifact spells or activate
abilities of artifacts" is *one* atom with both booleans set, so an `AnyOf` of the row's two halves
would print those same words — a guard the join needs anyway. But **the empty cell means the atom
stands in for the creature cell inside the join too**, and the first run of the touchstone reported
exactly one ambiguity: Gwenna, Eyes of Gaea's "cast creature spells or activate abilities of creature
sources" read both as the combined row and as `AnyOf(CreatureSpellsOnly, abilities of creatures)`. A
declared hole has to be declared everywhere the value can appear, not only where the rule that owns it
lives.

### Number is not in the model, so half the family is an alternate

Oracle writes both "cast **a** creature spell" and "cast creature spell**s**" for the same value: the
printed number tracks how much mana the clause added, which the restriction does not carry. Exactly one
prints, and the plural is canonical — it needs no article agreement, it is the spelling the SDK's own
`description` strings use, and the bare contexts ("activate abilities") have no singular at all. The
same argument runs through the whole file: four spellings of one card type's abilities ("abilities of
artifacts", "abilities of artifact sources", "an ability of an artifact", "an ability of an artifact
source") are one value, because a source *is* any object with that card type in any zone by Mishra's
Workshop's own printed ruling; and "or **to** activate", "**and** activate" and "and/or" are joins the
model has no room for. 1,640 → **1,706** lines now normalize from an alternate spelling.

### The neighbours the probe found, and the frozen word in one of them

The family's probe said 62 whole cards. Two *other* decline families turned out to be the same job,
because a card whose add clause cannot be read never reaches its restriction sentence and is keyed
somewhere else entirely:

| family | cards | sole | probe |
|---|---|---|---|
| `Spend this mana …` | 116 | 64 | 62 |
| `mana of any …` — "Add **three mana of any one color**." | 39 | 21 | 16 |
| `colors. Spend this …` — "Add two mana **in any combination of colors**." | 14 | 8 | 8 |

The second row is a defect, not missing work. `Mana.addAnyColour` spelled its plural template
`add {n} mana of any color` — and Oracle prints "add two mana of any **one** color" **63** times in the
corpus against "add two mana of any color" **3** times. The rule was reading the three oddities and
declining the sixty-three cards. It is the same shape as `Filters`' controller layer sitting outside
the mana-value qualifier: a modifier frozen at whichever spelling the first card to need it happened to
use. The fix is one `alsoSpelled` with the two templates swapped — and the *singular* takes the pair the
other way round, because "add one mana of any color" is what 625 cards print and "of any one color" is
the lone oddity. **Which spelling is canonical is a per-count measurement, not a rule about the word.**

The third row is a row: "in any combination of colors" is `AddManaInAnyCombination`'s own default colour
set, all five, where the existing rule read only the enumerated form ("in any combination of {R} and/or
{G}").

### What the differential found

26 more cards became comparable (4,156 → **4,182**) and the gate reported **two** new divergences, both
of them card bugs and both of them in a *different* line of the card the mana sentence had just
finished:

| card | bug | class |
|---|---|---|
| Fabrication Foundry | "Return target artifact card **from your graveyard**" with no `fromZone` guard | the functional-zone band's class, card 20 |
| Interdimensional Web Watch | restated `Patterns.Exile.impulse` by hand and named its pipeline collection something else | the restate-a-recipe class |

Both are the pattern the band before last named: *a band that finishes a card's last line inherits its
other clauses' unnormalized fields.* Neither card was comparable before, because one declining line is
enough to keep a whole card out of the differential. After the fixes the count is back to its baseline
**46**.

### The finding that is not this band's to fix

Widening the subtype join by two spellings — "cast a Dragon spell or an Omen spell" and "or **to**
activate an ability of a Hero source" — added two more cards and **two more divergences**, and they are
one parser bug with seven cards already in the baseline behind it. The grammar reads a bare subtype in
**card** position as `Permanent.withSubtype`, inherited from the battlefield reading the
[bare-tribal-noun migration](../docs/oracle-assay.md) settled over 104 cards. In card position that
predicate is wrong, and the corpus says so out loud: **Boggart Birth Rite is a Kindred Sorcery with the
Goblin creature type**, so it is "a Goblin card" that is not a permanent, and Boggart Harbinger's
"search your library for a Goblin card" must be able to find it. Five Goblin, six Elf, four Giant, four
Merfolk, three Faerie and four Elemental cards in the corpus are non-permanents carrying a creature
type — which is exactly the Harbinger cycle's tribe list.

`Filters` already contains the correct reading and the argument for it: `spellSubtype` exists because
"a spell on the stack is not a permanent", and a card in a library is not a permanent either. So the
fix is that instantiation repeated for the card position — and it is **a flip plus a migration**, not a
row: 28 hand-written cards spell the card-position filter with `Permanent.withSubtype` against 22 with
`Any.withSubtype`, so flipping the grammar first would trade seven divergences for twenty-eight. That is
the trap the bare-tribal-noun migration recorded ("flipping first would have left 103 unexplained
divergences"), and the honest thing is to name the band rather than half-do it inside this one.

### What is left

The family fell to **3 cards / 2 sole / 3 lines**, and the restriction *vocabulary* now reads **129 of
the corpus's 205 restriction sentences**. What blocks the rest is mostly not this sentence:

- **the add clause above it** — "Add {G}{U}." (a run of *different* symbols, which `Mana` declines on
  purpose as a `CompositeEffect` it does not build; 7 cards, 5 sole), "Add X mana of any one color,
  where X is ~'s power" (a where-clause), "Add one mana of any color in your commander's color
  identity" (8 cards, 6 sole);
- **`ManaSpellRider`** — "When you spend this mana to cast a Dragon creature spell, you gain 2 life"
  (9 cards, 7 sole) and the two "…, and that spell can't be countered" riders. The SDK models these
  and the grammar has no rule for them; this is the nearest adjacent band;
- **contexts with no SDK atom** — "on costs that contain {X}" (4 lines, and Rosheen Meanderer is a
  card people play), "a multicolored spell" (4 cards), "a colorless spell", "spells from your
  graveyard", "your commander";
- **the chosen type** (5 lines) — now a restriction atom, `ManaRestriction.OfChosenType(creatureOnly)`,
  that the engine binds to the source's chosen type when the mana is made, so it can fill the ordinary
  restriction slot (and an `AnyOf`) — no grammar rule reads it yet;
- **`creatureOnly` on a printed subtype** — "cast Dragon creature spells", "an Elf creature spell". The
  field exists on `SubtypeSpellsOrAbilitiesOnly`, but every hand-written user of it is a chosen-type
  card whose printed wording is "a creature spell of the chosen type", so reading a *named* subtype onto
  it is a model the corpus does not vouch for. Declined on purpose.
- ~~**an invariant plural** — "activate abilities of **Myr**"~~. **Closed by
  [the invariant plural](#the-becomes-tapped-trigger-and-the-invariant-plural).** The write-off was
  right about the danger and wrong about the only fix: widening the pattern would indeed give every
  bare singular subtype a second reading as a plural, but *naming the nine words English does not
  inflect* does not. Myr Reservoir reads whole.

## The becomes-tapped trigger and the invariant plural

The third band picked off a *set's* backlog rather than off the tail ranking, and the first picked
off a set with no `backlog/sets/` entry at all. Five Lorwyn cards were implemented by hand — Drowner
of Secrets, Fallowsage, Judge of Currents, Veteran of the Depths, Merrow Commerce — and the grammar
was extended until Assay read each of them whole: **9,149 → 9,191 whole cards**, for two families
whose only connection is that one Merfolk tribal set prints both.

`just assay-ready LRW` is what makes the pairing honest again: **2 Assay-ready** of the set's 187
missing cards, so four of the five were cards the grammar could not read, and "did the grammar learn
to read it" is a gate the card work cannot pass by accident.

### "Becomes tapped" is four rows the tap/untap pair had never been given

`Triggers.self.becomesTapped()`, `BecomesUntapped` and the `becomesTapped(binding, filter, …)` factory have
been in `mtg-sdk` for as long as the tap-event atom has, and 26 hand-written cards use them. The
grammar had no rule for any of it. So this half is not a modelling problem at all — it is the shape
this file keeps finding, a family the SDK factored correctly and the parser had simply never been
pointed at: **123 corpus lines print "becomes tapped" and 35 print "becomes untapped"**, and every
one of them declined on the word after "Whenever".

Four rows, two shapes, and the split is the SDK's own: `triggerRule` for the SELF binding, which
takes the source and no filter, and `filteredTriggerRule` for the ANY binding, whose noun phrase is
a slot. Judge of Currents' "a Merfolk **you control**" needs no controller row of its own — the
filter's own `controlledBy` layer carries it, exactly as the blocked family beside it does.

Three things the rows deliberately do **not** spell, and each is a field on `TapEvent` that the
reconstruct-and-compare refuses to print this sentence for:

- **`reason`** — `BecomesTappedForTeamwork` narrows the event to a teamwork cost payment (CR
  702.194a) and Oracle spells that narrowing as an extra clause. A flag on this surface would print
  "whenever ~ becomes tapped" for a card that says something else.
- **`batch`** — "whenever one or more Merfolk you control **become** tapped" is a different event
  under CR 603.2c, fires once per tap batch rather than once per permanent, and belongs to
  `batchPrefixes`. Nothing here may grow a "one or more" surface, for the reason the sacrifice family
  records.
- **`firstTimeEachTurn`** — a per-permanent cap with its own printed clause.

`triggeredFilter` grew one `when` arm for `TapEvent`, which is the whole of the plumbing: the
filtered rules read one `GameObjectFilter` off three event shapes through that function, and this is
the fourth.

### The invariant plural: a pattern that required a letter English does not always add

Merrow Commerce is "At the beginning of your end step, untap all **Merfolk** you control." The rule
for it — `groupStep("untap all {filter}", …)` over `Filters.plural` — has existed since the group
family landed, and `bareSubtype` has built `Permanent.withSubtype` for a plural bare noun since the
104-card migration. The sentence still declined, on the noun, because `Primitives.pluralSubtype`
tokenizes with `Regex("[A-Z][A-Za-z-]*s")` and **"Merfolk" has no "s" in it**.

That is a different property from the one `pluralCandidates` already handles. "Plains" is invariant
*and* ends in "s", so it tokenizes and only the de-pluralization needed ranking — the bug the
differential caught on its first run. These nine end in no "s" at all, so they were unreachable in
**both** directions: a plural-position bare subtype declined, and a filter carrying one could not be
printed even if something else had built it.

The fix is a named list, and naming it is the point. This file already carried the write-off — "one
line, and not worth that", against `Myr Reservoir` — and its reasoning was sound as far as it went:
dropping the "s" from the pattern would let *every* singular subtype tokenize as a plural, and
`pluralSubtype` and `subtype` would then read one word two ways with two different numbers. What the
write-off missed is that the alternative to widening a pattern is not always leaving it alone.
`INVARIANT_PLURAL_SUBTYPES` is nine words spliced into the pattern as an alternation, each closed
with a `(?![A-Za-z-])` boundary so a listed name cannot match a prefix of a longer one — without it
"Fisherman" tokenizes as "Fish" and strands "erman".

**The list is read off printed Oracle text, not off English.** A type earns a row when the corpus
puts the bare word in a slot only a plural can fill: "Other **Merfolk** you control get +1/+1", "the
number of **Kithkin** you control", "**Eldrazi** you control are Slivers", "activate abilities of
**Myr**" standing beside "activate abilities of Dragon**s**". A distributive singular ("each Myr you
control") is not evidence and does not count. Types English probably does not inflect either — Kor,
Viashino, Rhox — stay off the list until a line puts one in a plural slot, because a name added
without evidence is a guess that round-trips perfectly.

### What it moved

**55 cards' blocking decline cleared, 41 of them all the way to whole**, and the split is clean:
34 blocked on "becomes tapped", 10 on "becomes untapped", 11 on an invariant plural. The residue is
the effect clause rather than the trigger — Surgespanner's "you may pay {1}{U}. If you do, …",
Freyalise's Winds' untap replacement — which is what a prefix family looks like once it reads.

### What the differential found

One card, and it is the fail-closed bucket doing its job. **Deepchannel Duelist [ECL]** spells one
printed noun two ways *inside one card*: its static reads "Other Merfolk you control get +1/+1" as
`Permanent.withSubtype`, and its trigger reads "untap target Merfolk you control" as
`Creature.withSubtype`. The static was migrated with the other 103 and the target was missed. The
card had never been compared, because the plural noun on its *other* line declined and one declined
line declines the whole card — so the migration's own gate could not see it. A family that makes one
line readable is how the cards nothing verified come out.

## The tap/untap choice, and a restriction spelled from its own name

The fourth band picked off Lorwyn's backlog, and the second to be paired with hand-written cards:
Pestermite, Stonybrook Angler, Merrow Reejerey, Dreamspoiler Witches and Glen Elendra Pranksters
were written by hand and the grammar was extended until Assay read each of them whole —
**9,228 -> 9,263 whole cards**, +35, from three rules.

`just assay-ready LRW` keeps the pairing honest the same way it did last time: **2 Assay-ready** of
the set's 182 missing cards, so all five were cards the grammar could not read, and "did the grammar
learn to read it" is a gate the card work cannot pass by accident.

### "Tap or untap" is a choice between two verbs, and the SDK already spells it

`quantifiedPermanentSteps` has had rows for "tap {q}target {filter}" and "untap {q}target {filter}"
since the family landed. It had none for the two together, so **47 corpus lines** — every one of
them "tap or untap" — died on the word after "tap", where the grammar was expecting a number.

There is no "tap or untap" effect in `mtg-sdk` and there should not be one: `TapUntapEffect` carries
the direction as a `Boolean`, and a choice between two fixed actions is what `ModalEffect` already
means. The corpus had converged on that reading before the grammar reached it — Granite Witness,
Sewer-veillance Cam, Elite Interceptor and Inverted Iceberg all write `Effects.May` over a two-`Mode`
`ModalEffect` with `countsAsModalSpell = false`, and two of them say in their KDoc that they are
copying the third. So the row is a sixth entry in an existing table, spelling the idiom the cards
already agreed on.

`countsAsModalSpell = false` is the load-bearing argument and it is also what makes the row safe.
`Modal`'s "Choose one —" rule builds `ModalEffect.chooseOne`, whose flag defaults to `true`, so the
two models are never equal and neither rule can print the other's — the collision is closed by the
model rather than by rule order. It is the truth about the card as well: CR 700.2 modality is a
property of the *spell*, and tap-or-untap is decided on resolution.

`Mode.description` is left to the SDK's own default. It is presentation, the differential drops it
before comparing, and a noun invented for it here would be a string in the grammar that no printed
text supports.

### A restriction whose surface was written from the model's name

`Triggers.restrictions` shipped two rows, and the negative one spelled itself
`" during each opponent's turn"` while naming itself "during an opponent's turn". **No card in the
corpus prints that clause after a prefix this grammar reads.** All ten lines carrying "each
opponent's turn" attach it to something else — "Whenever you cast **your first spell** during each
opponent's turn" (Alela, Wavebreak Hippocamp, Mischievous Chimera, Arena Trickster, Dreamstalker
Manticore), or a combat permission (Party Crasher) — and every one declines on the prefix. So the
surface was reachable by nothing, while **20 cards** printing "during **an** opponent's turn"
against the plain `you cast a spell` prefix declined on the word the row existed to read.

The fix is one article, and the interesting part is what it is *not*: "each" is not kept as an
`alsoSpelled`. The two spellings are not one restriction written twice. "Each" is printed only where
a per-turn cap on the *prefix* wants a distributive reading, and folding it in here would let that
family inherit a row it never asked for and print its cards back with the wrong article. When the
first-spell prefix lands it brings its own row. The unit test that asserted the old surface now
asserts that it declines, with the count behind the decision.

This is a shape worth naming, because it is cheaper to find than a missing rule: a surface written
from what the *model* is called rather than from what the corpus *prints*. It round-trips perfectly
and reads nothing.

### The causative "have", and why it cannot be a spelling of the wrapper

Dreamspoiler Witches needed a third rule. `mayClause` wraps any readable clause as "you may
{inner}", but English cannot put that in front of a clause carrying its own subject — "you may
target creature gets …" is not a sentence — so Oracle reaches for the causative and de-inflects the
verb with it: "you may **have** target creature **get** -1/-1 until end of turn". That inflection is
*inside* the wrapped clause, where a slot cannot reach it, so the causative can never be a spelling
of the wrapper and has to be written at the clause's own call site. `mayCountedStep` records the
same printed-shape fact for "You **may** gain 3 life", and `Amounts`' `mayHaveTargetSuffer` had
already written two causatives whole for the same reason. `mayPumpTargetPermanent` is the third.

### What the differential found: one card, two spellings, twice over

**Captain of the Mists [AVR]**, and it diverged on *both* of its lines — which is the fail-closed
bucket doing exactly what it is for. The card had never been compared, because until this band its
second line declined, and one declined line declines the whole card.

Its activated ability wrote the tap-or-untap choice as `Effects.ChooseAction` over two
`EffectChoice`s, alone against seven cards using the `ModalEffect` idiom. That is a second SDK
spelling to classify rather than fold, and the reading with seven cards behind it wins — with a
rules argument on top: `ChooseActionEffect` filters infeasible options and auto-selects when one
remains, which quietly takes away a choice the rules leave open, since tapping an already-tapped
permanent is legal and simply does nothing.

Its trigger read "Whenever another **Human** you control enters" as `Creature.withSubtype`. That is
the bare-subtype migration's own residue — the 104-card sweep that moved a bare creature-type noun
onto `Permanent.withSubtype` (CR 205.3) missed this one, exactly as it missed Deepchannel Duelist's
target. Both scenario tests pass unchanged after the fix.

Corpus-wide the differential is back to its baseline **51** with **15 more cards compared**, so the
band cost no divergences and closed one.

## The artifact/creature type pair, in both orders

"Destroy target **artifact or creature**", "Sacrifice an **artifact or creature**", "Whenever another
**creature or artifact** you control dies" — the pair sat in no tail row of its own, because the
decline landed on whatever followed the noun ("or creature.", "or creature an …", "or artifact you
…"), so it was ten mid-table families rather than one. `Filters.TYPES` had every other two-type pair
the corpus prints and not this one.

The band is two rows, and the reason it is two is the finding. The SDK publishes
`GameObjectFilter.CreatureOrArtifact` and the cards also write the `or` fold `Artifact or Creature`;
both are an ordered `CardPredicate.Or`, so they are two values, and Oracle prints the pair in both
orders. The cards nearly follow the print — "artifact or creature" is the fold, "creature or
artifact" the named filter — so each printed order is the row for its own value, exactly like
"artifact or enchantment", and neither needs an `alternate`. No plural: "artifacts and creatures" is
not a spelling the singular says anything about, the same write-off the other pairs carry.

### What it moved

Probe ≈44 whole cards across the ten tail keys; delivered **+44** (7,739 → 7,783 over the
implemented population).

### What the differential found

Twenty-two new divergences, twenty of them card spellings fixed in the band:

- **Eighteen cards wrote `CreatureOrArtifact` for printed "artifact or creature"** — Putrefy, Cat-Owl,
  the seven that exile or tap "target artifact or creature an opponent controls",
  the sacrifice costs, the ONE oil-counter cards. Behaviourally identical (an `Or` is unordered at
  runtime), but the value is the print-order one, so the goldens move only in member order.
- **Dreg Recycler [MOM]** used `Effects.DrainLife(1)`, which gains life equal to the life *actually
  lost*; the card says "you gain 1 life", a fixed amount. Now `LoseLife(EachOpponent) then
  GainLife(1)`, the spelling every other fixed drain uses.
- **Dune Drifter [DFT]** and **Lorehold Charm [SOS]** returned a graveyard card with
  `PutOntoBattlefield`, dropping the graveyard guard `PutOntoBattlefieldFromGraveyard` exists to
  carry; Lorehold Charm also distributed the mana-value cap over both `Or` members.

Two stay as standing findings: **Tarrian's Soulcleaver** spells its counter target
`EquippedCreature`, the minority of the attached-creature spellings `SelfSteps` already names; and
**Dune Drifter**'s "mana value X or less" in an enters trigger is `CastX` on the card (correctly — the
spell is gone when the trigger resolves) where the grammar reads `ManaValueAtMostX`. The second is a
grammar finding outside this band: X inside a permanent's own enters trigger means the cast X.

## Toughness N or greater / or less

"Destroy target creature with **toughness 4 or greater**", "Tap all creatures with **toughness 2 or
less**" — `Filters` had the power pair as two quality rows and nothing for toughness, though
`CardPredicate.ToughnessAtLeast` / `ToughnessAtMost` and their `toughnessAtLeast(n)` /
`toughnessAtMost(n)` builders are what every hand-written card already uses. The band is the two
sibling rows in the quality layer, so every noun position that offers the power clause — singular,
plural, card, controller-first — offers this one too. No `alternate`: Oracle prints the toughness
clause one way.

### What it moved

Probe 24 lines / 17 whole cards corpus-wide (dropping the clause); over the implemented population,
where the family reaches 11 cards, delivered **+6** (7,783 → 7,789), and the verdict ledger moved
exactly the probe's **17** (10,739 → 10,756 read whole) with no card leaving `whole`. The rest decline
on their payload — "can't be blocked by creatures with …", a second ability on the card.

### What the differential found

Nothing new: the six cards it finished were compared and all six agree (7,373 → 7,379 compared,
divergent unchanged at 75). The hand-written spellings of this predicate were already right.

## Draw and lose life, with the second subject elided

"You draw two cards **and lose 2 life**." — Night's Whisper, Moonglove Extractor, Decode
Transmissions, Visions of Villainy, and the upkeep and end-step drains on Doctor Doom and its kin. The grammar read the full-stop spelling ("Draw two cards. You
lose 2 life.") and the subject-repeated join ("…and you lose 2 life"), but not the ellipsis newer
Oracle wording prints, where "lose 2 life" has no subject of its own. The band is two `alternate`
rows over the model the full-stop run already builds (`DrawCards(n) then LoseLife(n, Controller)`),
plus an `alsoSpelled` on the X-count draw-and-lose in `Amounts` ("you draw X cards and lose X life,
where X is …").

The subject is spelled into the template rather than made a fourth join of `tailsOf`, because a bare
"and lose N life" tail cannot see who the clause before it named: Oracle prints the same ellipsis
after plural subjects ("any number of target players each mill a card and lose 1 life"), where the
loser is someone else.

The rows are offered at the sentence-terminal clause position, not as clause-run members. The gate
said why in one run: inside "Surveil 1, then **you draw a card and lose 1 life**." (Hymn of the
Faller) a two-effect clause folds into a *nested* composite, which no card carries and nothing can
print. Flattening nested composites in `merge` instead was tried and broke 235 lines — other rules
build composites the cards deliberately keep as one element. Hymn declines until the run can read
the elided subject as a tail of its own.

### What it moved

Probe 19 lines / 12 whole cards corpus-wide; over the implemented population delivered **+8**
(7,790 → 7,798), compared 7,380 → 7,385.

### What the differential found

One new divergence, a standing finding: **Visions of Villainy [MSH]** writes its "costs {1} less if
you control a Villain" as `ReduceGenericBy(FixedIfControlFilter)`, the `FixedIf…` half of the
`FixedIf…` / `OnlyIf` split the spell-cost band recorded. No card bugs.

## Doesn't untap during the next untap step

"Tap target creature an opponent controls. **That creature doesn't untap during its controller's
next untap step.**" (Stitched Mangler) and "{T}: Add {U} or {B}. **~ doesn't untap during your next
untap step.**" (Waterveil Cavern and the other four Champions of Kamigawa duals). The grammar read
exactly one spelling of the freeze — "It doesn't …" as a `Continuations` row with the pronoun frozen
into its template — so the demonstrative and the source both died on the sentence. Tail key "doesn't
untap during …".

The fix is the `.` band's third question applied: the row spelled by hand what its family
parameterizes. It is now a `SelfSteps.retargetable` member, one model in every position —
`GrantKeyword(DOESNT_UNTAP, target, UntilAfterAffectedControllersNextUntap)` — so the later position
reads "it" / "that creature" / "that permanent" and prints the pronoun, and the source position reads
the name. Only the possessive moves with the position: the source's controller is the reader, so
Oracle says "your next untap step" of the source and "its controller's" of anything else, and each
instantiation takes the one its cards print. The mana half needed nothing: `Activated.choiceWithRider`
already copies any step onto each colour's ability, which is how the painlands landed.

### What it moved

Probe 46 lines / 22 whole cards corpus-wide (dropping the sentence; 18 for the "next untap step"
subset). Over the implemented population delivered **+6** (7,798 → 7,804): the five CHK duals and
Stitched Mangler. The rest of the family is other sentences — "tap that creature" over a trigger's
subject (Kashi-Tribe Warriors, Mercurial Kite), the plural "They don't untap during their
controller's …", the static "during its controller's untap step" with a condition — and declines on
them.

### What the differential found

Nothing new: compared 7,385 → 7,391, divergent unchanged at 76, and the six cards agree. The
hand-written spellings were already the SDK's one model for the clause.

## That was dealt damage this turn

"Destroy target creature **that was dealt damage this turn**." (Crushing Pain, Initiate of Blood,
Stingblade Assassin, Unsparing Boltcaster and the rest). Tail key "that was dealt …". The SDK has one
spelling — `StatePredicate.WasDealtDamageThisTurn`, written through the `wasDealtDamageThisTurn()`
builder — so the band is one quality row in `Filters`, beside the counter and power/toughness rows.
It is a trailing clause and sits after the controller clause, which is where Oracle prints it
("creature an opponent controls that was dealt damage this turn"), and it strips the top of the
*state* predicate stack the way `withCounter` does.

Singular only. No card prints the plural ("creatures that were dealt damage this turn"), so the
plural cascade has no row for it.

### What it moved

Probe 23 lines / 19 whole cards corpus-wide (dropping the clause). Over the implemented population
delivered **+6** (7,804 → 7,810), compared 7,391 → 7,396. The rest of the family is
"any target that was dealt damage this turn" (Needle Drop; "any target" has no filter to qualify),
the cost-reduction "if it targets a creature that …", and cards with a second unread line.

### What the differential found

One new divergence, a card bug, fixed: **Unsparing Boltcaster [TDM]** wrote "it deals 5 damage" as
`DealDamage(5, t, damageSource = Self)`. A null `damageSource` already means the ability's source,
and it is the spelling the other "When this creature enters, it deals …" cards use. The explicit
`Self` is also not quite the same thing: the executor resolves an explicit source at resolution and
skips the damage when that fails, where the null path falls back to last-known information. The card
now writes the null default.

## Other creatures you control, until end of turn

"Whenever this creature attacks, **other creatures you control** get +1/+1 until end of turn." (Syr
Alin, Drogskol Shieldmate, Loxodon Sergeant, Syr Vondam). Tail key "other creatures you …". The
grammar read the mass pump and the mass keyword grant over a plain group, and "tap all other
creatures" over a group that leaves the source out — but not the pumps with the word "other", so the
sentence died on it. The model is the one the plain rows build with `GroupFilter.excludeSelf` set,
and that field is a fact about the iteration's relation to the source rather than about what a
member is, so it is a flag on `parameterizedGroupStep` and `groupPumpAndGrant` — the shape
`otherGroupStep` already had — not a `Filters` layer. Three rows: "get", "gain", "get … and gain".
The plain rows' reconstruct-and-compare already refused a group carrying `excludeSelf`, which is why
nothing printed the wrong sentence before.

### What it moved

Probe 28 lines / 16 whole cards corpus-wide (dropping "other"). Over the implemented population
delivered **+7** (7,810 → 7,817), compared 7,396 → 7,403. The rest of the family is a quoted granted
ability, a power-qualified group ("with power 4 or greater"), perpetual effects, and counted amounts.

### What the differential found

Two new divergences, both card bugs of the bare-tribal-noun kind earlier bands fixed: **Hamlet
Captain [ISD]** ("other Humans you control") and **Vulture, Scheming Scavenger [SPM]** ("other
Villains you control") filtered on creatures, where a bare subtype noun names permanents of that
type. Both now write `GameObjectFilter.Permanent.withSubtype(…)`; divergent back to 76.

## Return a permanent you control, chosen on resolution

"When this land enters, **return a land you control to its owner's hand**." (the ten Karoo bounce
lands, Zell Dincht, Shrieking Drake, Emancipation Angel). Tail key "a land you …". The grammar read
the targeted bounce and the cost-position "Return a land you control …:" but not the effect without
"target", which CR 115.10a says creates no target: the permanent is chosen as the ability resolves,
your own shroud or hexproof permanent is a legal choice, and nothing can become illegal and fizzle
it. One rule in `Steps`, the sibling of `Graveyard`'s "exile a card from a graveyard": gather your
permanents of the kind with `BattlefieldMatching(filter, player = You)`, choose exactly one with the
targeting UI, move it to hand — the pipeline Shrieking Drake was already written as. "You control"
is the gather's `player`, not a controller predicate on the filter.

### What it moved

Probe 22 lines / 14 whole cards corpus-wide. Over the implemented population delivered **+12**
(7,817 → 7,829), compared 7,403 → 7,415. Arid Archway shares the sentence but its second one ("If
another Desert was returned this way, surveil 1") reads the chosen card back, and stays declined.

### What the differential found

Nothing new — divergent stays at 76 — because the band's card bugs were fixed on the way in rather
than found by the gate. The ten Karoo lands and **Zell Dincht [FIN]** were written as a *targeted*
bounce, with a KDoc conceding the text has no "target" and calling it "practically equivalent". It is
not: the choice moved to when the trigger is put on the stack, and a land with shroud or hexproof
could not be chosen. All eleven now gather, choose and move. **Emancipation Angel [AVR]** already did,
but gathered `Any.youControl()` where the card prints "a permanent", so its filter is now
`Permanent` with the player on the gather, and it shows the battlefield picker like the Drake.

## Who discards: "that player", "target opponent", "each opponent" N

"Whenever ~ deals combat damage to a player, **that player discards a card**." (Blazing Specter,
Cabal Slaver, Oppression, Necrogen Mists), "**Target opponent discards two cards.**", "**Each opponent
discards two cards.**" (Unnerve). Tail keys "that player discards …", "opponent discards a …" and
"opponent discards two …". `Hand` already had `discard`'s subject-per-template shape over
`Patterns.Hand.discardCards` — "discard", "target player discards", "have target opponent discard" —
and the band is rows in it: "that player" is `PlayerRef(Player.TriggeringPlayer)` with no
requirement, the reading `Steps`' damage recipients already give the phrase; "target opponent" is the
bound slot over `Targets.opponent()`. "Each opponent discards N cards" is the count split over
`eachOpponentDiscards`, its own per-opponent recipe, and the random discard became the same
subject shape over `discardRandom`.

### The causative moved into its row

"Have target opponent discard a card" was a bare row, gated by `mayClause` from outside. Harmless
while it was the one row printing a targeted opponent's discard; the moment "target opponent
discards a card" printed the same model it would have printed every plain discard as "have …". So
the row is now the whole "you may have target opponent discard a card" over `Effects.May`, which is
`Steps`' forced-sacrifice causative one verb over, and the plain sentence prints as itself.

### What it moved

Probe 33 lines / 16 whole cards for "that player" and 38 / 9 for "target opponent". Over the
implemented population delivered **+17** (7,830 → 7,847), compared 7,416 → 7,432.

### What the differential found

Four new divergences on the first run. **Ozai's Cruelty [TLA]** was the grammar's: "~ deals 2 damage
to target player. That player discards two cards." read the second sentence as the *triggering*
player, which on a spell is nobody. After a declared target "that player" is that target — or, in
"return target permanent to its owner's hand, then that player discards", its owner — so `Steps`'
run fold now declines a line that both declares a target and names the triggering player. No
previously confirmed card moved. The other three were cards: **Headhunter** and **Silent Specter
[ONS]** made *each opponent* discard where the text makes the damaged player discard — the same in
two-player and wrong in multiplayer — and **Unnerve [USG]** discarded one card where it prints two.
All three are fixed; divergent is back to 76.

## The tutor's "put that card"

"Search your library for a card, **put that card into your hand**, then shuffle." (Demonic Tutor,
Diabolic Tutor, Planar Portal) and "…**put that card into your graveyard**, then shuffle." (Entomb,
Vile Entomber). Tail key ", put that …". `Library.search` already had a row per destination with the
anaphor as an `alternate` for the battlefield and the reveal clause; the hand had only the pronoun,
and the graveyard had no row at all. Three rows over `Patterns.Library.searchLibrary`: "put that card
into your hand" as the alternate of "put it" (Oracle prints the pronoun 372 times to 20), and the
graveyard destination in both spellings — split 7 to 6 in Oracle, so the pronoun stays canonical for
agreement with every other destination.

### What it moved

Probe 19 lines / 11 whole cards corpus-wide. Over the implemented population delivered **+7**
(7,847 → 7,854), compared 7,432 → 7,439. Gamble's "…put that card into your hand, discard a card at
random, then shuffle" is a different sentence and stays declined.

### What the differential found

Two new divergences. **Diabolic Intent [PLS]** searched for a *creature* card where it prints "a
card"; fixed. **Grim Tutor [S99]** is a standing SDK finding, and the card is the right half of it:
it chooses exactly one card where `searchLibrary` always chooses up to one. CR 701.23b lets a player
fail to find only when the search names a stated quality, so an unqualified "search for a card" must
find one if the library has one — every `searchLibrary(filter = Any)` tutor, Demonic Tutor included,
can currently fail to find. Divergent 76 → 77.

## Your second card each turn

"**Whenever you draw your second card each turn**, put a +1/+1 counter on ~." (Knights of Dol Amroth,
Erudite Wizard, Tiger-Seal, Thopter Fabricator). Tail key "you draw your …". `Triggers` already read
the ordinal *cast* trigger — `nthCastRule`, the caster baked into each row with its possessive and
`Cardinals.ordinal` as the one slot — and the draw trigger is the same shape over
`Triggers.<player>.drawsNth(n)`: three rows ("you draw your", "an opponent draws their", "a player draws
their") into `NthCardDrawnEvent`. The one difference is the payoff's cascade. A draw event binds no
object, so "it" in the effect can only be the source and the rule slots `Steps.step`, as the expend
trigger does, rather than the triggered-object cascade the cast rule needs. Lady Octopus's "your first
**or** second card" is one ability over two events and stays declined.

### What it moved

The ledger's first probe said 58 lines and **0** cards, because it substituted "you draw a card" — a
trigger the grammar does not read either. Re-probed with a prefix it does read, the family measured
30 lines / 15 whole cards over the implemented population, and delivered exactly that: **+15**
(7,854 → 7,869), compared 7,439 → 7,454. A probe whose stand-in is itself unreadable measures nothing.

### What the differential found

One new divergence, a card. **Private Eye [MKM]** targeted a *creature* Detective where it prints
"target Detective" — a bare subtype names a permanent (CR 109.2), the same finding as Diregraf
Captain's and Sygg's. Fixed; divergent back to 77.

## Entering with a counter, if

"~ enters with a +1/+1 counter on it **if you attacked this turn**." (raid, morbid, the Myojin's "if
you cast it from your hand"). Tail key "counter on it …". `Replacements` already read the bare
sentence into `EntersWithCounters(selfOnly = true)` and refused any value with a `condition`; the
conditional form is the same two rules with a trailing `{cond}` slot, so a null condition prints bare
and a non-null one trails — disjoint halves of one field. The slot is `Conditions.condition` plus two
rows whose "it" is the entering permanent ("you cast it", "you cast it from your hand"), kept out of
the shared vocabulary because the pronoun is positional: The Sibsig Ceremony's "Whenever a creature
you control enters, if you cast it" is `TriggeringEntityWasCast`. `WasKicked` (fronted by the kicker
sentence) and `WasBargained` (a cost-position tense) are refused as trailing clauses. One row joins
`Conditions` itself — "you've cast {n} or more spells this turn", `YouCastSpellsThisTurn(n)` from two
up — which every position slotting the vocabulary picks up.

### What it moved

Probe 29 lines / 16 whole cards corpus-wide by dropping the clause, which overstated: revolt ("a
permanent left the battlefield under your control"), "if you control a modified creature" and
Epochrasite's next line still decline. Over the implemented population delivered **+13** (7,869 →
7,882), compared 7,454 → 7,467; the baked ledger moved 10,948 → 10,969, with Loan Shark and Xerex
Strobe-Knight finished by the spell-count row in their own positions. Six Myojin now stop on "~ has
indestructible as long as it has a divinity counter on it.", the family's next row.

### What the differential found

One new divergence and no card bug. **Brightspear Zealot [EOE]** holds its "+2/+0 as long as" as
`GrantDynamicStats` over two fixed amounts where the grammar reads `ModifyStats` — the fixed-bonus
`GrantDynamicStats` spelling the gate has already recorded as one concept with two spellings, neither
broken. Divergent 77 → 78.

## When you control no Islands

"**When you control no Islands**, sacrifice ~." (Dandân, Pirate Ship, Sea Serpent, Vodalian Knights)
and Drop of Honey's "When there are no creatures on the battlefield, sacrifice ~." Tail key "When you
control …". A state trigger (CR 603.8) is not an event trigger and the SDK does not pretend it is:
`StateTriggeredAbility(condition, effect)` lives in `CardScript.stateTriggeredAbilities`, a list the
grammar had never filled. So the band is a new fragment slot — `CardFragment.merge`, the
differential's modelled slots and its id canonicalization, and the compiler's id re-mint all widened
together — and one template, `StateTriggers.line`, "when {condition}, {effect}" over the shared
`Conditions` and `Steps.step`. Two rows join `Conditions`: "you control no {plural}" and "there are no
{plural} on the battlefield", both the `negate` flag on `YouControl` / `AnyPlayerControls` because that
is how 55 goldens spell it against 6 `Not` wrappers. "Whenever" (Homarid's tide counters) and a
targeted payoff decline: the first has nothing in the model to choose its word, the second has no
requirement field to land in.

### What it moved

Probe 28 lines / 18 whole cards corpus-wide by replacing the whole line, which overstated because the
conditions vary (phylactery counters, the chosen player's colour). Over the implemented population
delivered **+8** (7,882 → 7,890), compared 7,467 → 7,475.

### What the differential found

Seven new readings to classify. **Goblins of the Flarg [DRK]** watched for a *creature* Dwarf where it
prints "a Dwarf"; a bare subtype names a permanent (CR 109.2), fixed. The other six, Goblins
included, are one standing SDK finding: the cards spell the sacrifice `SacrificeTarget(Self)` (58 card
sources) where the grammar reads "sacrifice ~" as `SacrificeSelfEffect` (201). They are not the same
value to the engine either — `SacrificeTargetExecutor` honours `CANT_BE_SACRIFICED`, Sigarda's
immunity and the projected controller, and `SacrificeSelfExecutor` does none of that — so the cards
were left as written rather than moved onto the weaker executor. Divergent 78 → 84.

## Whenever you draw a card

"**Whenever you draw a card**, put a +1/+1 counter on ~." (Clinquant Skymage, Ravenhill Flock,
Hoofprints of the Stag), "Whenever an opponent draws a card, you may draw two cards." (Consecrated
Sphinx) and "Whenever a player draws a card, ~ deals 1 damage to that player." (Spiteful Visions).
Tail keys "you draw a …" and "opponent draws a …". The grammar read the ordinal draw trigger and not
the every-draw one it is the sibling of: `Triggers.<player>.draws()` is `DrawEvent`, the drawer is a
row for the reason it is one in the ordinal rule, and the payoff is the same source cascade because a
draw names no object (CR 121.2). Orcish Bowmasters' "except the first one they draw in each of their
draw steps" is the event's `firstInDrawStep = EXCLUDED` scope and its own row, since only the opponent's
surface prints it. One row joins the life vocabulary — "that player loses {n} life", the drawer as
`Player.TriggeringPlayer`, as the hand-written cards spell it.

### What it moved

Probe 46 + 16 lines / 15 + 4 whole cards corpus-wide by swapping the prefix for "Whenever ~ attacks".
Over the implemented population delivered **+5** (7,890 → 7,895), compared 7,475 → 7,480. "They lose
2 life" (Sheoldred) and "~ deals 1 damage to them" (Razorkin Needlehead) still decline on the pronoun.

### What the differential found

No new divergence and no card bug. The new life row found a parser bug first: the "ends in a scoped
clause" fold (`appendClause`) lacked `merge`'s guard against "that player" beside a declared target,
so Scroll of Griselbrand's "Target opponent discards a card. If you control a Demon, that player loses
3 life." read the target as the triggering player and failed to print. The fold now refuses it, as
`merge` does. Divergent 84 → 84.

## Its controller creates

"Destroy target permanent. **Its controller creates** a 3/3 green Beast creature token." (Beast
Within, Pongify, Rapid Hybridization, Crib Swap, Get Lost, Emergency Eject). Tail key "s controller
creates …". The SDK holds the sentence as the token clause it already read with one field set —
`controller = EffectTarget.TargetController` on `CreateToken` or the predefined-token facade, which
nine hand-written cards write — so the band is an axis of `Tokens.createToken` and
`createPredefined` rather than a copy of them: a `Creator` that carries the verb ("create" / "its
controller creates") and the controller together, with the imperative's `null` keeping the existing
rows from reading a token that goes to someone else. The third-person rows join `Continuations`, the
later-clause position, and `Steps.renumbered` refuses them unless the line declared exactly one
permanent target: `TargetController` names no slot, so the pronoun guard cannot see it, and
after a player, two targets or a spell there is no one permanent whose controller it means. That last
case is An Offer You Can't Refuse, which creates the Treasures *before* countering so the spell's
controller is still on the stack to read — a different model from the printed order, left declined.

### What it moved

Probe 28 lines / 23 whole cards corpus-wide by dropping the sentence. Over the implemented population
delivered **+8** (7,895 → 7,903), compared 7,480 → 7,488.

### What the differential found

Two new divergences, both card spellings, fixed. **Bovine Intervention [OTJ]** wrote
`CreatureOrArtifact` for printed "artifact or creature", the finding the artifact/creature band fixed
on eighteen others. **Zuko's Exile [TLA]** selected its target inside a pipeline and gave the Clue to
`ControllerOfPipelineTarget` — which chose the target as the spell *resolved*, where CR 601.2c chooses
it as the spell is cast. It is now the cast-time target and `TargetController` every other card in the
family uses, with a scenario test; a gym-trainer search test that had borrowed it as its one
resolution-time targeting fixture now declares that fixture inline. Divergent 84 → 84.

## Explores and connives

"When ~ enters, **it explores**." (River Herald Scout, Cenote Scout), "Whenever ~
attacks, **it connives**." (the SNC and Marvel villains) and "Target creature you control explores."
(Enter the Unknown, Twists and Turns). Tail keys "explores." and "connives.". CR 701.44 and 701.50
are keyword actions a permanent performs, and the SDK names the actor and nothing else —
`Effects.Explore(target)`, `Effects.Connive(target)` — so the band is two rows of
`SelfSteps.retargetable`, whose subject already moves with the position ("~", the filtered trigger's
"it", the later clause's "it", enchanted creature), and two of `quantifiedPermanentSteps` for the
cast-time target as subject. Singular rows only, and connive refuses "up to one" as well:
`ConniveEffectExecutor` still draws and discards when its subject does not resolve (the CR 701.50b
last-known-information path), so an empty optional target would loot anyway.

### What it moved

Probe 23 + 23 lines / 21 + 17 whole cards corpus-wide by swapping the verb for "gets +1/+1 until
end of turn". Over the implemented population delivered **+16** (7,903 → 7,919), compared 7,488 →
7,504. Endure ("it endures 3", 8 cards) is the same subject shape over a `May` with a token
`otherwise`, left for its own band.

### What the differential found

Three new readings. **Path of Discovery [RIX]** wrote `Triggers.another` for printed "a creature you
control" — the card is an enchantment, so the "other" exclusion was a word the text never printed;
fixed to `Triggers.a`. **Prowler, Clawed Thief [SPM]** watched for a *creature* Villain where it
prints "another Villain"; a bare subtype names a permanent (CR 109.2), fixed to the
`Permanent.withSubtype` Flying Octobot already uses. **Unstable Experiment [SPM]** was a parser bug:
its "up to one target creature you control connives" is gated on the target existing because of the
executor behaviour above, and the grammar read it as a bare connive — the optional connive rows were
withdrawn. Divergent 84 → 84.

## The exploit payoff

"When ~ exploits a creature, each opponent sacrifices a creature of their choice." Tail key "~
exploits a …". CR 702.110b says a creature exploits a creature when its exploit ability's controller
sacrifices one as that ability resolves, and `CardBuilder.exploit` takes the rule at its word: the
payoff is the *reflexive* half of the one enters trigger exploit lowers to, not a trigger of its own.
So the printed "Exploit" line stays the bare keyword `keywordLine` already read, and the payoff line
carries the whole lowered ability — `Grammar.exploitPayoffLine`, soulshift's shape, calling the DSL
method inside a throwaway `card { }` and matching by rebuilding from the reflexive half. A card with
exploit and no payoff (Skull Skaab) still holds an ability no line prints, and the lowered-keyword
guard keeps setting it aside. The payoff's targets are the reflexive trigger's, chosen after the
sacrifice, so the differential learned `reflexiveTargetRequirements` as a slot owner — the cards name
the slot `t0`, the grammar `target`.

The probe (→ "When ~ enters") said 20 lines and 14 whole cards corpus-wide, and the verdict ledger
moved by exactly 14 (11,079 → 11,093) — ten of them unimplemented cards, mostly Dragons of Tarkir, now
Assay-ready. Over the hand-written corpus the band delivered **4 whole cards (7,919 →
7,923)** — Graf Reaver, Repository Skaab, Rot-Tide Gargantua and Stitched Assistant. The
other five exploit payoffs decline on their payload: "draws two cards and loses 2 life", "exiles a
card from their hand", a counter over spells *and* abilities, the owner's top-or-bottom choice, and
a gain-control run.

### What the differential found

All four newly compared cards agree with their goldens; compared 7,504 → 7,508, divergent 84 → 84.

## Its controller loses life

"Destroy target creature. **Its controller loses 2 life.**" (Bitter Downfall, Despoil, Death Bomb,
Inevitable Defeat). Tail key "s controller loses …". The second third-person recipient after "its
controller creates": `lifeChanges`' loss row over `EffectTarget.TargetController`, built by the same
`countedStepPair` so "…loses life equal to …" comes with it. It is offered only in the later-clause
position `targetLifeByProperty` already occupies, and `Steps.renumbered`'s existing guard — exactly
one permanent target on the line — is what keeps "Counter target spell. Its controller loses 3 life."
(Undermine, Punish Ignorance) declined: a spell's controller is a different value the cards spell
differently.

### What it moved

Probe 26 lines / 17 whole cards corpus-wide by rewriting the subject to "You lose". Over the
implemented population delivered **+4** (7,923 → 7,927), compared 7,508 → 7,512. The rest of the
implemented family is triggered ("Whenever enchanted land becomes tapped, its controller loses 2
life" — Ragged Veins), names a spell, or declines elsewhere on the card.

### What the differential found

Three new divergences, all card spellings, all fixed. **Death Bomb [PLS]** *gained* 2 life for the
destroyed creature — `GainLife(2, t)` where the text says its controller loses it. **Despoil [PCY]**
aimed `LoseLife` at the land itself, a permanent rather than a player, so nobody lost life. Both now
write `TargetController` and have their first scenario tests. **Inevitable Defeat [TDM]** ran the
life change before the exile on the stated belief that `TargetController` cannot read a permanent
that has left the battlefield; the zone-transition service has since stashed a last-known snapshot
the resolver reads, so it now takes the printed order and its existing test still passes. Divergent
84 → 84.

## Granted ward

"Enchanted creature gets +3/+3 and **has ward {2}**." (Crystal Carapace, Chains of Custody), "…has
trample and ward {1}." (Super Strength, Lavaspur Boots), "Other Frogs you control **have ward {1}**."
(Long River Lurker, Shelob). Tail key "ward {§}.". Ward is a parameterized keyword, so
`Keywords.keyword` could not name it — and its KDoc said the line declined because the SDK had
nowhere to hold the cost, which stopped being true when `GrantWard(cost, filter)` landed. That is the
tapped-entry band's lesson again: a write-off that names a missing dependency has an expiry date.
The band is `Keywords.wardedRun` — `keywordRun`'s three list sizes with ward as the last member,
where every granted ward in the corpus prints it — slotted into the four grant sentences that
already carried a keyword run: the attachment, the attachment with a pump, and the two `lordStatic`
shapes. Each denotes the pump if printed, one `GrantKeyword` per plain keyword, then the
`GrantWard`, and rebuilds that list to compare, so ward first or a ward under a different group
refuses to print. Only the mana cost: the em-dash costs print quoted when granted ("have
"Ward—Pay 2 life.""), a different shape. The effect-side run ("gains ward {2} until end of turn")
stays declined; nothing grants ward as an effect.

### What it moved

Probe 26 lines / 12 whole cards corpus-wide by swapping "ward {N}" for "flying". Over the
implemented population delivered **+7** (7,934 → 7,941), compared 7,517 → 7,524. Paladin's Arms
("has ward {1}, and is a Knight"), Hardlight Containment ("Enchanted permanent"), Flowering of the
White Tree (the "Legendary creatures" noun) and the conditional forms (Combat Research, Thorin,
Yuna) decline elsewhere.

### What the differential found

One new divergence, a card spelling, fixed. **Dwarven Mattock [HOB]** targeted a Dwarf *creature*
for "attach it to target Dwarf you control"; a bare subtype names a permanent (CR 109.2), so it now
writes `TargetFilter.PermanentYouControl.withSubtype` and has its first scenario test. Divergent 84
→ 84.

## This spell was kicked

"Return target nonland permanent to its owner's hand. **If this spell was kicked**, draw a card."
(Into the Roil, Whoosh!, Blink of an Eye, Dismantling Blow, Tolarian Geyser). Tail key "this spell
was …". The condition is `WasKicked`, which `Conditions` already read as the permanents' "if it was
kicked" — and Oracle splits the two spellings exactly by position: 110 lines on instants and
sorceries say "this spell", 98 on permanents say "it". One model, two surfaces, chosen by where the
sentence stands, so it is neither an `alternate` (which would print the pronoun on every spell) nor
a second row (two printers for one model). It is the anaphors' shape: `Conditions.kicked(subject)`
instantiated as `condition` and `spellCondition`, and `Steps.Cascade` taking its condition
vocabulary as a parameter, so the spell line slots a fifth cascade, `Steps.spellStep`, that differs
from the source cascade in that one row. Cinderclasm, the one spell still printing "if it was
kicked" about itself, declines.

### What it moved

Probe 108 lines / 12 whole cards corpus-wide by rewriting the subject to "it". Over the implemented
population delivered **+4** (7,941 → 7,945), compared 7,524 → 7,528; the bake moved 11,119 → 11,129.
The rest of the family prints "…instead" (Burst Lightning's `If(…, then, otherwise)`), splits the
spell into the SDK's `kickerEffect` branch (Goblin Barrage, Fight with Fire), or declines on the
payload ("they get +1/+1").

### What the differential found

One new divergence, and it was the reading that was wrong. Probe ("If this spell was kicked, target
player discards two cards") read as `Effects.If(WasKicked)` over an ordinary target — chosen on
every cast — where CR 702.33g says a target in the kicked part of a spell is chosen only if it was
kicked. The SDK spells that with `kickerTarget` / `kickerEffect`, which no rule builds yet, so the
spell cascade now **declines** a kicked consequence that declares a target; a permanent's "if it was
kicked" keeps them, being an intervening-if whose trigger never reaches the stack to choose. The card
was wrong too, in a different way: an optional target under the gate, so a kicked Probe could be
cast with nobody to discard. It now uses the kicker branch, as its comment claimed the SDK could not,
and has its first scenario test. Divergent 84 → 84.

## Conditional statics

"**During your turn**, ~ has first strike.", "~ gets +0/+3 **as long as it's untapped**.", "**As long as
enchanted creature is red**, it gets +1/+1 and has haste." Assay read "as long as" for the source with a
pump or a keyword, and "during your turn" not at all. The SDK wraps a whole static in
`ConditionalStaticAbility`, so the family (`ConditionalStatics`) is the same shape: one `Predicate` per
affected group, one sentence per subject, one condition slot.

- **The pronoun follows the condition.** After "as long as enchanted creature is …", "it" is the host and
  the statics land on the attachment; after a condition about the source, "it" is the source.
- **One printed order per subject.** The source and the attached creature print the condition last; a
  group prints it first. The other order is an `alternate`.
- **"During your turn" is `IsYourTurn`**, and "as long as it's your turn" is its second spelling.
- **A soulbond pair is a group, not a condition.** `Scope.SoulbondPair` is empty while the source is
  unpaired, so nothing is wrapped (CR 702.95).
- **A spell-cost change stays with the cost family.** The SDK refuses one inside a
  `ConditionalStaticAbility`; it has its own gate.

The condition rows (cards in hand, city's blessing, monarch, devotion, life totals, "you control
another …" and others) went into `Conditions`, so intervening-ifs and activation restrictions read them
too.

### What it moved

Whole cards 11,343 → 11,613, with none lost. The gate also found a rule that was not fail-closed:
`Statics.lordStatic` never compared the group's scope, so a soulbond pair printed as "Permanents have …".

### What the differential found

Four card bugs, fixed. **Dwynen's Elite**, **Apothecary Geist** and **Nessian Hornbeetle** counted
themselves as "another", and **Reclusive Wight** asked for a land where it prints "another nonland
permanent". Twenty more cards moved to the spelling the grammar builds.

What stays divergent is two SDK spellings of one meaning, or a different line of the card:

- "Equipped creature is …" as `EquippedCreature` where the grammar builds the host condition Auras use
  (Champion's Helm, Hero's Heirloom, Butcher's Cleaver, Sharpened Pitchfork, Gimli's Axe).
- One `CompositeStaticAbility` under the condition where the grammar wraps each half (Thieves' Guild
  Enforcer, Grand Ball Guest, Tuinvale Guide, Nimana Skitter-Sneak).
- "Artifact or creature" as `CreatureOrArtifact`, the two types in the other order (Akki War Paint, Gift
  of Wrath, Twisted Embrace).
- "Is modified" on the group filter instead of in the condition (Orochi Merge-Keeper).
- Another line of the card: Kefnet the Mindful's land return and Null Group Biological Assets' rummage.

## The differential gate

`just assay-differential` diffs Assay's reading of a card against the `CardDefinition` a human wrote
from the same text. The touchstone proves a parse is *reversible*; this is the gate that asks whether
it is *right*, and it runs on an asset the incumbent pipeline structurally could not have — the
committed card goldens under `mtg-sets/src/test/resources/snapshots/cards/`, decoded through
`mtg-sdk`'s own `CardLoader`. Reading them is a file read, so the SDK-only dependency rule holds.

**Scoping is fail-closed.** A card is compared only where Assay reads *every* line of it. Comparing a
partially-read card would count a keyword Assay never saw as agreement, so everything else lands in a
named population bucket instead and the denominator stays visible.

```
  Hand-written cards                 9619
    compared                         3412
    not yet covered by the grammar   5524
    script slot not modelled yet     125
    lines do not fold into one card   57
    multi-face (out of scope)        302
    Oracle text differs from golden  199
    golden would not decode            0

  Confirmed — models agree           3397   995.6‰ (99.6%)
  DIVERGENT — read every one           15
```

**Thirteen of the fifteen are one finding, on purpose.** They are the spell-cost band's
`FixedIf…`-against-`OnlyIf` split — seven goldens plus their relatives, diverging because the grammar
emits the gate where the corpus writes both spellings; see [that band](#the-spell-cost-band) for why
the gate is the reading with reach. The fourteenth is Ghoulish Procession's decayed token, an engine
gap the [batch-trigger band](#the-batch-trigger-band) records; the fifteenth is Rakish Scoundrel's
`EventPattern.AnyOf`, the two-spellings-of-one-join finding the
[entry band](#the-entry-band) deliberately did not fold. Nothing else is open: the modal band
took the count off zero with eight of its own and every one turned out to be a **card** bug, all
eight fixed in the same change — as were the four the batch-trigger band's rider exposed.

Zero was never the property. The count goes up every time the grammar reaches a slot nobody had
compared before, and that rise is the gate earning its keep rather than a regression — what matters
is that every divergence is read and classified as parser bug, card bug or fold.

**The last time the count was at zero, the card that had taken it off zero was a card bug.** The Bloomburrow
band's one standing divergence was the already-open `ManaColorSet.Specific` finding, recurring on
Spider Manifestation exactly as the note below predicted it would: "{T}: Add {R} or {G}." written as
one `AddManaOfChoiceEffect` where 165 cards write two abilities. What the finding's own note says
justifies `Specific` is a *rider* the two-ability form cannot express correctly — and Spider
Manifestation's mana line has no rider at all. It was the first of the thirteen to become comparable
and the one that did not belong in the group; it is now two abilities, with the scenario test that
asserts the observable half (activating adds the colour straight into the pool, with no colour
decision to make). The finding itself stands, unchanged and still not folded: the other twelve keep
their riders, and the grammar still never emits `Specific`.

The count was at zero after the sweep and the two findings after it; the spell-cast band took it to
four and three of those were fixed in that band, which is the gate behaving the way it is supposed to
— zero is a checkpoint, not a property. The sweep itself took the count from 122 to 1: every
divergence the gate had
accumulated was read, classified as parser bug / card bug / fold, and acted on. The one it left
standing was Lavaborn Muse, closed by the CR 603.4 split below. What the sweep found, by kind:

- **A bug in the gate itself, and a flaky one.** `AbilityId.generate()` is a global counter and
  `encodeDefaults` is false, so kotlinx re-evaluates the default to decide whether to emit an `id` —
  meaning a golden holding `ability_2` is omitted from the JSON exactly when the counter next returns
  `ability_2`. Two encodes of the same card differed, and the comparison was over the serialized
  *string*, so Blasting Station reported as divergent on some runs and confirmed on others.
  `Differential.sortKeys` compares objects as objects and closes the whole class.
- **22 hand-written cards that were wrong**, all but three of them unreviewed mtgish drafts, and all
  of them wrong in the way this gate is built to see — a clause dropped inside a filter. Fiery
  Cannonade hit every creature rather than every non-Pirate; Eyeblight Massacre every creature rather
  than every non-Elf; Magnetic Flux pumped artifacts *or* creatures rather than artifact creatures;
  Kangee's block trigger pumped every flier rather than every *blocking* flier; Joust Through gained
  3 life where the card says 1; Visara never stopped regeneration at all. Seven more read "sacrifice
  it unless you pay {G}{G}" as `PayCost.OwnManaCost` — the card's *printed* cost, which for the two
  lands among them is `{0}`, i.e. a sacrifice that never happens.
- **Four parser bugs**, each of the reversible-but-wrong class the touchstone cannot see: an
  intervening-if left duplicated in the effect as well as lifted into `interveningIf`; Chromatic
  Sphere read as an instant-speed ability because the mana effect sat under a composite (CR 605.1a
  says "could add mana", not "does nothing else"); a two-pass reading of "creatures you control get
  +3/+3 **and** gain trample"; and two sentences printed in a spelling the corpus never uses.
- **One SDK finding acted on, one filed.** Acted on: `manaAbility = true` now derives
  `timing = TimingRule.ManaAbility` in `CardBuilder`, so the two spellings of one fact can no longer
  drift (24 cards carried only one, and the AI's `ExpiringGrantWindow` branches on `timing`).
- **One engine bug, and the only finding so far whose fix was in neither a card nor a rule: the
  engine never performed CR 603.4's second intervening-if check.** Beastbond Outcaster drew its card
  even when the 4-power creature was killed in response, and nine cards had hand-written a redundant
  resolution-time gate to compensate — a second condition the printed line does not spell, which is
  what made Lavaborn Muse a *divergence* here. See
  [Lavaborn Muse, and the CR 603.4 split](#lavaborn-muse-and-the-cr-6034-split).

The sweep's last pass closed three more, one per kind — a card bug, a scope bug and the third
anaphor — and each is worth reading for its shape rather than its card:

- **Two card bugs, `TriggerBinding.OTHER` for text that says "an artifact you control"** (Donatello,
  Way with Machines and Mm'menon, Uthros Exile). `OTHER` claims a self-exclusion the text does not
  make, and neither card is an artifact, so nothing observable changes *today* — which is exactly the
  reason it survived review, and exactly what "they happen to agree today is not a reason" rules out
  as a fold. The reading only becomes observable if the creature is ever made an artifact.
- **Kalastria Highborn — the gate's scope stopped at the first clause.** "You may pay {B}. If you do,
  target player loses 2 life **and** you gain 2 life." read as `Composite[Gated{LoseLife}, GainLife]`,
  i.e. you gained the life even when you declined to pay. The outer clause-sequence rule took the
  " and " join before the gate could. The fix is structural rather than an alternation reorder: the
  pay-gates are **no longer members of `simpleClause`/`laterClause`**, so nothing can be joined after
  one, and their consequence slots a clause *run* that owns the rest of the sentence. That is one
  reading, not a preferred one — and it is what Oracle templating means, as Extort's own reminder
  text shows ("you may pay {W/B}. If you do, each opponent loses 1 life **and** you gain that much
  life"). The run shape is now `Steps.clauseRun`, shared by the line and the consequence.
- **Tattered Ratter — the third anaphor, and the reversible-but-wrong class again.** "Whenever a Rat
  you control becomes blocked, **it** gets +2/+0" pumped the *Ratter*: `Primitives.self` and
  `SelfSteps.anaphoric` both built `EffectTarget.Self`, and the wrong reading round-tripped
  byte-perfectly. A blanket remap inside `filteredTriggerRule` would have broken "Whenever a creature
  dies, **~** gets +1/+1", because after parsing the two spellings are the same model — the
  distinction only exists at parse time. So the vocabulary is written once as
  `SelfSteps.retargetable` and *instantiated per position*: the source cascade reads both spellings as
  the source, and the filtered-trigger cascade reads the **name** as the source and the **pronoun** as
  `EffectTarget.TriggeringEntity`. Disjoint surfaces, disjoint models, nothing for the printer to
  choose. `Steps.Cascade` is the shape both instances share, so `Steps.step` is not duplicated — only
  the dozen combinators above the atoms are built twice, and every leaf is shared. 545 filtered-trigger
  lines in the corpus spell "it" in that position; the gate's round-trips rose by 4 and its
  alternate-spelling count fell by the same 4, which is the pronoun becoming canonical for its own
  model.

### Zombie Master, and the 103 cards behind it

The last card bug the sweep closed was the longest-standing one, and it is the clearest example of
what this gate is *for*. `Filters.bareSubtype` read a bare tribal noun ("Zombies") as a **creature**
filter. A bare creature-type noun actually names every *permanent* with the subtype — the adjectival
"Zombie creatures" is what narrows it — and Zombie Master proves the distinction is deliberate rather
than stylistic by printing both spellings on one card, with the ability its bare-noun line grants
spelled "Regenerate this **permanent**".

Flipping the one `build` took the differential from 2 divergences to **104**, which is why it had
been reverted twice before: 103 hand-written cards spelled the bare noun as a creature filter, and
for almost all of them the two select the same permanents. That is precisely why it survived review —
an error that is unobservable on the cards that carry it is invisible to everything except a
differential.

It landed as a card migration *first*, then the grammar line, with the differential as the check at
every step: 104 → 26 → 4 → 1. The residue at each stage was the interesting part, because the cards
that did not fall to the mechanical edit were the ones spelling the filter some other way — and
three of those turned out to be **gaps in the SDK's own vocabulary**, with no way to write the
bare-noun reading at all:

| Added | For the printed form |
|---|---|
| `DynamicAmounts.permanentsWithSubtype` | "the number of **Slivers** on the battlefield" |
| `Conditions.ControlPermanentOfType` | "if you control a **Rabbit**" |
| `TargetFilter.PermanentInYourGraveyard` | "target **Zombie card** from your graveyard" |

Each sits beside its creature-scoped twin, and the reference doc now carries the table that says
which to reach for. A reading the SDK could not express is the finding this module exists to
produce; that it took a card migration to surface three of them is the argument for running the
migration rather than filing the divergence.

Twelve cards needed per-occurrence care rather than a blanket edit, and Kavu Monarch is the one to
know: "Kavu **creatures** have trample" and "whenever another **Kavu** enters" are two filters in one
card, and only the second moves. A replace-all would have round-tripped byte-perfectly and been
wrong — the same class the gate exists to catch, reintroduced by the fix for it.

### Lavaborn Muse, and the CR 603.4 split

The last one to fall was the one the gate had been *waiting* on, and it is the only divergence so far
whose fix was in the engine rather than in a card or in a rule. Lavaborn Muse carried its
intervening-if twice — once as the trigger's condition and once as a `Effects.If` around the
effect — because the engine checked the condition only at trigger detection, so a card that wanted CR
603.4's second check had to hand-write it. That second copy is a condition the printed line does not
spell, which is what made it a divergence rather than only a rules bug, and the grammar was right
both times: Phage the Untouchable, which carried *only* the condition, was reported for the mirror
reason.

The engine fix split the overloaded field into `interveningIf` (CR 603.4 — checked when the trigger
would fire and again on resolution) and `triggerRestriction` (CR 603.2 — checked only when it fires,
which is what "Whenever this creature attacks *while* you control a Dinosaur" means, and what Burning
Sun Cavalry and Seasoned Warrenguard have scenario tests asserting). Re-read against the printed text
rather than against the field, the corpus's 510 sites are **377 intervening-"if" / 44 "while" / 89
other trigger-time restriction**, and the Comprehensive Rules overruled the first reading five times
— Offspring, Soulbond, Suspend, Impending and Gift all print an "if" that looked like a mechanic gate
(CR 702.175a, 702.95a, 702.62a, 702.176a, 702.174b), while max speed is "*as long as*" (702.178a) and
is therefore the opposite.

With the second check in the engine, all nine compensating gates are deleted — Lavaborn Muse,
Farsight Mask, Bloodhall Priest ×2, Asylum Visitor, Heir of the Wilds, Convalescent Care, Oversold
Cemetery and Edgar Markov — and the two models agree. `Triggers.abilityFor` writes `interveningIf`
and never `triggerRestriction`, so a "while" card declines rather than printing an "if" sentence that
means something else.

**The differential was at zero here, and the spell-cast band moved it off — exactly as this
paragraph predicted.** Four divergences over 46 newly-compared cards, three of them fixed on the spot
(one parser bug, two card bugs) and the fourth — Spider Manifestation, under the standing
`ManaColorSet.Specific` finding — read afterwards and fixed as a third card bug, since that card's
mana line carries none of the riders the finding says the type earns its place on. Zero is a
checkpoint, not a destination: it means every card the grammar reads whole agrees with its golden on
the day it is measured, and the next band of rules is expected to move it off again.

The divergence count is not meant to stay at zero — it rises every time the grammar reaches a new
class of card, and each rise is the gate earning its keep. The five it opened with, the eight the
first band of spell rules produced, and the six the land band produced are all fixed or classified
below. The aura band is the first new card class that added **none**: the 40 auras it brought into
the population all agreed, and a by-hand sweep of every golden printing one of those three sentences
found no disagreement either. That is a fact about the cards rather than about the gate — an aura in
this band is two lines with nothing to drop, where the bugs the gate has found were all a clause
lost *inside* a filter on a longer sentence.

The **Portal band** took the compared population from 930 cards to 1,636 and the divergence count
from 6 to 30, which is the ratio the gate is supposed to have: six new cards read for every one that
disagrees. All thirty are classified below and they fall into six families, four of which are the
already-open "two SDK spellings of one thing" findings. Two are new bugs in hand-written cards, and
one was a bug in the parser that only this gate could have caught.

Five separate things have to hold before a card is compared, and each has its own bucket. Every one
of them was added after the gate was caught claiming a check nobody had performed:

| Guard | Why |
|---|---|
| Assay reads every **line** | A keyword whose line declined would look like agreement. |
| The text is the **same text** | A golden carries the wording it was authored from; if that is not what Scryfall serves, Assay is reading one card and diffing another. Compared normalized, so inconsistently-included reminder text is not a difference. |
| The definition uses only **modelled slots** | A keyword the SDK lowers to a triggered ability at authoring time leaves content the grammar cannot produce. Confirming it would claim a check nobody performed. |
| The lines **fold into one card** | A `CardScript` has one `spellEffect`; a card printing two effect paragraphs means a sequence the grammar has no rule for. Neither keeping the first nor concatenating them is honest, so it is counted. |
| The card has no **unread abilities** | A keyword the SDK lowers at authoring time puts an ability in the script that no text line prints — prowess, provoke, training and mobilize become triggers; cycling, equip, morph and level up become activated abilities. A card carrying more of either than Assay read is carrying content nobody printed. One-directional: *Assay* having more would mean the grammar invented an ability, and that must diverge loudly. |

A divergence never fails the build — it is a finding to classify as **parser bug**, **card bug**, or
**fold**. Only an undecodable golden exits non-zero. The fold list lives in `gate/Differential.kt`
and is reviewed rather than grown silently: every entry is a divergence the gate stops reporting, so
each one has to say why it is not a difference.

The **Legions band** took the compared population from 1,636 cards to 2,387 and the divergence count
from 30 to 122 — about nineteen new cards read for every one that disagrees, which is the ratio the
gate is supposed to have. All 122 fall into eleven families, and every family is classified below;
seven of them are the already-open "two SDK spellings of one thing" findings recurring in new
sentence shapes, three are new inconsistencies of the same kind, and one is a bug in a hand-written
card.

The band also found the gate lying to itself for the **fifth** time, and the first time in the
*other* direction: it reported six Sliver lords as divergent over an `AbilityId`. Ability ids are
canonicalized by position, but only in a card's top-level ability lists — and a `GrantTriggeredAbility`
carries a whole ability *inside* a static, one level further in. The gate was comparing a counter.
Found the way all five were, by running it on a card class it had never reached.

### What the gate has found

- **A card bug of the Meteor Golem class, from the Legions band.** **Flamewave Invoker** prints
  "{7}{R}: Flamewave Invoker deals 5 damage to **target player or planeswalker**" and declares a
  plain `TargetPlayer`, so the ability cannot be pointed at a planeswalker at all. Its own
  `oracleText` carries the clause it does not implement, which is the same signature every card bug
  this gate has found has had. Not fixed here — a card fix wants its own change and the scenario test
  that asserts the negative — but it is the highest-value thing in the band's output.
- **Legions' remaining 121 divergences, by family.** Each is a spelling difference the SDK permits in
  two ways, and the grammar emits one of them per the module's rule:
  - **A created token's art (19 cards).** `CreateTokenEffect` carries an `imageUri` no printed word
    determines; a rule that invented one would be inventing a URL. The text round-trips perfectly and
    the field is simply not in it.
  - **Mana-ability-ness (17).** The already-open finding, recurring: cards that set `isManaAbility`
    and leave `timing` at its `InstantSpeed` default. The band widened the *derivation* to match CR
    605.1a — "Add one mana of any color" and "Add three mana in any combination of {R} and/or {G}"
    are mana abilities as much as "Add {G}" is, and reading only the two symbol effects had made
    Blood Celebrant, Goblin Clearcutter and Wirewood Channeler instant-speed abilities that use the
    stack. Chromatic Sphere remains, because its mana step is inside a composite.
  - **"You may" on a triggered ability (~10).** `optional = true` versus a `Effects.May` wrapping the
    effect. *Since resolved by removing the flag from the SDK — see the closed finding below.*
  - **A mass effect written as a pipeline (~19).** `ForEachInGroup` versus a `Patterns.Group` recipe
    for the same sweep, and the already-documented `DealDamage(n, PlayerRef(Each))` versus
    `ForEachPlayer` split for "each creature and each player".
  - **A tribal noun's card type (~11).** "a Zombie card" is `Any.withSubtype(Zombie)` on Corpse
    Harvester and `Creature.withSubtype(Zombie)` in the grammar, which reads the bare noun as a
    creature — right in "target Sliver" and stricter than the text in "a Zombie card". The same split
    shows on the group sweeps whose filter omits `IsCreature`.
  - **`TargetCreatureOrPlaneswalker` versus the general filtered target (3).** The standing finding
    below, recurring in three new sentence shapes, still not folded and for the same reason.
  - **A `Gate.MayPay` cost's atom (6), a `GrantDynamicStats` holding a fixed bonus (3), a
    `descriptionOverride` (several), an explicit `fromZone` on a move that does not need one (2), and
    `ForceSacrificeEffect` versus `SacrificeEffect` for a bare "sacrifice a permanent" (1).** Each is
    one concept with two spellings and neither is broken; the grammar emits the one whose model says
    what the sentence says.
  - **Phage the Untouchable, on its own.** The band taught `Triggers` to read an intervening-if the
    way CR 603.4 defines it — a condition printed between the event and the effect is checked twice.
    At the time the engine checked it only once, so a card that wanted both checks had to carry the
    condition *and* a `Effects.If`, and Phage carried only the condition. The CR 603.4 split
    settled it in the grammar's favour: `interveningIf` is now both checks, the compensating gates
    are deleted, and Phage was never wrong — the engine was.
- **Two more bugs of the Meteor Golem class, from the Portal band.** **Recollect** prints "Return
  target card from **your** graveyard to your hand" and filters on `TargetFilter.CardInGraveyard`,
  which is *any* graveyard — so it can be pointed at an opponent's. **Eternal Witness** is the same
  card text inside an enters trigger and has the same filter. Elven Cache and Déjà Vu, the other two
  cards printing that sentence, both scope it with `ownedByYou()`, which is what makes these two a
  bug rather than a spelling. Both are generated renders that dropped a word, and both carry the
  clause they do not implement in their own `oracleText`. Fixed, each with the scenario test that
  asserts the *negative* — a card in an opponent's graveyard is not a legal target — which is the
  half that fails without the fix.

  A grep for the same filter found a third of the class the gate could not have: **Revive** prints
  "Return target **green** card from **your** graveyard to your hand" and filters on the unowned,
  uncoloured `CardInGraveyard`, so it ignores both words. It is not fixed here because the grammar
  declines its line — no rule reads a colour on a card noun — so the differential never compared it,
  and a fix wants the rule first so the gate can confirm it.
- **A parser bug of the reversible-but-wrong class — found, and fixed.** "Untap target creature. It
  gets +2/+4 until end of turn." read "it" as the *source* rather than as the target the first clause
  chose, because the same four words mean the source in "Whenever this creature attacks, it gets
  +2/+0". The line round-tripped byte-perfectly the whole time and meant a different creature, which
  is exactly what the touchstone structurally cannot see. The fix is the split between
  `SelfSteps.anaphoric` and `Continuations`: an anaphor resolves to the most recently mentioned
  object, so once a clause has introduced a target the pronoun is that target, and the two
  vocabularies are reachable from disjoint positions so no text has both readings. It affected
  Inspirit and Gerrard's Command.
- **"Deals N damage to each creature and each player" has two SDK spellings, and eight cards use the
  minority one.** `DealDamage(n, PlayerRef(Player.Each))` and
  `ForEachPlayerEffect(Player.Each, [DealDamage(n, Controller)])` are equivalent for a fixed amount —
  the second rebinds a controller the sentence does not need. Earthquake and Hurricane write the
  first and are confirmed; Fire Tempest, Howling Gale, Volcanic Spray, Magma Giant, Devastate,
  Hammerfist Giant, Rain of Embers and Steam Blast write the second and diverge. The grammar emits
  one, per the rule that two SDK spellings get one rule and a finding. Nothing is broken; it is one
  `Effects` helper away from the corpus having a single spelling.
- **A nested plain `CompositeEffect` is the same sequence as its flattening — folded, narrowly.**
  Cruel Tutor nests `Patterns.Library.searchLibrary` inside its outer composite and Bitter Revelation
  splices the same recipe's steps into a flat one, for the same printed sentence; Angelic Blessing's
  "gets +2/+2 and gains flying" is a two-element composite alone and three flat elements once a
  "Scry 1." follows it. A composite with `stopOnError` false and no description override is an
  ordered run and nothing more, so the two are one value written two ways. The fold splices only that
  shape and never reorders, so `[a, [c, b]]` still disagrees with `[a, b, c]`.
- **A bug in a hand-written card — the outcome this whole thing is for.** Meteor Golem's printed text
  is "destroy target nonland permanent **an opponent controls**"; its definition filtered on
  `TargetFilter.NonlandPermanent`, so the golem could be pointed at its own controller's board and
  the engine offered those permanents as legal targets. A generated render that dropped a clause,
  committed and unnoticed. Fixed with a scenario test asserting the negative — a permanent you
  control is **not** in `legalTargets` — which is the half that fails without the fix.
  This is also the answer to "why not just diff the printed text": nothing about the card *looked*
  wrong, and its own `oracleText` field carried the clause it did not implement.
- **Two more of exactly that class, from the land band's first run.** Opening `activatedAbilities`
  took the compared population from 653 cards to 890 and immediately found both:
  **Voltaic Construct** prints "{2}: Untap target **artifact creature**" and filtered on
  `TargetFilter.CreatureOrArtifact` — an `Or` where the text is a conjunction, so it untapped any
  creature *or* any artifact, a strictly larger set than the card allows. **Dwarven Miner** prints
  "{2}{R}, {T}: Destroy target **nonbasic** land" and filtered on `TargetFilter.Land`, so it destroyed
  basic lands. Both are generated renders that dropped a clause, both were committed with their own
  `oracleText` carrying the clause they did not implement, and both are fixed with a scenario test
  asserting the *negative* — the permanent the text excludes is not in `legalTargets` — which is the
  half that fails without the fix. Three such bugs in three new card classes is the pattern the gate
  predicted: a divergence appears the first time the grammar reads a class, not later.
- **A parser bug of exactly the class this gate exists for — fixed.** Assay read "protection from
  black and from red" as one `Protection(Colors([BLACK, RED]))`; the cards spell it as two
  `Protection(Color)` abilities. **The cards were right** — CR 702.16g: *"'Protection from [quality A]
  and from [quality B]' … behaves as two separate protection abilities."* The reading round-tripped
  perfectly and meant the wrong thing, so the touchstone could never have caught it. It affected
  Paladin en-Vec, Sabertooth Nishoba and Akroma, Angel of Wrath. The fix is `Keywords.qualityRun`: a
  rule that denotes *several* abilities from one phrase, which is why a keyword line now parses as a
  list of **groups**. It generalized while it was at it — the join is over any quality, not just
  colours, and CR 702.11f gives hexproof the same shape, so "protection from Demons and from
  Dragons", the Oxford-comma three-way, and "hexproof from white and from black" all read now.
  `ProtectionScope.Colors` is consequently a scope the grammar never emits.
- **A second SDK spelling that could not have worked — deleted.** `KeywordAbility.Flanking` (a
  `data object`) and `Simple(Keyword.FLANKING)` both existed and were not equal; the cards used the
  second and the grammar emitted the first. The engine reads flanking off the *projected keyword
  set* (`TriggerAbilityResolver` synthesizes the trigger for anything with `Keyword.FLANKING`), and
  the object overrode no `keyword`, so it never reached `CardDefinition.keywords` — a card authored
  with it would have printed "Flanking" and done nothing. No card used it. It is gone from `mtg-sdk`.
- **Two implementations of Affinity in the corpus.** Frogmite spells it `KeywordAbility.Affinity`;
  Qumulox, Memory Guardian and the five Darksteel golems hand-roll the same text as a
  `ModifySpellCost` static ability. Both work — this is an inconsistency, not a bug — but it is the
  same "one concept, two spellings" family, and it is why those cards sit in the
  `script slot not modelled yet` bucket rather than being compared.
- **The gate lying to itself, for the third time.** The slot-name normalization — which exists
  because the string linking a requirement to the effect reading it is arbitrary — was a textual
  replacement over the serialized script, and the grammar's slot is called `target`, which is *also*
  the name of a field on every targeted effect. So `"target":{…}` was rewritten to `"slot_0":{…}` on
  Assay's side and left alone on any card that had named its slot something else, and six cards
  reported as divergent over a difference that was in neither model. It now walks the JSON tree and
  rewrites only `id` / `name` *values*. Every one of the three has been the gate finding a way it
  could have lied; none was found by reading the code.
- **The gate lying to itself, for the fourth time — the slot fold was scoped to the wrong thing.**
  The positional-reference fold below numbers a script's target slots so `ContextTarget(0)` and a
  named requirement compare equal, and it numbered them *card-wide*, starting at the root. But a
  `ContextTarget`'s index counts within its own **owner** — a `CardScript`, a `TriggeredAbility` and
  an `ActivatedAbility` each declare their own requirements — and a card-wide counter that never
  descended into an ability simply stopped. It agreed with every card for as long as the grammar
  produced only top-level requirements; Trench Wurm, whose whole script is one activated ability with
  a positional target, is what a card looks like when it stops agreeing. Numbering is now per owner.
  The pattern holds: each of the four was found by *running* the gate on a new card class.
- **A positional target reference and a named one — folded, with the SDK's own words for it.**
  Murderous Compulsion and Ureni's Rebuff refer to their target as `ContextTarget(0)` against an
  unnamed requirement; Assay always mints a name. The SDK documents `BoundVariable` as "safer and
  more self-documenting than `ContextTarget(index)`" — the same link written by name instead of by
  position — so the comparison now normalizes both to the requirement's *position*, and what it
  compares is which requirement an effect reads. `ContextTarget(1)` still diverges from anything
  reading slot 0.
- **Open, and not folded: `TargetCreatureOrPlaneswalker` versus the general filtered target.** Hero's
  Downfall spells "target creature or planeswalker" as a dedicated requirement type; 29 other card
  sites spell it as `TargetObject(CreatureOrPlaneswalker)`, and 219 cards in the corpus print the
  phrase. Both are fully wired, down *parallel* code paths — `TargetFinder` hand-rolls the
  hexproof / shroud / can't-be-targeted checks separately for each. That parallel implementation is
  the reason this is not folded: the two agreeing today is an accident of two code paths, not a
  stated equivalence, and folding would stop the gate from noticing if they drift. Unifying them is
  an SDK cleanup with 17 card sites behind it. The damage rules added a second instance — Sear —
  which is what a standing finding is supposed to do: it recurs, in a new sentence shape, unchanged.
- **Open: "you" has two spellings, and asymmetric facade defaults are why.** Nightdrinker Moroii
  writes "you lose 3 life" as `EffectTarget.PlayerRef(Player.You)`; 116 other sites write it as
  `EffectTarget.Controller`, against 20 for the `PlayerRef` form, and the grammar emits the majority.
  Both resolve to `context.controllerId` in the *same* `when` in `TargetResolutionUtils`, so nothing
  is broken — but they are **not** interchangeable in general: the entity resolver in the same file
  handles `Controller` and falls through to `null` for `PlayerRef(You)`. That asymmetry is why this
  is not folded; a fold here would have to be scoped to player-directed effects to be true.
  The mechanism that produced the split is worth naming: `Effects.GainLife` defaults its target to
  `Controller` while `Effects.LoseLife` defaults to `PlayerRef(Player.TargetOpponent)`, so an author
  writing "you gain" takes the default and one writing "you lose" must override — and reaches for the
  shape the signature showed them.
- **Still open: `ProtectionScope.Colors` is one of those spellings.** CR 702.16g defines the joined
  text as two abilities, which is how all but one card in the corpus writes it — Ureni, the Song
  Unending uses `Colors`. The scope is engine-supported (`CardEntityFactory`, `PlayerProtectionRules`)
  so nothing is broken; it is one card and one type away from the corpus having a single spelling.
- **Closed, by deleting the field: a trigger's "you may" said itself twice.** `TriggeredAbility`
  carried an `optional: Boolean` beside its effect, and 106 cards used it where 214 wrapped the
  effect in a `Effects.May` — one sentence, two SDK spellings, bridged here by a `liftTriggerConsent`
  fold. The fold's own justification was the argument for removing the flag: it cited
  `TriggerProcessor.putOnStack` *building* `GatedEffect(Gate.MayDecide, then, otherwise)` from the
  flag on every game, which is a lowering, not an equivalence someone asserted. So the flag went and
  the gate is the model; `optional = true` survives only as a DSL shorthand that lowers in `build()`.
  Both halves of `Triggers.abilityFor`/`scriptFor` lost their lowering, `Granted` lost the same three
  lines, and the fold was deleted. The divergence count did not move, which is what proves the fold
  was folding nothing but the spelling. Two further conflations came out with it, both engine-side:
  a targeted "you may" used to carry its consent by forcing every target slot's minimum to zero
  (so "target creature" silently became "up to one", against CR 603.3d), and the single-legal-player
  target auto-select had to be disabled for optional abilities to stop that consent being skipped.
- **Open: a mana ability says so twice, and 24 abilities say it once.** `ActivatedAbility` carries
  `isManaAbility: Boolean` *and* `timing: TimingRule.ManaAbility`, and `TimingRule.ManaAbility`'s own
  KDoc claims the rules meaning — "does NOT go on the stack (Rule 605.3a)", "can be activated during
  mana payment even without priority" — that the engine actually implements off `isManaAbility`
  everywhere. 620 hand-written mana abilities set both; 24 set only `isManaAbility`, because
  `activatedAbility { manaAbility = true }` sets that flag and leaves `timing` at its `InstantSpeed`
  default. The grammar derives both from CR 605.1a and emits the majority, so Bog Initiate, Wirewood
  Elf and Elvish Aberration diverge. Nothing is broken — every engine read is on `isManaAbility`, and
  the one site that tests `timing == InstantSpeed` (the AI's `ExpiringGrantWindow`) returns early on
  `isManaAbility` first — but this is **not folded**, because the two fields agreeing is a property
  of how cards happen to be authored rather than a stated equivalence, and an ability with
  `timing = ManaAbility` and `isManaAbility = false` would print as a mana ability and use the stack.
  Folding would stop the gate noticing that.
- **Open: "enchanted creature", "enchanted land" and "equipped creature" are one model.**
  `GroupFilter.attachedCreature()` is `GameObjectFilter.Permanent` scoped to `AttachedTo` — it says
  *the thing this is attached to* and nothing about that thing being a creature, or about the
  attachment being an Aura. So all three printed forms denote the identical value, and registering
  more than one rule for it would be genuine ambiguity: several printed forms, one model, nothing
  for the printer to choose. The grammar spells exactly one, the noun nearly every card uses, and
  the others decline. This is not an SDK gap — the model is right, and which word a card prints is a
  function of its *type line*, the same class of printed-shape information as the self-reference
  noun ("this creature" vs "this Equipment") that `Normalizer` already records and restores. When
  the equipment forms are read, they belong in that pass and not as a second rule.
- **`mtg-sdk` has no `Statics` facade.** `dsl` publishes `Effects`, `Triggers`, `Costs` and
  `Conditions`; static abilities have nothing, and hand-written cards construct them directly
  (`staticAbility { ability = ModifyStats(1, 2) }`). The constructor is the curated surface here, so
  `Statics` builds through it — the same situation `Replacements` is in with `EntersTapped`. Two
  facades missing for the two ability kinds that never got one is a small, consistent SDK finding.
  Related, and worth knowing before reading a golden: **two SDK types share
  `@SerialName("ModifyStats")`** — the `StaticAbility` and `ModifyStatsEffect`, the effect behind
  "Target creature gets +3/+3 until end of turn." Different polymorphic hierarchies, so nothing
  clashes, but one card's JSON can show both under one type name.
- **Open: `ManaColorSet.Specific` is a second spelling of a dual land's line.** 165 cards write
  "{T}: Add {B} or {G}." as two `AddManaEffect` abilities sharing a cost, and a much smaller group —
  13 when this was written, 16 goldens today — write it as one
  `AddManaOfChoiceEffect(ManaColorSet.Specific(...))`. Unlike the other entries in this list the
  split has a *reason*: every card in the smaller group carries a rider the two-ability form cannot
  express correctly — "Activate only once each turn" on two abilities permits two activations — so
  the type earns its place. The grammar emits the majority and never emits `Specific`, and none of
  the smaller group is compared today because each one's rider declines anyway.

  **The divergence it threw off is also its membership test.** Spider Manifestation was in the
  smaller group with a bare "{T}: Add {R} or {G}." and no rider on it at all — so its line parsed, so
  the card was compared, so it diverged, and the finding's own reason for the type is what says it
  belonged in the majority. It is now two abilities. Generalized: **a card in the smaller group whose
  mana line *reads* is a card in the wrong group**, because a rider is exactly what makes the line
  decline. That test costs nothing to run — it is the differential, unchanged — and it is why the
  finding is worth leaving open rather than folding.

And the gate paid for itself before its first report: writing it surfaced that "Plains"
de-pluralized to `Subtype("Plain")` — the "Elves" → `Elve` failure, live on the basic land types,
round-tripping perfectly the whole time. `Primitives.pluralSubtype` now ranks candidate readings
against the SDK's own type lists instead of guessing. Running it then surfaced the join and
slot-completeness holes above, each of which was the gate finding a way it could have lied.

## The compiler and the custom-card sandbox

`assay compile` takes a reading the whole way: Scryfall JSON in, a `CardDefinition` out.

```bash
just assay compile "Serra Angel"       # a corpus card
just assay compile --file card.json    # a card that has no Scryfall entry at all
```

The Scenario Builder is where that becomes useful. Its **Custom cards** panel (dev endpoints only)
takes a pasted card object, shows what Assay read — each printed line with its verdict, the
canonical spelling where the author wrote a legal variant, and the caret on the token a decline died
on — and then lets you put the compiled card into any zone and *play* it. The question Assay was
built to answer becomes something you can hold: **is this card expressible in Argentum's vocabulary,
and what exactly does it say?**

Four constraints keep this from being the card loader this module refuses to be, and all four are in
code rather than in a convention:

- **Dev-gated.** `AssayCardService` reads `game.dev-endpoints.enabled`, and the player-facing
  `/api/scenarios` is gated by the same service rather than by a second check.
- **Session-scoped.** The compiled card goes into a `CardRegistry` overlay for that one scenario —
  never the live corpus, never a deck, never another game. Drop the source and the name stops
  resolving, which the tests pin.
- **Whole cards only.** A card any of whose lines Assay cannot read is *refused*, with the line that
  stopped it. Nothing here can produce a card missing an ability, which would look right on the
  board and test green.
- **The corpus is still hand-written.** Ground truth stays a `cardDef` with a passing scenario test.
  Nothing loads `mtg-sets` through this, and the module's own dependency is still `:mtg-sdk` alone.

Two things the compiler does that the grammar deliberately does not. It reads the **header** —
mana cost, type line, power/toughness, loyalty, defense — which is not Oracle text and which no rule
touches; a `*` power declines rather than becoming 0, because mapping a characteristic-defining
ability into the stat slot is grammar work nobody has done. And it **re-mints ability ids**: the
grammar mints one fixed constant per family (no printed word determines an id, and the differential
normalizes by position), but a played card is dispatched on those ids, so two abilities sharing one
would activate the wrong ability.

At today's fineness — the "cards fully covered" line in `just assay-report`, well under a fifth of
the corpus — pasting a *random* real card more often declines than compiles. That is the tool working: the decline names the missing capability, and it
is the same ranked backlog `assay-report` produces. A custom card written in canonical templating
inside a covered family compiles, and one that does not is usually a card to reword.

## The explorer

`just assay-explore` serves the whole module in a browser: the fineness numbers, the ranked
declines with the cards behind each one, every card's reading beside its printed text, the wired
grammar, the differential, and a box for text that was never printed.

**It runs against the grammar on this classpath, not a snapshot of it.** That is the difference
between this and the [mtgish model explorer](https://github.com/i5jb/mtgish) it is modelled on: that
page had to precompute its data and ship the parser as WebAssembly, because the parser was Go in
another repository and the page could not call it. Assay is ours and already linked, so a rule you
just edited is one restart away from being re-measured, and a custom card runs the identical
[`Touchstone`] path a corpus card runs — normalization, self-reference abstraction, reminder
stripping and the invertibility check included — instead of an approximation of it.
`com.sun.net.httpserver` is in the JDK, so the SDK-only dependency rule is untouched.

Three things it shows that no CLI report does:

- **Which cards are behind a decline family**, and how many of those already have a hand-written
  golden. `assay report` ranks the families; clicking one is the backlog it names, split into the
  grammar gaps (answer already written, differential confirms it the moment it parses) and the
  possible SDK gaps.
- **All three rankings side by side.** Keying declines by the token a line *died on* answers "what is
  the grammar missing"; by the **sentence shape** — the line with numbers and mana symbols collapsed
  — answers "which whole sentence needs a rule"; and by the **parse's tail** — the text from the
  decline's own offset on, cut to three words — answers "what construct would let these lines get
  further", which is the one that decides work. They disagree sharply, and the page says why.
  `assay report --rank <token|shape|tail>` prints the same three tables.
- **Whether writing a family would actually finish its cards.** The sole-blocked count says which
  cards a band *reaches*; the probe on a family's page substitutes a known-good prefix for the
  family's own span, re-parses every declined line of every card behind it on the live grammar, and
  says how many whole cards come into coverage. Landfall reads 189 cards blocked and 104
  sole-blocked, and the probe says **48**. That gap is why every band picked without this step has
  been overstated.

The corpus sweep (~5s) runs in the background at startup, so the live parser and the rule tree are
usable before the numbers land; the differential runs on first request and is then cached, because
it decodes 8,874 goldens and most sessions never open it.

**Rule usage numbers are exact rather than indicative.** The kernel records no parse provenance — a
reading is a value, and the rule that produced it is gone by the time the gate sees it. But the
*print* side is deterministic: `oneOf` prints through the first canonical alternative that can
express the value, so "which rule printed this" has one answer, and it is the same walk the round
trip depends on. A rule showing no usage printed nothing in 34,882 cards.

### The explorer inside the app

`game-server` mounts the same page and the same handlers under `/api/assay/explorer`, so the web
client's **Set Completion** view offers it as a tab beside the coverage grid. That is one `<iframe>`
and no second implementation: `explore/ExploreApi.kt` holds every route's behaviour and both servers
— `assay explore`'s loopback [`ExploreServer`] and the Spring controller — are reduced to moving
bytes. A React port of these views would have been free to drift from the gates it displays, which is
the thing "a view, never a second source of truth" exists to prevent.

Unlike the custom-card sandbox next door, the tab is **not** gated. It is a read over public card
text — no state a request can mutate, no game, no account, no corpus write — so the thing to weigh is
resources, not exposure, and the sweep is already lazy: `ExploreApi` is built and its sweep started
on the *first request*, so a server nobody opens it on fetches nothing. Where `~/.cache/scryfall`
does not exist, that first sweep downloads the bulk; where it cannot, the page stays up with its
live parser and rule tree and reports the failure. The differential needs `mtg-sets` test resources
and so answers "no goldens found" off a bootJar — one page degraded, the rest intact.

### What the engine AI reads

Inside the app, each card page also has an **AI reading** panel: what the engine AI's static card
readers (target polarity, card intent, combat reach, end-of-turn timing, the escalate picker)
understand of each of the card's abilities — the corpus audit of
[`docs/ai/reading-audit.md`](../docs/ai/reading-audit.md), placed. Each spell, triggered and
activated ability is a row marked read (✓) or with gaps (✕); each finding names its reader, the
target slot or the step of the effect it is about, a plain-English reason ("target 1: can't tell if
this helps or hurts"), and the SDK effect type for a developer. A chip beside the card's title sums
it up ("AI reads 3/4 abilities") and jumps to the panel. The card list gains an AI column and an
**AI gaps** filter.

Which definition is read: the engine's own (the live registry), else the hand-written golden, else —
for a card nobody has implemented — Assay's whole-card [`CardCompiler`] output, labelled a
**preview** of what the AI would understand if the card were written the way Assay reads it.

This module cannot compute any of that: the readers live in `:ai`, which depends on the engine, and
`:oracle-assay` depends on the SDK alone. So `explore/AiReading.kt` declares an
`AiReadingProvider` interface and the views the page renders, `ExploreApi` takes one optionally, and
`game-server` passes its implementation (`AiReadingService`) when it mounts the explorer. Standalone
`just assay-explore` passes none, and the panel says the AI reading needs the game server.

Beside it, **How the AI rates it** draws the numbers the AI puts on the card, from the same provider
(`AiReadingProvider.rate`, answered by `AiCardRating` in `:ai`):

- **Draft & deckbuilding** — the 0–5 limited pick rating on a gauge banded by the scorer's cutoffs,
  where it came from (17Lands, a pick table, or the effect heuristic — called out as "No draft rating"
  when nothing rates the card), the draft scorer's starting number per set the card is in, and the
  heuristic as a waterfall: base, each keyword, each ability, rarity and curve.
- **In play** — the evaluator's board value on an empty battlefield, on a scale ticked with familiar
  cards, broken into stats and keywords (a creature) or the prior rung that priced it (any other
  permanent), and the intent tags the AI's timing and targeting policies read.

`just ai-card "<name>|<name>"` prints both panels' answers in the terminal.

## The verdict ledger

`just assay-bake` writes `game-server/src/main/resources/coverage/assay-verdicts.json`: one sorted
line per card, saying whether [`CardCompiler`] reads it **whole** and, if not, the decline that
stopped it and the printed line that decline points at. 6,979 of 34,882 cards, at the time of
writing.

It has two readers, and the second one is why the format is what it is.

**The Set Completion view** joins it per card, which turns the *missing* half of that page into a
ranked backlog: a card nobody has authored that Assay already reads end to end needs no new grammar
and no new SDK vocabulary, so it is the cheapest work on the board. The page badges those cards,
filters to them, counts them per set, and can sort every set by how many it has. Baked rather than
computed because the production server has no Scryfall cache — the same reason, and the same answer,
as the coverage denominator in `scripts/gen-set-totals`.

**`git diff`** reads it as the regression check this module has been missing. At corpus size a change
can move thousands of verdicts and "round-trips went up" hides the twelve cards that went *down*.
One card per line, sorted by name, means a re-bake's diff *is* the list of cards whose reading
changed — so re-bless it deliberately, in its own commit, the way the card goldens are. It is
therefore not wired into the build: a stale ledger degrades into an out-of-date badge, while an
auto-regenerated one would erase the only signal that made it worth committing.

It answers with [`CardCompiler`] rather than with line verdicts because "could be implemented using
Assay" is that object's exact question. A card whose every line round-trips can still fail on a `*`
power, a second face, or `CardValidator`, and a badge reading "ready" for a card that cannot be
produced would be worse than no badge.

> Baking it for the first time found a bug the gates could not see: `CardCompiler` **threw** on a
> card with a negative printed power (`CreatureStats` requires a non-negative base and enforces it
> with `require`), so Spinal Parasite and the Un-set creatures crashed the compiler instead of
> declining. Nothing had previously handed it all 34,882 cards; the Scenario Builder's paste box
> would have answered a 500. Negative P/T is now a `HEADER` decline naming the value — an SDK finding
> reported the way every other one is — and constructing the definition is guarded, so any *other*
> model invariant becomes an `INVALID_CARD` decline rather than an exception out of a bulk run.

## Adding a rule

1. Write it in `grammar/`, bidirectionally, through an SDK companion factory.
2. `just assay parse "<a card that uses it>"` — check the verdict, not just that it parses.
3. `just assay-gate` — the number that matters is that `MISMATCH` and `AMBIGUOUS` stay 0.
4. Add the surface form to `KeywordGrammarTest`'s round-trip list.

Three traps the kernel cannot catch for you:

- **A `match` half that quietly matches nothing** still compiles and still parses; it shows up on
  the corpus as a print mismatch far from its cause. The `every keyword rule can print what it
  parses` test exists for this.
- **Reversible but wrong.** "Elves" de-pluralizes to `Elve` and round-trips perfectly while meaning
  nothing. The touchstone structurally cannot catch that class — run `just assay-differential`, which
  is the general answer and has already caught two of these.
- **Templates are mid-sentence, and a line has more than one sentence in it.** Write `"draw a card."`
  and `"add {mana}."`, never `"Draw a card."` — `syntax/SentenceCase.kt` decapitalizes the line's
  first word *and* the clause after each ability cost's `": "`, then recapitalizes both on the way
  out. That is what lets `{T}: Add {G}.` be `Costs.cost` plus an unmodified `Steps` rule instead of a
  second, capitalized copy of the effect vocabulary.
