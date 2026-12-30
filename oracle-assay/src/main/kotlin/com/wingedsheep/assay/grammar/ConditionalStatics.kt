package com.wingedsheep.assay.grammar

import com.wingedsheep.assay.normalize.Normalizer
import com.wingedsheep.assay.syntax.alternate
import com.wingedsheep.assay.syntax.Phrase
import com.wingedsheep.assay.syntax.bind
import com.wingedsheep.assay.syntax.constant
import com.wingedsheep.assay.syntax.oneOf
import com.wingedsheep.assay.syntax.phrase
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions as SdkConditions
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.conditions.SourceIsModified
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Continuous abilities that apply only some of the time — "~ gets +3/+3 **as long as** you control a
 * Beast.", "**During your turn,** creatures you control have first strike."
 *
 * The SDK wraps a whole static in a `ConditionalStaticAbility`, so the condition is a wrapper *around*
 * an ability and this file is a wrapper around [Statics] rather than a parameter on every rule there.
 * A sentence denotes a list of statics and each is wrapped separately, under the same condition: that is
 * how the hand-written cards carry "gets +2/+2 and has trample".
 *
 * ### The subject decides the word order, so it decides the canonical spelling
 *
 * The condition can lead or trail and the model has no room for which. Oracle's habit differs by
 * subject, and the canonical form follows it:
 *
 * - **the source** and **the attached permanent** trail — "~ has flying as long as you control an
 *   artifact." — and their leading form is a second spelling of the same rule;
 * - **a group** leads — "As long as ~ is untapped, creatures you control have …" — which is what lets
 *   [Statics.line] be lifted whole: its sentences end in their own full stop, so only a clause in *front*
 *   can wrap one without a second copy of the lord vocabulary. The few trailing groups are
 *   [trailingGroups].
 *
 * The subjects have disjoint [Scope]s, so the model decides which rule prints.
 *
 * ### "it" is a different permanent in each half
 *
 * A condition about the source is spelled with the noun in whichever clause comes first and the pronoun
 * in the other: "~ has hexproof as long as **it's** untapped." / "As long as **~ is** untapped, **it**
 * has hexproof." So [sourceStates] is one vocabulary instantiated per surface, and these conditions are
 * deliberately not rows of [Conditions]: inside a trigger "if it's untapped" is about the object that
 * triggered. After "as long as enchanted creature is red, **it** …" the pronoun is the host instead, and
 * [hostStates] is what puts it there.
 *
 * ### The turn is a clause, not a condition row
 *
 * `IsYourTurn` prints as "during your turn," and never as "as long as it's your turn" in canonical form
 * (Faithful Pikemaster's wording is the second spelling). [Conditions] leaves it out for the same reason
 * [SpellCosts] does, and a `ModifySpellCost` is refused here: it carries its own gate, and wrapped in a
 * `ConditionalStaticAbility` it would never apply.
 */
object ConditionalStatics {

    private val SOURCE = GroupFilter.source()
    private val ATTACHED = GroupFilter.attachedCreature()
    private val PAIR = GroupFilter.soulbondPair()

    private fun gated(abilities: List<StaticAbility>, condition: Condition): List<StaticAbility> =
        abilities.map { ConditionalStaticAbility(it, condition) }

    /** The abilities under one shared condition, or null when they are not all gated the same way. */
    private fun ungated(abilities: List<StaticAbility>): Pair<List<StaticAbility>, Condition>? {
        val condition = (abilities.firstOrNull() as? ConditionalStaticAbility)?.condition ?: return null
        val inner = abilities.map { ability ->
            (ability as? ConditionalStaticAbility)?.takeIf { it.condition == condition }?.ability ?: return null
        }
        return inner to condition
    }

    // ---------------------------------------------------------------------------------------
    // The predicate — everything after the subject
    // ---------------------------------------------------------------------------------------

    /**
     * What a singular or plural subject is given: "gets +1/+1", "has flying and ward {2}", "gets +2/+2
     * and has trample", "can't be blocked" — [Statics]' sentences with the subject taken off the front
     * and the full stop off the end, so that a condition can go on either side.
     *
     * Two alternations rather than one because of that full stop. A quoted grant carries its own inside
     * the quotation marks, so a sentence *ending* in one has no stop to add; see [stops].
     */
    private class Predicate(val group: GroupFilter, plural: Boolean, private val label: String) {
        private val gets = if (plural) "get" else "gets"
        private val has = if (plural) "have" else "has"

        private val keywords: Phrase<List<StaticAbility>> = phrase("{kws}", name = "granted keywords, $label") {
            slot("kws", Keywords.keywordRun)
            build { it.value<List<Keyword>>("kws").map { keyword -> GrantKeyword(keyword, group) } }
            match { abilities ->
                val run = Statics.attachedKeywords(abilities) ?: return@match null
                if (abilities != run.map { GrantKeyword(it, group) }) return@match null
                bind("kws" to run)
            }
        }

        private val warded: Phrase<List<StaticAbility>> = phrase("{run}", name = "granted ward, $label") {
            slot("run", Keywords.wardedRun)
            build { Statics.wardedGrants(it.value("run"), group) }
            match { abilities ->
                val (run, filter) = Statics.readWardedGrants(abilities) ?: return@match null
                if (filter == group) bind("run" to run) else null
            }
        }

        private val quotedGrant: Phrase<List<StaticAbility>> = phrase("{granted}", name = "a granted ability, $label") {
            slot("granted", Statics.quotedGrant)
            build { listOf(aimed(it.value("granted"), group) ?: return@build null) }
            match { abilities ->
                val grant = abilities.singleOrNull() ?: return@match null
                val attached = aimed(grant, ATTACHED) ?: return@match null
                if (aimed(attached, group) != grant) return@match null
                bind("granted" to attached)
            }
        }

        private val pump: Phrase<List<StaticAbility>> = phrase("$gets {mod}", name = "gets, $label") {
            slot("mod", Primitives.statModifiers)
            build { listOf(pumpOf(it.value("mod"))) }
            match { abilities -> bind("mod" to (readPump(abilities.singleOrNull()) ?: return@match null)) }
        }

        private fun has(grants: Phrase<List<StaticAbility>>, kind: String): Phrase<List<StaticAbility>> =
            phrase("$has {grants}", name = "has $kind, $label") {
                slot("grants", grants)
                build { it.value<List<StaticAbility>>("grants") }
                match { bind("grants" to it) }
            }

        private fun pumpAndHas(grants: Phrase<List<StaticAbility>>, kind: String): Phrase<List<StaticAbility>> =
            phrase("$gets {mod} and $has {grants}", name = "gets and has $kind, $label") {
                slot("mod", Primitives.statModifiers)
                slot("grants", grants)
                build { listOf(pumpOf(it.value("mod"))) + it.value<List<StaticAbility>>("grants") }
                match { abilities ->
                    val modifiers = readPump(abilities.firstOrNull()) ?: return@match null
                    bind("mod" to modifiers, "grants" to abilities.drop(1))
                }
            }

        private fun pumpOf(modifiers: Pair<Int, Int>): StaticAbility =
            ModifyStats(modifiers.first, modifiers.second, group)

        private fun readPump(ability: StaticAbility?): Pair<Int, Int>? {
            val stats = ability as? ModifyStats ?: return null
            val modifiers = stats.powerBonus to stats.toughnessBonus
            return modifiers.takeIf { pumpOf(it) == stats }
        }

        /** Every predicate whose sentence still needs its full stop. */
        val plain: Phrase<List<StaticAbility>> = run {
            val grants = oneOf("grants, $label", keywords, warded)
            oneOf(
                "a predicate, $label",
                pump,
                has(grants, "keywords"),
                pumpAndHas(grants, "keywords"),
                // "Enchanted creature can't block as long as there are seven or more cards in your
                // graveyard." — the bare restrictions. The unconditional "~ can't be blocked." is a card
                // flag ([Grammar.flagLine]); a flag cannot hold a condition, so under one the SDK spells
                // the source's evasion as the static the other subjects always use.
                constant("can't be blocked", listOf(CantBeBlocked(group))),
                constant("can't block", listOf(CantBlock(group))),
                constant("can't attack", listOf(CantAttack(group))),
                constant("can't attack or block", listOf(CantAttack(group), CantBlock(group))),
            )
        }

        /** Every predicate that ends inside a quotation. */
        val quoted: Phrase<List<StaticAbility>> = oneOf(
            "a predicate ending in a quotation, $label",
            has(quotedGrant, "an ability"),
            pumpAndHas(quotedGrant, "an ability"),
        )

        /** Each alternation with the punctuation that closes a sentence ending in it. */
        val stops: List<Pair<Phrase<List<StaticAbility>>, String>> = listOf(plain to ".", quoted to "")

        /** The same granted ability over [target], or null for a static that grants no ability. */
        private fun aimed(ability: StaticAbility, target: GroupFilter): StaticAbility? = when (ability) {
            is GrantTriggeredAbility -> ability.copy(filter = target)
            is GrantActivatedAbility -> ability.copy(filter = target)
            else -> null
        }
    }

    private val ofSource = Predicate(SOURCE, plural = false, label = "the source")
    private val ofAttached = Predicate(ATTACHED, plural = false, label = "the attached permanent")

    // ---------------------------------------------------------------------------------------
    // Conditions whose subject is a permanent
    // ---------------------------------------------------------------------------------------

    /**
     * What a sentence says about the source's own state, spelled for a position: "it's untapped" after
     * the subject has been named, "~ is untapped" before.
     *
     * Every row is an `EntityMatches` on the source through a `Conditions` facade where one exists. The
     * counter thresholds are a `Compare` over the live count; the bare "a +1/+1 counter on it" is a
     * predicate, so the two never print each other's value.
     */
    private fun sourceStates(noun: String, copula: String): Phrase<Condition> {
        val adjectives = listOf(
            "untapped" to SdkConditions.SourceIsUntapped,
            "tapped" to SdkConditions.SourceIsTapped,
            "attacking" to SdkConditions.SourceIsAttacking,
            "blocking" to SdkConditions.SourceIsBlocking,
            "monstrous" to SdkConditions.SourceIsMonstrous,
            "renowned" to SdkConditions.SourceIsRenowned,
            "saddled" to SdkConditions.SourceIsSaddled,
            "suspected" to SdkConditions.SourceIsSuspected,
            "equipped" to SdkConditions.SourceMatches(GameObjectFilter.Any.equipped()),
            "enchanted" to SdkConditions.SourceMatches(GameObjectFilter.Any.enchanted()),
            "modified" to SourceIsModified,
        )
        val hasCounter = phrase<Condition>("$noun has {kind} counter on it", name = "$noun has a counter") {
            slot("kind", Primitives.singularCounterKind)
            build { SdkConditions.SourceHasCounter(it.value("kind")) }
            match { value ->
                val predicate = (value as? EntityMatches)?.filter?.statePredicates?.singleOrNull()
                val kind = (predicate as? StatePredicate.HasCounter)?.counterType ?: return@match null
                if (value != SdkConditions.SourceHasCounter(kind)) return@match null
                bind("kind" to kind)
            }
        }
        val hasCounters = phrase<Condition>("$noun has {n} or more {kind} counters on it", name = "$noun has counters") {
            slot("n", Cardinals.word)
            slot("kind", Primitives.counterKind)
            build { SdkConditions.SourceCounterCountAtLeast(it.value<CounterType>("kind"), it.int("n")) }
            match { value ->
                val compare = value as? Compare ?: return@match null
                val counted = (compare.left as? DynamicAmount.EntityProperty)?.numericProperty
                val kind = (counted as? EntityNumericProperty.CounterCount)?.counterType ?: return@match null
                val count = (compare.right as? DynamicAmount.Fixed)?.amount ?: return@match null
                if (!Cardinals.spellable(count)) return@match null
                if (value != SdkConditions.SourceCounterCountAtLeast(kind, count)) return@match null
                bind("n" to count, "kind" to kind)
            }
        }
        return oneOf(
            "the source's state, as $noun",
            adjectives.map { (word, condition) -> constant("$copula $word", condition) } +
                constant("$noun entered this turn", SdkConditions.SourceEnteredThisTurn) +
                hasCounter + hasCounters,
        )
    }

    /** The source's state as the *second* clause spells it. */
    private val itsState = sourceStates(noun = "it", copula = "it's")

    /** …and as the first does. */
    private val namedState = sourceStates(noun = Normalizer.SELF, copula = "${Normalizer.SELF} is")

    /**
     * "enchanted creature is red", "enchanted creature is a Human", "enchanted permanent is a creature" —
     * a fact about the permanent the source is attached to, in the only place Oracle prints one: in front.
     *
     * The filter behind "enchanted creature" keeps the noun's card type (`Creature.withColor`), as the
     * hand-written cards do; "legendary" is the exception they make, naming the supertype alone. An
     * Equipment's "equipped creature" arrives here as the same words, because normalization abstracts the
     * adjective, so the entity is `EnchantedPermanent` for both.
     */
    private val hostStates: Phrase<Condition> = run {
        val quality: Phrase<GameObjectFilter> = oneOf(
            "a quality of the attached creature",
            constant("legendary", GameObjectFilter.Any.legendary()),
            constant("attacking", GameObjectFilter.Creature.attacking()),
            constant("untapped", GameObjectFilter.Creature.untapped()),
            phrase("{color}", name = "the attached creature's colour") {
                slot("color", Primitives.color)
                build { GameObjectFilter.Creature.withColor(it.value("color")) }
                match { filter ->
                    val color: Color = filter.cardPredicates.filterIsInstance<CardPredicate.HasColor>().singleOrNull()
                        ?.color ?: return@match null
                    if (filter != GameObjectFilter.Creature.withColor(color)) return@match null
                    bind("color" to color)
                }
            },
            creatureType("a"),
            creatureType("an"),
        )
        fun host(noun: String, filter: Phrase<GameObjectFilter>): Phrase<Condition> =
            phrase("enchanted $noun is {quality}", name = "the attached $noun matches") {
                slot("quality", filter)
                build { SdkConditions.EnchantedPermanentMatches(it.value("quality")) }
                match { value ->
                    val matches = value as? EntityMatches ?: return@match null
                    if (value != SdkConditions.EnchantedPermanentMatches(matches.filter)) return@match null
                    bind("quality" to matches.filter)
                }
            }
        oneOf("the attached permanent's state", host("creature", quality), host("permanent", Filters.indefinite))
    }

    private fun creatureType(article: String): Phrase<GameObjectFilter> =
        phrase("$article {type}", name = "the attached creature's type, \"$article\"") {
            slot("type", Primitives.creatureSubtype)
            build { bindings ->
                val type = bindings.value<Subtype>("type")
                GameObjectFilter.Creature.withSubtype(type).takeIf { articleOf(type) == article }
            }
            match { filter ->
                val type = filter.cardPredicates.filterIsInstance<CardPredicate.HasSubtype>().singleOrNull()?.subtype
                    ?: return@match null
                if (filter != GameObjectFilter.Creature.withSubtype(type) || articleOf(type) != article) return@match null
                bind("type" to type)
            }
        }

    private fun articleOf(type: Subtype): String = if (type.value.first().lowercaseChar() in "aeiou") "an" else "a"

    // ---------------------------------------------------------------------------------------
    // The sentences
    // ---------------------------------------------------------------------------------------

    /** One gated sentence: a predicate slot, a condition slot, and the wrapper between them. */
    private fun sentence(
        template: String,
        name: String,
        predicate: Phrase<List<StaticAbility>>,
        condition: Phrase<Condition>,
        prints: Boolean = true,
        alsoSpelled: String? = null,
    ): Phrase<List<StaticAbility>> = phrase(template, name = name) {
        slot("pred", predicate)
        slot("cond", condition)
        if (alsoSpelled != null) alsoSpelled(alsoSpelled, name = "$name, condition first")
        build { gated(it.value("pred"), it.value("cond")) }
        match { abilities ->
            val (inner, shared) = ungated(abilities) ?: return@match null
            bind("pred" to inner, "cond" to shared)
        }
        canonical = prints
    }

    private val sourceSentences: List<Phrase<List<StaticAbility>>> = ofSource.stops.flatMap { (predicate, stop) ->
        val self = Normalizer.SELF
        val kind = if (stop.isEmpty()) ", quoted" else ""
        listOf(
            sentence(
                "$self {pred} as long as {cond}.", "the source under a condition$kind",
                predicate, Conditions.condition,
                alsoSpelled = "as long as {cond}, $self {pred}$stop",
            ),
            sentence("$self {pred} as long as {cond}.", "the source under its own state$kind", predicate, itsState),
            sentence(
                "as long as {cond}, it {pred}$stop", "the source under its own state, condition first$kind",
                predicate, namedState, prints = false,
            ),
        )
    }

    private val attachedSentences: List<Phrase<List<StaticAbility>>> = ofAttached.stops.flatMap { (predicate, stop) ->
        val kind = if (stop.isEmpty()) ", quoted" else ""
        listOf(
            sentence(
                "enchanted creature {pred} as long as {cond}.", "the attached creature under a condition$kind",
                predicate, Conditions.condition,
                alsoSpelled = "as long as {cond}, enchanted creature {pred}$stop",
            ),
            sentence(
                "as long as {cond}, it {pred}$stop", "the attached permanent under its own state$kind",
                predicate, hostStates,
            ),
        )
    }

    /**
     * The set an unconditional static applies to, or null for one this file does not wrap.
     *
     * A list of types rather than "anything [Statics.line] reads", because wrapping is not free for
     * every static: the engine looks through `ConditionalStaticAbility` per reader. These are the
     * families it does that for and hand-written cards wrap.
     */
    private fun affected(ability: StaticAbility): GroupFilter? = when (ability) {
        is ModifyStats -> ability.filter
        is GrantDynamicStats -> ability.filter
        is GrantKeyword -> ability.filter
        is GrantWard -> ability.filter
        is GrantTriggeredAbility -> ability.filter
        is GrantActivatedAbility -> ability.filter
        is CantBeBlocked -> ability.filter
        is CantBeBlockedBy -> ability.filter
        is CantBeBlockedByMoreThan -> ability.filter
        is CantAttack -> ability.filter
        is CantBlock -> ability.filter
        else -> null
    }

    /** "as long as ~ is untapped, creatures you control have hexproof." — see the class header. */
    private val groupSentence: Phrase<List<StaticAbility>> = sentence(
        "as long as {cond}, {pred}", "a group under a condition",
        lifted("a group's static abilities") { it == Scope.Battlefield },
        oneOf("a condition or the source's state", Conditions.condition, namedState),
    )

    /** [Statics.line] restricted to the subjects [accepts] names. */
    private fun lifted(name: String, accepts: (Scope) -> Boolean): Phrase<List<StaticAbility>> {
        fun reaches(abilities: List<StaticAbility>) =
            abilities.all { ability -> affected(ability)?.let { accepts(it.scope) } == true }
        return phrase("{line}", name = name) {
            slot("line", Statics.line)
            build { it.value<List<StaticAbility>>("line").takeIf(::reaches) }
            match { abilities -> if (reaches(abilities)) bind("line" to abilities) else null }
        }
    }

    /**
     * "Other creatures you control get +1/+1 as long as you've completed a dungeon." — the minority
     * order for a group, read and printed back condition-first.
     */
    private val trailingGroups: List<Phrase<List<StaticAbility>>> = run {
        fun <V> parameter(value: Phrase<V>, name: String): Phrase<Pair<V, Condition>> =
            phrase("{v} as long as {cond}", name = name) {
                slot("v", value)
                slot("cond", Conditions.condition)
                build { it.value<V>("v") to it.value<Condition>("cond") }
                match { (v, condition) -> bind("v" to v, "cond" to condition) }
            }
        val pumps = Statics.lordStatic<Pair<Pair<Int, Int>, Condition>, List<StaticAbility>>(
            "get", "a group gets, condition last",
            parameter = parameter(Primitives.statModifiers, "a pump and its condition"),
            ability = { (mod, condition), group -> gated(listOf(ModifyStats(mod.first, mod.second, group)), condition) },
            read = { null },
        )
        val grants = Statics.lordStatic<Pair<List<Keyword>, Condition>, List<StaticAbility>>(
            "have", "a group has keywords, condition last",
            parameter = parameter(Keywords.keywordRun, "keywords and their condition"),
            ability = { (run, condition), group -> gated(run.map { GrantKeyword(it, group) }, condition) },
            read = { null },
        )
        (pumps + grants).map { alternate(it) }
    }

    /**
     * "During your turn, ~ has first strike.", "During turns other than yours, …" — the two conditions
     * with a clause of their own. [Statics.line] is lifted for every subject but the source, whose
     * unconditional "~ has first strike." is a keyword line rather than a static.
     */
    private val turnSentences: List<Phrase<List<StaticAbility>>> = listOf(
        Triple("during your turn", "as long as it's your turn", SdkConditions.IsYourTurn),
        Triple("during turns other than yours", "as long as it's not your turn", SdkConditions.IsNotYourTurn),
    ).flatMap { (clause, spelledOut, turn) ->
        fun under(subject: String, kind: String, predicate: Phrase<List<StaticAbility>>): Phrase<List<StaticAbility>> =
            phrase("$clause, $subject{pred}", name = "$clause, $kind") {
                slot("pred", predicate)
                alsoSpelled("$spelledOut, $subject{pred}", name = "$spelledOut, $kind")
                build { gated(it.value("pred"), turn) }
                match { abilities ->
                    val (inner, condition) = ungated(abilities) ?: return@match null
                    if (condition == turn) bind("pred" to inner) else null
                }
            }
        ofSource.stops.map { (predicate, stop) ->
            val stopped = phrase<List<StaticAbility>>("{pred}$stop", name = "a stopped predicate$stop") {
                slot("pred", predicate)
                build { it.value<List<StaticAbility>>("pred") }
                match { bind("pred" to it) }
            }
            under("${Normalizer.SELF} ", if (stop.isEmpty()) "the source, quoted" else "the source", stopped)
        } + under("", "anything else", lifted("static abilities off the source") { it != Scope.Self })
    }

    /**
     * "As long as your devotion to black is less than five, ~ isn't a creature." — the Theros gods.
     *
     * Condition-first is its only printed order, so it is its own rule rather than a [Predicate] row,
     * which would print it last.
     */
    private val notACreature: Phrase<List<StaticAbility>> = sentence(
        "as long as {cond}, {pred}", "the source isn't a creature under a condition",
        constant<List<StaticAbility>>(
            "${Normalizer.SELF} isn't a creature.",
            listOf(RemoveCardType(CardType.CREATURE.name)),
        ),
        Conditions.condition,
    )

    /**
     * "As long as ~ is paired with another creature, each of those creatures gets +2/+2." — soulbond's
     * payoff (CR 702.95).
     *
     * A conditional sentence whose condition is *not* a condition in the model: `Scope.SoulbondPair` is
     * empty while the source is unpaired, so the statics carry the pairing themselves. "Both creatures
     * have …" is the same set in the plural, printed almost as often as the singular (11 to 13).
     */
    private val pairedSentences: List<Phrase<List<StaticAbility>>> = run {
        fun paired(subject: String, predicate: Predicate, prints: Boolean) = predicate.stops.map { (pred, stop) ->
            phrase<List<StaticAbility>>(
                "as long as ${Normalizer.SELF} is paired with another creature, $subject {pred}$stop",
                name = "a soulbond pair, $subject" + if (stop.isEmpty()) ", quoted" else "",
            ) {
                slot("pred", pred)
                build { it.value<List<StaticAbility>>("pred") }
                match { bind("pred" to it) }
                canonical = prints
            }
        }
        paired("each of those creatures", Predicate(PAIR, plural = false, label = "each of a pair"), prints = true) +
            paired("both creatures", Predicate(PAIR, plural = true, label = "both of a pair"), prints = false)
    }

    /** Every gated static sentence. Disjoint from [Statics.line], which wraps nothing it reads here. */
    val line: Phrase<List<StaticAbility>> = oneOf(
        "a conditional static ability",
        sourceSentences + attachedSentences + groupSentence + trailingGroups + turnSentences + notACreature +
            pairedSentences,
    )
}
