# Assay grammar lessons

The worked examples behind the one-line rules in [`../AGENTS.md`](../AGENTS.md). Search for the band or
rule you need rather than reading this whole. "This file" in the text below means that `AGENTS.md`,
which these sections were moved out of.

## Generalizing: what each band taught

The **Legions band** is the second, and it is worth reading for the shape of a *hard* set: 145 of 145
cards, every one a creature, and nine families rather than nine rules — the subtype layer, the cost
atom run, the lord statics, grants in both their printed shapes, the counted-variable vocabulary, the
morph payoffs, amplify, the multi-ability trigger line, and the sequence fix that lets a target be
introduced by a clause other than the first. Two of those changed something outside `grammar/`, and
both are worth knowing before touching a leaf: a subtype is a *proper noun* standing where
`SentenceCase` has already lowercased it, and the fix belongs to the leaf and is gated on the SDK's
own type list — an ungated one reads "**Other** creatures you control get +0/+1." as a tribe called
*Other*, byte-perfect and wrong, which the differential caught and the README records.

A set is also worth reading **twice**. Bloomburrow's second pass cost rows in six existing families
and no machinery at all, and it moved the set 69 → 83 cards while moving the corpus 8,364 → 8,516 —
eleven times as far, because two of its rows ("each opponent loses N life", "~ deals N damage to each
opponent") are printed on five Bloomburrow cards and six hundred others. That ratio is the argument
for a second pass: the first pass takes a set's machinery and the second takes its *vocabulary*, and
vocabulary is what the rest of the corpus shares. The pass also produced the module's clearest case
of a construct that is not a line rule: gift's printed line means `KeywordAbility.Gift` plus a
derived enters trigger on a permanent and a modal fold inside the spell's own resolution on an
instant, and nothing but the **type line** separates them — which the line grammar does not have and
should not get. Both halves were written, the differential reported two instants being read whole as
cards the validator would reject, and both were reverted. A construct whose meaning depends on the
face rather than the line is a finding to report, not a rule to widen.

The **Bloomburrow band** is the third, and it is the shape of a set picked *because it is already
implemented*: every card in it has a golden, so every declined line is a grammar gap whose answer is
written and whose fix the differential confirms on the same run. That is where it paid — four pieces
of machinery moved 594 cards corpus-wide and surfaced sixteen bugs in the *corpus*, one of them in an
`mtg-sdk` trigger facade that 29 cards share. Two of the four went outside `grammar/` again, and the
reason is the one this file keeps stating: an ability word has no rules meaning (CR 207.2c), so it is
printed shape and belongs to `normalize/`, exactly where the attachment noun went. The other lesson
is subtractive — the keyword *run* deleted two rules while covering more, because the count belonged
in the slot and not in the rule, and a family with a `pairForm` boolean in it is a family with an
axis it has not named yet.

The **spell-cost band** is the one to read for a family whose axes are the SDK type's own fields.
`ModifySpellCost(target, modification, gating)` has three, the printed sentence has three variable
parts, and the grammar is their product — one subject slot shared by every clause, so the second
subject ("Creature spells you cast cost {1} less to cast.", 148 cards) was one row rather than a
parallel set. Three of its lessons generalize. **Read the SDK's duplicates before choosing a
canonical, and choose by reach**: `CostReductionSource`'s five `FixedIf…` cases restate
`CostGating.OnlyIf`, the corpus writes both 21 times each, and the gate wins because its slot is the
whole of `Conditions` while the `FixedIf…` cases can never become six. **A position can need its own
instantiation of `Filters`**: a spell is not a permanent, so a bare subtype in spell position is
`Any.withSubtype` and a `StatePredicate` is refused outright — the guard that made Dream Chisel
decline instead of round-tripping a different value. And **widening a condition vocabulary exposes
the sentences above it**: the new `Conditions` rows made Leonin Vanguard readable, and the
differential immediately showed `conditionalClause` scoping its condition over only the first clause
of a run — which inside a trigger silently dropped the CR 603.4 intervening-if, because `Triggers`
lifts only a *top-level* gate. The fix was the pay-gates' own shape: a clause run for the
consequence, and the rule made sentence-terminal — plus a named position, `runEndingInScopedClause`,
for the twelve lines that *end* in such a clause ("Counter target spell. If you control a blue
creature, draw a card, then discard a card."). Widening the full-stop join instead was tried and was
wrong, and the ambiguity gate said so in one run: the scope simply leaked one join further along.

The **counting band** is the second worked example of that same lesson, and it adds two of its own.
`DynamicAmount` is the SDK's one language for "a number the game works out", and `Amounts` was
holding a three-row `count` plus seventeen bespoke clauses each restating one verb over one count —
so the fix was the cost band's fix: a layered vocabulary, and every sentence a lift of it. Its first
new lesson is about **where a line's meaning is allowed to land**. A characteristic-defining ability
(CR 604.3) is not an ability the engine executes; it is the value behind the printed `*`, and the SDK
puts it in `CardDefinition.creatureStats`. So `CardFragment` grew a slot outside the script, one
field per characteristic — two fields rather than one `CreatureStats` because Yavimaya Kavu prints
the halves on separate lines — and `CardCompiler` is where the header's star and the text's
definition meet, fail-closed in both directions and with the star's *offset* compared as a number
rather than as a string (`1+*` in Oracle is `*+1` in the model). If a line's meaning has nowhere to
go in `CardScript`, the answer is a fragment slot and a note here, never an approximation into the
nearest ability list.

Its second lesson is about **printing conventions the model does decide**. A damage sentence puts its
"equal to …" clause before or after the recipient, 152 printed lines to 195, and neither is a
minority to decline — but two rules that can each print one model is printing left to alternation
order. The corpus draws the split on the *shape of the amount* (a property read off an object leads,
a tally trails), which is a fact about the model, so the two orders take disjoint halves of
`DynamicAmount` and the minority order for each half is an `alternate`. The mirror case is why life
gain is **not** in the band: "for each" already spells that model 131 times to 23, so adding the
clause there would have been the second printer, and an `alternate` would have left graveyard counts
parseable and unprintable. When two spellings collide, check which rule can print the *whole* domain
before deciding which is canonical.

The **top-of-library band** is the third instance of that same "read the SDK's factoring back"
lesson, and it is the one to copy when the recipe you need already exists and the grammar is calling
it wrong. `Patterns.Library` publishes these sentences as functions whose **parameters are exactly
the words that vary** — `keepDestination`, `restDestination`, `restOrder`, `count`, `filter` — and
[`Library`](../src/main/kotlin/com/wingedsheep/assay/grammar/Library.kt) was calling them with every
parameter frozen, one whole-sentence rule per printed card. So "…and the rest on the bottom of your
library in any order" was a rule nobody had written rather than a *word* nobody had slotted. Before
adding a rule beside an existing one, check whether the two differ only in an argument the facade
already takes; if they do, the rule is a slot, not a sibling.

Three of its lessons transfer. **Put the noun inside the count**: "the top card" and "the top four
cards" are one slot because the phrase carries its own grammatical number, so no sentence above it
can get the agreement wrong — the alternative is the singular/plural split repeated in every
sentence, and one of them eventually getting it backwards. **Check agreement, don't spell it**: the
impulse anaphor ("that card" / "those cards") is decided by a count the sentence already carries, so
the rule's `build` returns null on a mismatch rather than taking two rows per duration; a second
place that decides the number is a second place to get it wrong. And **the canonical word order can
be decided by a field other than the one the counting band found**: every impulse duration is printed
both fronted and trailing, and which is the majority *flips with the duration* — "this turn" trails
115:40, `UntilEndOfNextTurn` fronts 59:16. A duration slot in one template would print the minority
spelling for two of three, so each duration takes its own pair of rows.

The **conditional-tapped-entry band** is the same lesson one step further out, and the step is worth
naming: *a rule this file wrote off as impossible can become possible without anyone editing it.*
`Replacements`' own KDoc said the check lands decline because "an `unlessCondition` is an arbitrary
`Condition`, and the grammar has no condition vocabulary yet" — true when written, and false from
the moment the spell-cost band built `Conditions`. So the whole band was one template with a slot in
it. **When a family's KDoc names a missing dependency as its reason for declining, that reason has an
expiry date; re-read the write-offs after every band that builds a vocabulary.**

Two of its findings transfer. **An elided verb is a clause boundary, and the article is what marks
it**: "a Mount or Vehicle" is one noun phrase and one filter, "a Plains or an Island" is two noun
phrases and a disjunction of *conditions* — and the hand-written cards drew the line in the same
place before the grammar did, which is what let both rules be canonical instead of one being an
`alternate`. And **a word that qualifies a count belongs to the count**: "two or fewer **other**
lands" is `AggregateBattlefield.excludeSelf`, not a filter predicate and emphatically not "total ≤
three" — twenty goldens had written the arithmetic, which is equal to the sentence only while the
source itself matches the filter, and all twenty moved in the same change. The facades that
migration earned (`Conditions.YouControlOtherAtLeast` / `…AtMost`) are the one kind of `mtg-sdk`
change this module may make on its own: naming an existing composition so the cards and the rule are
one definition, never adding a capability.

Its third finding is about the meta-tests. A row reading "it's your turn" was written into
`Conditions` and rejected by `SpellCostsTest`'s `every rule prints what it parses` — because
`SpellCosts.leadingGate` prints that same `IsYourTurn` as the fronted "During your turn, …" clause,
and says so in its KDoc. **A family meta-test catches cross-family collisions, not only dead `match`
halves**, and it catches them where the corpus gates cannot: two texts collapsing to one model is a
*printing* failure the touchstone only sees if some card happens to print the losing form. Adding a
row to a shared vocabulary is a change to every position that slots it — grep the value before you
write it.

The **prevention band** is the top-of-library lesson on an `Effect` rather than on a `Patterns`
recipe, and it adds three things worth carrying forward. First, **a family whose axes are one type's
fields still has to decide where each axis lives, and `null` is what forces the decision**:
`PreventDamageEffect.amount` is nullable and "prevent **all** damage" is that null, so it cannot be a
slot — a `build` returning null means the surface denotes nothing — and the quantifier became three
instantiations of the shape over disjoint halves of `DynamicAmount` instead. Ask of every axis
whether its value space contains an absence before reaching for a slot.

Second, **read the redundancy number after generalizing a family, not just the coverage number.**
`Combat` had held "prevent all damage that would be dealt to you this turn by attacking creatures" as
a whole sentence; the new source layer read the same text into the same model, and the report's
redundant-readings count went 0 → 2 in the run that added +75 cards. Nothing else would have said so
— the touchstone is happy, the differential is happy, and a second rule for one model is precisely
the configuration that becomes a hard `AMBIGUOUS` the moment either rule's model shifts. A band that
makes a sentence composable should assume the sentence was already spelled somewhere.

Third, **a whole-line probe is exact only when the construct behind the line is uniform.** The
spell-cost band's rule was that the probe is honest when the family owns the line, and this family
does — and it still overstated 101 → 75, because a family that is one SDK type's *product* has
members the type cannot reach. Forty of the corpus's prevention lines carry no duration and are a
different type entirely (`ReplacementEffect.PreventDamage` over an `EventPattern`, a vocabulary
nobody has built); the rest name a noncombat scope, a recipient set of players, or divided damage.
That last group is also this band's write-off with an expiry date, in the sense the tapped-entry band
records: the day some band builds `EventPattern`, `Prevention`'s KDoc is what says the prevention
statics are sitting there waiting for it.

The **batch-trigger band** — CR 603.2c's "one or more" — adds three, and the first is about *where a
rider lives*. "This ability triggers only once each turn." is `TriggeredAbility.oncePerTurn`: a field
on the ability, part of no event, so **one wrapper rule reaches every trigger sentence the grammar
can read** where a row per family would have been thirty rows. It also had to be written before the
family it was written for could land, because the fail-closed reconstruction each trigger family
performs compares the whole model — a capped ability *refused to print*, so every card carrying the
rider declined however ordinary its trigger. Ask of any rider whether it belongs to the sentence or
to the model the sentence builds; the second kind is one rule, and it is usually overdue.

Its corollary is about the meta-tests. `TriggersTest` asserted that an ability carrying `oncePerTurn`
refuses to print, and that assertion became *false* — correctly — the moment the rider was spelled.
**A fail-closed test names a field no rule spells, so it is expected to move every time a band spells
one**; the witness went to `triggersOnce`. A fail-closed test that never moves is one whose property
has quietly stopped being checked.

Second, **a position can change what an absent field means.** `Filters.pluralSubject` is a third
instantiation of the noun cascade beside `filter` and `spellQuality`, and its reason is sharper than
the spell-cost band's: every batched `EventPattern` folds a null `controllerPredicate` to "you
control", so the bare plural does not mean "any controller" there. Slotting `Filters.plural` would
have printed "creatures you control" out of `ControlledByYou` — a second spelling of what the event
already says — so the controller clause is a word in each trigger's own surface, one row per scope,
and the vocabulary stops one layer below the field. Crossed with each family's "other" flag that is a
six-row product per family rather than six rules. Before slotting an existing vocabulary, ask what
its *default* denotes in the new position.

Third, the probe's sharpest result so far, and it names the *next* band rather than this one.
`one or more …` led the tail ranking by every column — 355 cards, 140 sole, 359 lines — and the probe
put it at 89 lines and **35 whole cards**. Sub-family by sub-family the split was the whole story:
26 of 68 combat-damage payoffs read, against **6 of 48** for attacks and **2 of 24** for enters,
because a batch names a *set* and Oracle addresses it as "that many", "them", "those creatures". The
grammar has no vocabulary for a captured collection, and 261 of the family's lines are still waiting
on one. **When a probe's sub-families disagree by an order of magnitude, the number is telling you
where the real band is** — here it is the collection, not any of the trigger prefixes. The **fronted
duration** band below found the same shape one row down the same ranking, which is why the two are
worth reading together: a family that is a *position* measures its payload, not itself.

The **fronted duration** is the first band whose product is a *measurement*, and it is the one to
read before picking anything off the top of the tail ranking. "Until end of turn, …" was the second
row — 265 cards blocked, 189 sole-blocked — and moving the duration to the back of its own 266
declined lines finishes **five**. The rest decline again on the payload: 54 animate a permanent, 42
grant a quoted ability, 32 set base power and toughness, 14 pump by a count. So the honest reading is
that **a family which is a clause position measures its payload rather than itself** — the ranking
counts the cards whose *first* unreadable clause is this one, and for an opening clause that is every
card whose sentence the grammar cannot read at all. The band still ships, because the position is
what every one of those four families lands in the day it is written; what it must not do is claim
the 265.

Three things transfer. **The probe was exact for once, and the reason generalizes**: every previous
band substituted a stand-in prefix and overstated (234 → 183, 101 → 75), while this one performed the
family's own transformation — moving a word — so there was no gap between the measurement and the
rule to be wrong in. When a family's construct can be *applied* rather than approximated, the probe
stops being a prediction. Second, **a second spelling of one rule is not a second rule**: the fronted
form needs the identical `build` and `match`, so the kernel grew `PhraseBuilder.alsoSpelled` — an
extra surface template on the same rule, sharing its closures, alternate by construction — and
`Durations` owns the derivation. Copying a rule to move one word is how a grammar acquires two halves
that agree until someone edits one. Third, **the derivation belongs to the family and the capability
to the kernel**: `alsoSpelled` knows nothing about durations, which is what keeps it usable by the
next family that finds one model with two word orders, and what keeps Oracle vocabulary out of
`syntax/`.

The **entry band** — "When ~ enters …" and "As ~ enters, …" — is the one to read when the SDK offers
*two* spellings of one sentence. Its trigger half found `pairedTriggerRule` already written for
"attacks or blocks" and needed only the list, so the list was counted in the corpus rather than
designed: five joins are printed, and a cross product of the ten self-events would have been
forty-five rules for them. Its replacement half is `EntersWithChoice`, a type whose own KDoc calls it
"a single parameterized type" and which the grammar was calling with every parameter frozen — the
cost band's lesson a fourth time. Two things transfer. **Split the axes by how Oracle spells them**:
the kind of choice is a *noun phrase*, so it is a rule parameter and each is a row, while who chooses
is *one word position*, so it is a slot the whole noun list shares; getting that backwards is either
eight copies of a rule or a slot with nothing to put in it. And **two SDK spellings of one sentence
is a divergence to classify, never a fold and never a second reading**: `EventPattern.AnyOf` is one
ability watching both events, and three cards use it where sixty write two abilities, so the grammar
prints the majority and the gate reports the rest. A `match` that accepted both would be `AMBIGUOUS`
by construction; a fold entry would be the gate agreeing with itself.

The **step-trigger band** — "At the beginning of each opponent's end step, …" — is the frozen-facade
lesson a fifth time, and it is the one to read for *where a derivation lives*. The SDK's
`Triggers.<player>.beginningOf(step)` says in its own KDoc to "reach for this factory for any other
combination", and the grammar was calling the thirteen constants that call it with all three
arguments fixed. Three things transfer.

**A derivation the SDK publishes is the spelling; the family only chooses the membership.** Every
word the whose-turn layer needs — "your", "each player's", "each opponent's", "the chosen player's",
"enchanted player's" — is `Player.possessive`, which exists precisely so zone and step descriptions
do not each restate it, so the rule takes the `Player` and asks. A table copied into `grammar/` would
have agreed exactly until someone added a `Player`. But `possessive` is *total*, and "target player's
upkeep" is a sentence no card writes — so the members are an explicit list and only the spelling is
borrowed. Borrowing a total derivation without bounding its domain is how a rule acquires the ability
to print English that does not exist.

**Which spelling is canonical can be decided by the argument, not by the family.** `Player.Each` is
printed both bare and possessive, and the majority flips with the *step*: "each upkeep" 100:83, "each
end step" 98:23, and 0:13 for the draw step, where only "each player's draw step" is ever printed. One
template with the step slotted would print the minority form for a third of the family, so it is one
rule per step with its own `alsoSpelled` list — the same shape `TopOfLibrary`'s impulse durations
take, and the second time this exact question has come up. Check the majority *per value of the other
axis* before making an axis a slot.

**And the third band in a row to confirm it: a family at the front of its line measures its payload.**
This one was the tail ranking's third row (197 cards, 106 sole-blocked) and finished **3**. The probe
said 17 lines before it was written, which is the number to have believed. What the band is actually
worth is that its 200 lines are now keyed on what blocks them rather than on their opening clause, and
the ranking names three successors — "sacrifice ~." as a bare step (171 cards, now the table's top
row), the triggering *player* as a subject, and the delayed trigger. **When the fronted-duration
lesson applies, say the small number and publish the ranking it uncovered; that is the product.**

The top-of-library band's differential result is the argument for the whole discipline: it put
`SelectFromCollectionEffect` under comparison for the first time, and **every newly-compared card
that disagreed was wrong** — five had silently dropped `restOrder` so "in any order" resolved as "in
the printed order", two had dropped `showAllCards` so a player told to look at five cards saw only
the takeable ones, and Prophetic Bolt kept all four cards its text says to keep one of. A field the
grammar cannot yet produce is a field nothing is checking.

## Scaling to the whole corpus

Phase 1 covers 5.5% of 34,882 cards with ~150 rules. The rules below are what keep the last 90%
from arriving as 3,000 one-offs. Everything here is cheap to watch now and expensive to discover
late.

**Watch three curves, as numbers rather than as principles.**

- **Cards covered per rule.** mtgish reached 382 bespoke variants one locally-reasonable two-line
  change at a time, and no single change looked wrong. The defense is a tracked number, not good
  intentions: a family whose marginal leverage collapses is N one-offs wearing a factory's clothes.
- **Redundant readings.** Two rules producing the *same* model for one text are reported and not
  gated — and they are exactly the configuration that becomes a hard `AMBIGUOUS` the moment either
  rule's model shifts. It is ambiguity's leading indicator, and the one thing here that grows
  quadratically with rule count. Noise at 150 rules; the number to watch at 1,500, ranked by which
  rules overlap.
- **The unchecked surface.** The fold list, the differential's population buckets, `alternate` rules,
  every `canonical = false`. Each is justified individually and none is free. A growing unchecked
  surface is how a green gate stops meaning anything.

**100% is the destination; coverage is the lagging indicator of it.** Fineness at 1000‰ means
`mtg-sdk` can express every card in Magic — the engine's actual goal, with Assay as the instrument
that measures it — so take the number literally. What it must never become is the quantity optimized
*directly*: coverage bought one rule per card is coverage that arrives as 3,000 rules nobody can
change, and it is reached by a sequence of individually reasonable commits. Work the ranked decline
list top-down by cards blocked and let the percentage be the consequence. 2,250 decline families is a
statement about sequencing, not a ceiling; a rule that unlocks one card and joins no family needs a
stated reason.

**Split the decline list by what is already implemented** — `just assay-report --implemented`. The
~8,900 hand-written cards are each proof that the SDK can express that card. So a declined line on a
card that already has a golden is a **grammar** gap whose known-good answer is sitting in the goldens
— the cheapest work in the module, and confirmable by the differential the moment it parses. A
declined line on a card nobody has implemented may be an **SDK** gap, which is `add-feature` work with
a much longer lead time. Ranking those two populations separately turns one long list into two
backlogs that different people can work in parallel, and it is the fastest route to the 100%.

**Rank sentences, not dead tokens, when you are choosing what to write next.** The report's table is
keyed on the token a line *died on*, which is the right key for "what is the grammar missing" and the
wrong one for "what should I write". A line dies on its first unknown token, so a trigger whose prefix
is already known dies somewhere after the comma and a trigger whose prefix is unknown dies on "At" —
the same missing verb therefore lands in several buckets, and a missing prefix looks larger than it
is. `assay-report --implemented --declines` prints every declined line; collapsing numbers and mana
symbols to a skeleton and counting those gives the shape ranking, and it disagrees with the token
ranking in ways that change the work. The step triggers are the worked example: 410 cards decline on
"At the beginning of…", and adding every step-trigger prefix moved whole-card coverage by 23, because
the other 387 were blocked on their effect clause all along.

**The ranking that has actually held up is over the parse's *tail*, and it is two measurements.**
Both are now in the tool — `just assay-report --rank tail`, and the probe box on the explorer's
decline-family page — because the spell-cast band had to be picked with a throwaway probe outside it.
That band is the worked example and the method is reusable verbatim:

1. Key each declined line on **the text from the decline's `position` on**, skeletonized and cut to
   its first three words (`DeclineKey.TAIL`). That is neither the token ranking (which over-weights a
   missing prefix) nor the shape ranking (which counts cards a family *mentions*): it names the piece
   of grammar that would have to exist for the line to get further. Then count, per family, the cards
   **all** of whose declined lines fall in it — the honest "sole-blocked" number, which the report
   prints as `sole` and the explorer as a column beside `Blocks`.
2. Before writing anything, **substitute a known-good prefix for the family** into those cards'
   declined lines and re-parse. That says how many payoffs the rest of the grammar can already read,
   which is the number the band will actually deliver. The spell-cast family predicted 234 whole
   cards and delivered 183; modal spells, which both other rankings put first, measured 126 and
   delivered **137**. Landfall is the standing example on the live grammar: 189 cards blocked, 104
   sole-blocked, and the probe says **48** whole cards would be finished.

Every ranking that skipped step 2 has overstated its band, four times in the same direction. Step 2
is family-specific, so it cannot be precomputed and does not belong in a report — but it is one
`PrefixProbe.run` over the live grammar, and it is what turns "which cards does this family reach"
into "which lines does it finish".

The modal band is the one case where the probe **under**-stated, and the reason is worth knowing
before trusting a number: it substitutes a prefix into the lines that *declined*, and the modal
family's payoff was partly in lines that had never declined as a family at all — the 204 cards whose
header sits inside a trigger, which the probe measured as trigger declines. A family that is a
*clause position* rather than a line shape will do this again. Read the probe as a floor there.

The fronted duration is the same shape and it came out the other way, which is what makes the pair
useful. It is a clause position too, and its probe was **exact** — 5 lines and 4 whole cards
predicted, 5 and 4 delivered — because the substitution *was* the rule: moving "until end of turn" to
the back of a line is precisely what the band taught the grammar to read. **A probe that performs the
family's own transformation has no gap to be wrong in; one that stands in for it does.** What the
ranking got wrong there was not the probe but the *card count*: an opening clause is where every
unreadable sentence dies, so 265 cards "blocked" and 189 "sole-blocked" were mostly cards whose
payload the grammar cannot read either. When the family sits at the *front* of its line, read the
sole-blocked number as an upper bound with no lower bound in it, and let the probe say the rest.

**A family that dies at offset 0 may be an artifact of your own templates, not of the corpus.** A
`TemplatePhrase` fails at the start of the *literal* it could not match, so a template that swallows a
whole clause into one literal — `"when ~ enters, {effect}"`, where the prefix and its comma are one
run — reports every near-miss at offset 0. `TAIL` then keys all of them on the opening words, and the
result is a family named after a construct the grammar has read since Phase 1. The trigger join found
the top row of the whole table that way: 177 cards and 88 sole-blocked on "When ~ enters …", which
dissolved into a hundred-odd per-payload rows of 15 the moment the prefix became a slot. So when a
ranked family names something you are sure is implemented, **check the template before believing the
number** — and note that the fix is the same edit reuse wants anyway: a clause that is a slot is a
clause another sentence can borrow. See [the trigger join](../README.md#the-trigger-join).

**Three keyings, three biases, and knowing which to read.** `DeclineKey` holds all of them and the
gate computes all three in the one sweep, so the CLI and the explorer cannot disagree about a family.
Read the tail by default. Read `SHAPE` when the family's sentence *is* the whole line. Read `TOKEN`
when the parse dies at offset 0 — a line that read nothing has no tail short of itself, so `TAIL`
degenerates to `SHAPE` there and only the dead token holds the family together. The modal bullets
*were* the case — 2,015 declined `•` lines were one token family and hundreds of tail rows — and how
that resolved is the more useful half: a bullet is not a line, normalization now keeps a modal card's
rows together, and the family stopped being a ranking problem by stopping being 2,015 lines. A
keying that scatters one construct across hundreds of rows is worth reading as a question about where
the line boundaries are, not only as a question about which key to use.

The split re-weights the list rather than reordering it wholesale, which is itself the finding: the
top families are the same in both populations, so the grammar backlog and the SDK backlog are being
blocked by the same missing sentence shapes rather than by different ones. Where it does diverge is
worth reading — Phase 1's own target class is 97.1% over implemented cards against 84.1% corpus-wide,
because the keywords with no `Keyword` constant are exactly the keywords no card here uses yet.

**Keep the gate fast, because a gate nobody runs before pushing catches nothing.** A whole-corpus run
is ~5s at Phase 1 size. Three levers when it stops being, in order, none of which changes any rule's
semantics: index `oneOf` alternatives by their leading literal rather than trying all of them (and
the print side by the model's concrete type — `unparse` walks alternatives linearly today); cache
parses by normalized line across cards (66,793 lines, 39,746 unique, and the ratio improves as the
corpus grows); run cards in parallel, which is free because the parser is pure and `ParseContext` is
per-parse. Track the rate in the report so a regression is visible.

Where that stands: the line cache is `Touchstone(cacheLines = true)`, on for every corpus sweep (gate,
differential, bake, the explorer's index) and off for long-lived instances fed arbitrary text. The
kernel rejects a template whose opening literal is absent *before* the memo table
(`Phrase.leadingLiteral`), and the memo is a primitive `LongKeyedTable` — together those halved a
whole-corpus gate, which had drifted to ~110s at 35k cards. `oneOf` indexing and parallel cards are
still open; parallelism trades wall clock for peak CPU on a machine other agents share, so measure
before reaching for it. Every `just assay*` recipe goes through `scripts/assay-tool`, which skips
Gradle when nothing it reads changed and runs the JVM with a class-data-sharing archive — a one-card
`assay parse` is under a second.

**Regressions need a diff, not a total.** At this size a change can move thousands of verdicts, and
"round-trips went up" hides the twelve cards that went *down*. Not built yet; when the totals stop
being reviewable, the shape that fits this repo is a committed ledger — one sorted line per card,
verdict plus decline token, pinned to the Scryfall bulk's version — re-blessed deliberately like the
card goldens, so every PR shows exactly which cards changed reading and a corpus refresh is its own
commit.

**Structure that survives 40 grammar files:** one file per semantic family, never per set or card;
dependencies a DAG through each family's public entry `val` (`Steps` → `Filters`/`Targets`/
`Cardinals`/`Mana`, `Triggers` → `Steps`, `Activated` → `Costs`/`Steps`/`Mana`); `Grammar.kt` the
only place families are combined. Rule names
stay unique and name their family, so an ambiguity diagnostic can identify both sides. Every family
gets the `every rule can print what it parses` meta-test through a shared helper, and a family that
is written but never wired into `Grammar` should fail a test rather than sit as dead code.
