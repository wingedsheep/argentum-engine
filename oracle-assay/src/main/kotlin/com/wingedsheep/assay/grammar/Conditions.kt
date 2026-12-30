package com.wingedsheep.assay.grammar

import com.wingedsheep.assay.syntax.Phrase
import com.wingedsheep.assay.syntax.alternate
import com.wingedsheep.assay.syntax.bind
import com.wingedsheep.assay.syntax.constant
import com.wingedsheep.assay.syntax.oneOf
import com.wingedsheep.assay.syntax.phrase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.AnyCondition
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.conditions.PlayerCastSpellsThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerDrewCardsThisTurn
import com.wingedsheep.sdk.scripting.conditions.PutCounterKindOnCreatureThisTurn
import com.wingedsheep.sdk.scripting.conditions.YouWereAttackedThisStep
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.dsl.Conditions as SdkConditions

/**
 * The state tests a card's text names — the "if …" half of a conditional clause and the "only if …"
 * half of a cast restriction.
 *
 * The family opens with one member, which is what a condition family looks like the first time a
 * card needs one. Every rule builds through the SDK's `Conditions` facade rather than assembling a
 * `Compare` by hand: those facades are the curated surface, and a condition assembled here would be
 * a second spelling of one the SDK already names — the ambiguity this module refuses everywhere
 * else.
 *
 * That is also the honest reason the list is short. A condition in Oracle text is an ordinary
 * English clause with a vocabulary as large as the game's, and the SDK names only the ones cards
 * have needed; a rule per named condition is the shape that keeps the two in step, and a printed
 * condition the SDK cannot name declines and is counted.
 */
object Conditions {

    /**
     * The battlefield-existence conditions — "you control a Beast", "no opponent controls a
     * creature".
     *
     * One shape with a noun-phrase slot rather than a constant per tribe, which is what
     * `Conditions.YouControl` / `Conditions.OpponentControls` being *general* facades buys: the
     * whole of [Filters] arrives, so "you control a Beast" and "you control an artifact" are the
     * same rule. The article comes from [Filters.indefinite], which owns it in both directions.
     *
     * The negation is `Conditions.Not` around the positive rather than the `negate` flag the same
     * facades take, because those are two different values and the hand-written cards use the
     * wrapper — Vexing Beetle's `Not(OpponentControlsCreature)`. Emitting the flag would round-trip
     * and disagree with every card that spells it.
     */
    private fun existence(
        template: String,
        name: String,
        // "you control **a** Beast" counts one, "you control **no** Islands" counts none, and the
        // determiner decides the noun's number — so the plural rows slot a plural noun phrase.
        noun: Phrase<GameObjectFilter> = Filters.indefinite,
        condition: (GameObjectFilter) -> Condition,
    ): Phrase<Condition> = phrase(template, name = name) {
        slot("filter", noun)
        build { condition(it.value("filter")) }
        match { value ->
            val filter = existenceFilter(value) ?: return@match null
            if (value != condition(filter)) return@match null
            bind("filter" to filter)
        }
    }

    /**
     * The filter an existence condition scans for, looking through the negation wrapper.
     *
     * A candidate only: the reconstruction in [existence] decides whether the whole condition is
     * this sentence, so nothing here has to check the player or the zone.
     */
    private fun existenceFilter(condition: Condition): GameObjectFilter? = when (condition) {
        is Exists -> condition.filter
        is NotCondition -> existenceFilter(condition.condition)
        else -> null
    }

    /**
     * "You control a Plains or an Island" — the check lands' disjunction, and the one place a
     * condition rather than a filter carries the "or".
     *
     * ### Why this is not [Filters]' job
     *
     * English draws the line and the hand-written cards draw it in the same place. **One** article
     * makes one noun phrase — "a Mount or Vehicle" is a single filter with a subtype `Or` in it, and
     * [Filters] owns that. **Two** articles make two noun phrases with the verb elided — "a Plains or
     * an Island" is "you control a Plains" or "you control an Island", and that is a disjunction of
     * *conditions*. The goldens agree without being asked to: Country Roads holds one `Exists` over
     * a `Mount|Vehicle` filter and Sulfur Falls holds `Any(Exists(land Island), Exists(land
     * Mountain))`.
     *
     * The second article is therefore what keeps the two rules disjoint, and it is a fact about the
     * text rather than a convention this file invented — which is why the rule can be canonical in
     * both directions instead of an `alternate`.
     */
    private val eitherControlled: Phrase<Condition> =
        phrase("you control {first} or {second}", name = "you control one of two permanents") {
            slot("first", Filters.indefinite)
            slot("second", Filters.indefinite)
            build {
                SdkConditions.Any(
                    SdkConditions.YouControl(it.value("first")),
                    SdkConditions.YouControl(it.value("second")),
                )
            }
            match { value ->
                val parts = (value as? AnyCondition)?.conditions ?: return@match null
                if (parts.size != 2) return@match null
                val filters = parts.map { part -> (part as? Exists)?.filter ?: return@match null }
                if (value != SdkConditions.Any(
                        SdkConditions.YouControl(filters[0]),
                        SdkConditions.YouControl(filters[1]),
                    )
                ) {
                    return@match null
                }
                bind("first" to filters[0], "second" to filters[1])
            }
        }

    /**
     * "…if you discarded a card this turn…" — Ragged Recluse's end-step flip, Fell Stinger's
     * Illusion, Typhoid Mary; "…if you've discarded a card this turn…" — Containment Construct's
     * activation gate and Alrund's Epiphany's foretell-adjacent cost reduction.
     *
     * A `phrase` rather than a [constant] row because the clause has **two printed tenses**. Past
     * simple leads inside an intervening "if" and present perfect leads after "As long as" and
     * "Activate only if"; both are the same fact about the same per-player tally, so they are one
     * rule with a second spelling rather than two rows — a copied `build`/`match` pair is what the
     * kernel's [com.wingedsheep.assay.syntax.PhraseBuilder.alsoSpelled] exists to prevent. Past
     * simple is canonical because the positions that print it are the ones a condition slot reaches
     * today.
     *
     * The model is `Conditions.YouDiscardedACardThisTurn`, which was named in this change: it is the
     * `Compare` over `TurnTracker.CARDS_DISCARDED` that a card would otherwise spell inline, so the
     * rule and the cards are one definition. Naming an existing composition is the one `mtg-sdk`
     * change this module makes on its own; it adds no capability.
     */
    private val discardedACardThisTurn: Phrase<Condition> =
        phrase("you discarded a card this turn", name = "you discarded a card this turn") {
            alsoSpelled("you've discarded a card this turn", name = "you have discarded a card this turn")
            build { SdkConditions.YouDiscardedACardThisTurn }
            match { if (it == SdkConditions.YouDiscardedACardThisTurn) bind() else null }
        }

    val all: List<Phrase<Condition>> = listOf(
        constant("an opponent controls more lands than you", SdkConditions.OpponentControlsMoreLands),
        // `IsYourTurn` / `IsNotYourTurn` are deliberately absent, and the reason is one position
        // over: `SpellCosts.leadingGate` prints them as the fronted "During your turn, …" clause and
        // says in its own KDoc that a row here would make that a second printed form for one model.
        // Horned Loch-Whale ("~ enters tapped unless it's your turn.") is the one card that wants it
        // and declines instead — one card is not a reason to break the second invariant, and the
        // family meta-test in `SpellCostsTest` is what caught the attempt.
        // `YouWereAttackedThisStep` has no facade entry — it is a `data object` cards reference
        // directly, the same situation `Replacements` and the combat statics are in. Reported as the
        // small SDK finding it is rather than routed around.
        constant("you've been attacked this step", YouWereAttackedThisStep),
        // "When ~ enters, if you didn't cast it from your hand, …" — Phage the Untouchable. The
        // pronoun is the source and the whole clause is one named SDK condition, so there is nothing
        // to slot.
        constant("you didn't cast it from your hand", SdkConditions.Not(SdkConditions.YouCastIt(Zone.HAND))),
        existence("you control {filter}", "you control a permanent") { SdkConditions.YouControl(it) },
        existence("an opponent controls {filter}", "an opponent controls a permanent") {
            SdkConditions.OpponentControls(it)
        },
        existence("no opponent controls {filter}", "no opponent controls a permanent") {
            SdkConditions.Not(SdkConditions.OpponentControls(it))
        },
        existence("an opponent controls no {filter}", "an opponent controls none of a permanent") {
            SdkConditions.OpponentControls(it, negate = true)
        },
        // "When you control no Islands, sacrifice ~." — the Arabian Nights sea creatures' state
        // trigger, and Drop of Honey's "when there are no creatures on the battlefield". Both are the
        // `negate` flag rather than `Not` around the positive: unlike "no opponent controls" above,
        // that is how the hand-written cards spell these two clauses (55 goldens hold
        // `Exists(You, negate)` against 6 wrapped ones), so the flag is the majority value here.
        // The noun is [Filters.pluralSubject] — the controller is already in the sentence, so a noun
        // that could print its own "you control" clause would be a second place to say it.
        existence("you control no {filter}", "you control none of a permanent", Filters.pluralSubject) {
            SdkConditions.YouControl(it, negate = true)
        },
        existence(
            "there are no {filter} on the battlefield",
            "no permanent of a kind on the battlefield",
            Filters.pluralSubject,
        ) { SdkConditions.AnyPlayerControls(it, negate = true) },
        // "This spell costs {2} less to cast if it's bargained." — Hamlet Glutton. The SDK reads the
        // durable cast-choice slot rather than naming a condition per mechanic, and `WasBargained`
        // is the facade over exactly that read, so the rule is a constant and the mechanic's other
        // spellings arrive as sibling rows rather than as a shape.
        // "Whenever a player plays a land or casts a spell, **if it shares a card type with the
        // exiled card**, …" — the Crimson Vow cemetery cycle. The pronoun is the object the trigger
        // just reported (a played land or a cast spell), and "the exiled card" is the CR 607
        // imprint anaphor `EffectTarget.LinkedExiledCard` — the same handle Mirrodin's imprint
        // payoffs read. So the whole clause is one `EntityMatches` over a one-predicate filter, and
        // there is nothing in it to slot: neither side of the comparison is a noun phrase the text
        // varies. A card that compared some *other* characteristic with the exiled card ("shares a
        // color", Thought Prison) prints its own clause, and would be a sibling row rather than a
        // widening of this one — the predicates are separate SDK values and Oracle spells them with
        // separate nouns.
        constant(
            "it shares a card type with the exiled card",
            SdkConditions.TriggeringSpellMatches(
                GameObjectFilter.Any.sharingCardTypeWith(EffectTarget.LinkedExiledCard()),
            ),
        ),
        constant("it's bargained", SdkConditions.WasBargained),
        // `WasKicked` is not a row here: its subject is spelled by position. See [kicked].
        // The life-state conditions Bloomburrow's Bats and Lizards check. Each is one whole clause
        // with a facade of its own, so they are constants rather than a shape: `Conditions` names
        // the gained/lost pair and both of its joins, and the printed English draws the same
        // distinctions ("gained **or** lost" against "gained **and** lost").
        //
        // Each has exactly one printed spelling in the corpus, which is what lets all five be
        // canonical. `YouLostLifeThisTurn` is the one worth stating: it is spelled in the *present
        // perfect* — "As long as **you've** lost life this turn" (Essence Channeler) — where the
        // other four are past simple, and the only other card whose text contains "you lost life
        // this turn" is Ludevic, Necro-Alchemist, whose clause is about a player *other* than you
        // and therefore a different model. So the perfect is not a second spelling to choose
        // between; it is this condition's only one.
        constant("you gained life this turn", SdkConditions.YouGainedLifeThisTurn),
        constant("you gained or lost life this turn", SdkConditions.YouGainedOrLostLifeThisTurn),
        constant("you gained and lost life this turn", SdkConditions.YouGainedAndLostLifeThisTurn),
        constant("you've lost life this turn", SdkConditions.YouLostLifeThisTurn),
        constant("an opponent lost life this turn", SdkConditions.OpponentLostLifeThisTurn),
        // Morbid's condition and its controller-scoped sibling. "A creature died this turn" is global
        // — any player's creature counts — and "under your control" narrows it to your own; the
        // SDK names the two as separate facades, so each printed clause is one constant. The
        // subtype-filtered spellings ("a Zombie died this turn") are a different model and stay out.
        constant("a creature died this turn", SdkConditions.CreatureDiedThisTurn),
        constant("a creature died under your control this turn", SdkConditions.ControlledCreatureDiedThisTurn),
        // Raid's condition — "At the beginning of your end step, if you attacked this turn, …",
        // "Activate only if you attacked this turn." One whole clause, one facade, past simple its
        // only printed spelling. "You attacked with N or more creatures this turn" is the counted
        // sibling, `YouAttackedWithCreaturesThisTurn`, left for a band of its own.
        constant("you attacked this turn", SdkConditions.YouAttackedThisTurn),
        // The player-state clauses: each is one fixed fact about you with a facade of its own, so each
        // is a constant.
        constant("you have no cards in hand", SdkConditions.EmptyHand),
        constant("you have the city's blessing", SdkConditions.YouHaveCitysBlessing),
        constant("you're the monarch", SdkConditions.YouAreTheMonarch),
        constant("you have an enduring story", SdkConditions.YouHaveEnduringStory),
        constant("you've completed a dungeon", SdkConditions.YouCompletedADungeon),
        constant("you've committed a crime this turn", SdkConditions.YouCommittedCrimeThisTurn),
        constant(
            "two or more nonland permanents entered the battlefield under your control this turn",
            SdkConditions.Celebration,
        ),
        // "You control another artifact" is [existence] with the source left out of the scan, which is
        // the `excludeSelf` flag rather than a filter predicate — the same split the "other" counts
        // below draw. "Another" is the determiner, so the noun has no article of its own.
        existence("you control another {filter}", "you control another permanent", Filters.filter) {
            SdkConditions.YouControl(it, excludeSelf = true)
        },
        existence("there is {filter} in your graveyard", "a card of a kind in your graveyard", Filters.indefiniteCard) {
            SdkConditions.GraveyardContains(it)
        },
        alternate(
            existence(
                "there's {filter} in your graveyard",
                "a card of a kind in your graveyard, contracted",
                Filters.indefiniteCard,
            ) { SdkConditions.GraveyardContains(it) },
        ),
        devotionBelow("your devotion to {first} is less than {n}", "your devotion is low", pair = false),
        devotionBelow("your devotion to {first} and {second} is less than {n}", "your joint devotion is low", pair = true),
        drewCardsThisTurn(),
        spellsCastThisTurn(),
        discardedACardThisTurn,
        eitherControlled,
        countAtLeast(
            "you control {n} or more {filter}",
            "you control several permanents",
        ) { count, filter -> SdkConditions.YouControlAtLeast(count, filter) },
        // The "other" corners of the same shape — the fast lands and the slow lands.
        //
        // "Other" is a field on the *amount* and not a predicate on the filter: `GameObjectFilter`
        // has no self-exclusion, and `excludeSelf` lives on `DynamicAmount.AggregateBattlefield` for
        // exactly this. So these are two more rows of `countAtLeast`'s shape rather than a rule of
        // their own, and the SDK facades they build through were named in the same change.
        //
        // Twenty goldens used to write "you control two or fewer other lands" as *total lands ≤ 3* —
        // the printed number plus one, over a tally that excludes nothing. That is arithmetic rather
        // than a reading: it equals the printed sentence only while the source is itself a land
        // already on the battlefield when the condition is checked, which is true of every card
        // printing the line today and of nothing the shape guarantees. The differential named all
        // twenty the day these rows landed, and each moved to `excludeSelf` in the same change.
        countAtLeast(
            "you control {n} or more other {filter}",
            "you control several other permanents",
        ) { count, filter -> SdkConditions.YouControlOtherAtLeast(count, filter) },
        countAtLeast(
            "you control {n} or fewer other {filter}",
            "you control few other permanents",
        ) { count, filter -> SdkConditions.YouControlOtherAtMost(count, filter) },
        // "~ enters tapped unless a player has 13 or less life" — the Duskmourn cycle. The threshold
        // is a numeral rather than a number word because Oracle spells a life total in digits, so the
        // leaf is [Primitives.cardinal] and not [Cardinals.word].
        lifeThreshold("a player has {n} or less life", "a player is low on life") {
            SdkConditions.APlayerLifeAtMost(it)
        },
        lifeThreshold("you have {n} or less life", "you are low on life") { SdkConditions.LifeAtMost(it) },
        lifeThreshold("you have {n} or more life", "you are high on life") { SdkConditions.LifeAtLeast(it) },
        lifeThreshold("an opponent has {n} or less life", "an opponent is low on life") {
            SdkConditions.AnOpponentLifeAtMost(it)
        },
        putCounterKindOnCreatureThisTurn(),
        countAtLeast(
            "there are {n} or more {filter} in your graveyard",
            "several cards of a kind in your graveyard",
            noun = Filters.pluralCards,
        ) { count, filter -> SdkConditions.CardsInGraveyardMatchingAtLeast(count, filter) },
        // Lavaborn Muse's intervening-if. "That player" is the one whose step triggered, which the
        // SDK names as `Player.TriggeringPlayer`.
        zoneCount(
            "that player has {n} or fewer cards in hand",
            "the triggering player's hand size",
            Player.TriggeringPlayer,
            Zone.HAND,
            ComparisonOperator.LTE,
        ),
        // Threshold's own condition, and the second member of the shape above rather than a second
        // rule: both count one zone for one player against a spelled number, and the two differ only
        // in which zone, whose, and which way the comparison points.
        zoneCount(
            "there are {n} or more cards in your graveyard",
            "your graveyard's size",
            Player.You,
            Zone.GRAVEYARD,
            ComparisonOperator.GTE,
        ),
        // Hellbent's neighbours and the "seven or more cards in hand" cycle. The downward row counts
        // from one ("one or fewer cards in hand" — Neheb, the Worthy) because Oracle does; the empty
        // hand is not its zero but a clause of its own, with a facade of its own, below.
        zoneCount(
            "you have {n} or more cards in hand",
            "your hand size is large",
            Player.You,
            Zone.HAND,
            ComparisonOperator.GTE,
        ),
        zoneCount(
            "you have {n} or fewer cards in hand",
            "your hand size is small",
            Player.You,
            Zone.HAND,
            ComparisonOperator.LTE,
            count = Cardinals.pronominal,
        ),
        // "An opponent has eight or more cards in their graveyard" — the Zendikar Rising Rogues. "An
        // opponent" is an existential, so the amount is the largest opposing graveyard, which is how
        // the hand-written cards spell it.
        threshold(
            "an opponent has {n} or more cards in their graveyard",
            "an opponent's graveyard is large",
            DynamicAmount.GreatestAmongPlayers(
                Player.EachOpponent,
                DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD),
            ),
            ComparisonOperator.GTE,
        ),
        // Delirium and Matzalantli's gate — the same graveyard count by *distinct types* rather than
        // by cards. The noun is the row and the threshold the slot: "card types" and "permanent
        // types" are two `Aggregation`s with a facade each, and both print the one sentence shape.
        graveyardDistinct("card types", SdkConditions::Delirium),
        graveyardDistinct("permanent types", SdkConditions::DistinctPermanentTypesInGraveyard),
        // Streets of New Capenna's gate: the same sentence counting distinct *mana values*.
        graveyardDistinct("mana values", SdkConditions::DistinctManaValuesInGraveyard),
    )

    /**
     * "There are four or more card types among cards in your graveyard" — delirium's condition, and
     * its siblings counting permanent types or mana values.
     *
     * A row of its own rather than a member of [zoneCount], because the amount is a different value:
     * `AggregateZone` over a distinct-type aggregation, not the default count of the zone. The facades own
     * that composition, so `build` calls them and `match` rebuilds through the same facade and
     * compares the whole model — a filtered or opponent-side tally refuses to print rather than
     * reading as your whole graveyard.
     */
    private fun graveyardDistinct(kind: String, condition: (Int) -> Condition): Phrase<Condition> =
        phrase(
            "there are {n} or more $kind among cards in your graveyard",
            name = "$kind in your graveyard",
        ) {
            slot("n", Cardinals.word)
            build { condition(it.int("n")) }
            match { value ->
                val compare = value as? Compare ?: return@match null
                val limit = (compare.right as? DynamicAmount.Fixed)?.amount ?: return@match null
                if (!Cardinals.spellable(limit) || value != condition(limit)) return@match null
                bind("n" to limit)
            }
        }

    /**
     * "There are seven or more cards in your graveyard", "that player has two or fewer cards in
     * hand" — a zone's card count against a number the text spells.
     *
     * Written as a `Compare` rather than through a facade because `Conditions` publishes no
     * zone-count entry — the same situation [Replacements] and the combat statics are in, and
     * reported as the small SDK finding it is rather than routed around.
     */
    private fun zoneCount(
        template: String,
        name: String,
        player: Player,
        zone: Zone,
        operator: ComparisonOperator,
        count: Phrase<Int> = Cardinals.word,
    ): Phrase<Condition> = threshold(template, name, DynamicAmount.AggregateZone(player, zone), operator, count)

    /** [zoneCount]'s shape over any fixed amount: one number the text spells, compared with [amount]. */
    private fun threshold(
        template: String,
        name: String,
        amount: DynamicAmount,
        operator: ComparisonOperator,
        count: Phrase<Int> = Cardinals.word,
    ): Phrase<Condition> {
        fun conditionFor(limit: Int): Condition = Compare(amount, operator, DynamicAmount.Fixed(limit))
        return phrase(template, name = name) {
            slot("n", count)
            build { conditionFor(it.int("n")) }
            match { value ->
                val compare = value as? Compare ?: return@match null
                val limit = (compare.right as? DynamicAmount.Fixed)?.amount ?: return@match null
                if (count.unparse(limit) == null || value != conditionFor(limit)) return@match null
                bind("n" to limit)
            }
        }
    }

    /**
     * "You control two or more legendary creatures", "there are two or more creature cards in your
     * graveyard" — a *counted* group against a spelled number, where [existence] asks only whether
     * one exists.
     *
     * The two shapes stay disjoint by construction rather than by convention. [existence] builds an
     * `Exists` and this builds a `Compare`, so no value is reachable from both; and the number comes
     * from [Cardinals.word], which starts at two, so "you control a Wizard" cannot also be read as a
     * count of one. That is the same disjoint-domains fix `drawOne` and `Cardinals.word` use, and it
     * is what keeps the printer from having to choose.
     *
     * The filter must narrow something. `GameObjectFilter.Any` would print as a bare noun the
     * unfiltered rules already spell, which is one model with two printed forms — so an unnarrowed
     * count declines here and is counted, rather than being spelled a second way.
     */
    private fun countAtLeast(
        template: String,
        name: String,
        // The noun this row counts. Three rows count permanents and one counts *cards*, which is a
        // different noun phrase rather than a different word — see [Filters.cardNoun].
        noun: Phrase<GameObjectFilter> = Filters.plural,
        condition: (Int, GameObjectFilter) -> Condition,
    ): Phrase<Condition> = phrase(template, name = name) {
        slot("n", Cardinals.word)
        slot("filter", noun)
        build { bindings ->
            val filter = bindings.value<GameObjectFilter>("filter")
            if (filter == GameObjectFilter.Any) return@build null
            condition(bindings.int("n"), filter)
        }
        match { value ->
            val compare = value as? Compare ?: return@match null
            val count = (compare.right as? DynamicAmount.Fixed)?.amount ?: return@match null
            val filter = countedFilter(compare.left) ?: return@match null
            if (filter == GameObjectFilter.Any || !Cardinals.spellable(count)) return@match null
            if (value != condition(count, filter)) return@match null
            bind("n" to count, "filter" to filter)
        }
    }

    /**
     * "A player has 13 or less life" — the Duskmourn lands' shared condition; "you have 25 or more
     * life" (Divinity of Pride) and "an opponent has 10 or less life" (Ruthless Cullblade) beside it.
     *
     * Each facade is the whole clause, so the only slot is the threshold, and it reads digits: Oracle spells a life total as a numeral where it spells a count of permanents as a
     * word. The two leaves are not interchangeable in either direction, which is the distinction
     * [Cardinals] exists to keep.
     */
    /**
     * "you've put one or more +1/+1 counters on **a creature** this turn" — Sigardian Paladin.
     *
     * The counted noun is fixed and the *kind* is the slot, which is the opposite split from most of
     * this file and is the SDK's own: `PutCounterKindOnCreatureThisTurn` carries a kind string and
     * nothing else, because the record it reads is per-player and keyed on kind. There is no field
     * for what the counter landed on — "a creature" is the condition's whole domain, and the
     * per-*permanent* wording ("on ~ this turn", Kid Loki) is a different SDK type entirely.
     *
     * "One or more" is not a threshold to slot either: the record is a set of kinds, so any number
     * above zero is the same fact, and a card printing a real count would have to decline here
     * rather than round a number down to presence. None does.
     */
    private fun putCounterKindOnCreatureThisTurn(): Phrase<Condition> =
        phrase(
            "you've put one or more {kind} counters on a creature this turn",
            name = "you placed a kind of counter this turn",
        ) {
            slot("kind", Primitives.counterKind)
            build { SdkConditions.PutCounterKindOnCreatureThisTurn(it.value("kind")) }
            match { value ->
                val condition = value as? PutCounterKindOnCreatureThisTurn ?: return@match null
                val kind = condition.counterType ?: return@match null
                if (value != SdkConditions.PutCounterKindOnCreatureThisTurn(kind)) return@match null
                bind("kind" to kind)
            }
        }

    /**
     * "you've cast two or more spells this turn" — Effortless Master, Loan Shark, Illvoi Infiltrator.
     *
     * The count is the slot and the rest is the facade's default: any spell, from any zone, cast by
     * you. A golden carrying a filter or a zone ("…instant and sorcery spells…", the Prairie Dog
     * cycle's "from your hand") is a different sentence and the reconstruct-and-compare refuses to
     * print it here. The threshold starts at two because that is where the printed shape starts —
     * a single spell is "you've cast another spell this turn", whose "another" depends on whether
     * the spell asking is itself on the stack, which is a question this row cannot answer.
     */
    private fun spellsCastThisTurn(): Phrase<Condition> =
        phrase("you've cast {n} or more spells this turn", name = "you cast a count of spells this turn") {
            slot("n", Cardinals.word)
            build { SdkConditions.YouCastSpellsThisTurn(it.int("n")) }
            match { value ->
                val atLeast = (value as? PlayerCastSpellsThisTurn)?.atLeast ?: return@match null
                if (atLeast < 2 || !Cardinals.spellable(atLeast)) return@match null
                if (value != SdkConditions.YouCastSpellsThisTurn(atLeast)) return@match null
                bind("n" to atLeast)
            }
        }

    /** "you've drawn two or more cards this turn" — [spellsCastThisTurn]'s shape over the draw tally. */
    private fun drewCardsThisTurn(): Phrase<Condition> =
        phrase("you've drawn {n} or more cards this turn", name = "you drew a count of cards this turn") {
            slot("n", Cardinals.word)
            build { SdkConditions.YouDrewCardsThisTurn(it.int("n")) }
            match { value ->
                val atLeast = (value as? PlayerDrewCardsThisTurn)?.atLeast ?: return@match null
                if (!Cardinals.spellable(atLeast)) return@match null
                if (value != SdkConditions.YouDrewCardsThisTurn(atLeast)) return@match null
                bind("n" to atLeast)
            }
        }

    /**
     * "your devotion to black is less than five", "your devotion to red and green is less than seven" —
     * the Theros gods. The colours are a list on the amount in printed order; one colour and two are two
     * templates over disjoint list sizes, because the join word exists only in the second.
     */
    private fun devotionBelow(template: String, name: String, pair: Boolean): Phrase<Condition> {
        fun conditionFor(colors: List<Color>, limit: Int): Condition =
            SdkConditions.CompareAmounts(DynamicAmount.DevotionTo(colors), ComparisonOperator.LT, limit)
        return phrase(template, name = name) {
            slot("first", Primitives.color)
            if (pair) slot("second", Primitives.color)
            slot("n", Cardinals.word)
            build { bindings ->
                val colors = listOfNotNull(
                    bindings.value<Color>("first"),
                    if (pair) bindings.value<Color>("second") else null,
                )
                conditionFor(colors, bindings.int("n"))
            }
            match { value ->
                val compare = value as? Compare ?: return@match null
                val colors = (compare.left as? DynamicAmount.DevotionTo)?.colors ?: return@match null
                val limit = (compare.right as? DynamicAmount.Fixed)?.amount ?: return@match null
                if (colors.size != (if (pair) 2 else 1) || !Cardinals.spellable(limit)) return@match null
                if (value != conditionFor(colors, limit)) return@match null
                if (pair) bind("first" to colors[0], "second" to colors[1], "n" to limit)
                else bind("first" to colors[0], "n" to limit)
            }
        }
    }

    private fun lifeThreshold(template: String, name: String, condition: (Int) -> Condition): Phrase<Condition> =
        phrase(template, name = name) {
            slot("n", Primitives.cardinal)
            build { condition(it.int("n")) }
            match { value ->
                val compare = value as? Compare ?: return@match null
                val threshold = (compare.right as? DynamicAmount.Fixed)?.amount ?: return@match null
                if (value != condition(threshold)) return@match null
                bind("n" to threshold)
            }
        }

    /** The filter a counted amount narrows by — a candidate only; [countAtLeast] decides. */
    private fun countedFilter(amount: DynamicAmount): GameObjectFilter? = when (amount) {
        is DynamicAmount.Aggregate -> amount.filter.takeIf { amount.aggregation == Aggregation.COUNT }
        else -> null
    }

    /**
     * Kicker's condition, whose subject is the one word of it that varies — and varies by
     * **position**, not by card. A permanent's ability prints "When ~ enters, **if it was
     * kicked**, …" (98 Oracle lines, every one on a permanent), and an instant or sorcery prints
     * "~ deals 2 damage to any target. **If this spell was kicked**, …" (110, every one on a spell).
     * Both are `WasKicked` in every golden — the same read of the cast's kicker choice — so they
     * are one model with two surfaces, and the surface is decided by where the sentence stands.
     *
     * Not an [com.wingedsheep.assay.syntax.alternate]: that would print the permanent's spelling
     * on every spell, and the spell's is the majority there by 110 to 2. Not two rows of one
     * alternation either, which is two printers for one model. So it is the shape the anaphors take
     * ([SelfSteps.retargetable]): one row instantiated per position, [condition] carrying the
     * pronoun and [spellCondition] the spell's own noun. Two spells print "if it was kicked":
     * Ertai's Trickery means the spell it *targets*, a different object and a different model, so
     * the pronoun's absence from spell position is the decline it should have; Cinderclasm means
     * itself in wording Oracle never updated, and one card against 110 is not a canonical form.
     *
     * Past tense is the only printed spelling; the permanent row used to read "it's kicked" by
     * analogy with "it's bargained", which Oracle never prints. Bargain is the other way round: the
     * present is its cost-position spelling, so its trigger form ("if it was bargained") is a
     * positional question of its own that this shape would answer the day a card needs it.
     */
    private fun kicked(subject: String): Phrase<Condition> = constant("$subject was kicked", SdkConditions.WasKicked)

    val condition: Phrase<Condition> = oneOf("a condition", all + kicked("it"))

    /**
     * [condition] in a spell's own text, where the spell names itself ("this spell") rather than
     * by pronoun. [Steps.spellStep] is the only caller; see [kicked].
     */
    val spellCondition: Phrase<Condition> = oneOf("a condition in a spell", all + kicked("this spell"))
}
