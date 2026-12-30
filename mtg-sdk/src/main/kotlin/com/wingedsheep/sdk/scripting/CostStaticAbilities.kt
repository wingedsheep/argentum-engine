package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Unified static ability that modifies spell or morph-activation costs.
 *
 * Replaces the old per-shape classes (`ReduceSpellCostBySubtype`,
 * `ReduceSpellColoredCostBySubtype`, `ReduceSpellCostByFilter`, `SpellCostReduction`,
 * `FaceDownSpellCostReduction`, `ReduceFirstSpellOfTypeColoredCost`,
 * `IncreaseSpellCostByFilter`, `IncreaseSpellCostByPlayerSpellsCast`,
 * `IncreaseMorphCost`).
 *
 * @property target Which spells/costs the modifier applies to.
 * @property modification How the cost is changed (reduce/increase, generic/colored, fixed/dynamic).
 * @property gating Optional extra restriction (e.g. only the first matching spell each turn).
 * @property castUsing Scopes the modifier to casts that pay this keyword's alternative cost
 *   (CR 118.9) — "Dash costs you pay cost {2} less" is `castUsing = Keyword.DASH` (Warbringer).
 *   The modifier then never touches the same spell cast for its mana cost or another alternative
 *   cost. `null` (default) applies whichever cost the cast pays. Honoured for [Keyword.DASH],
 *   [Keyword.BLITZ] and [Keyword.FLASHBACK]; it's an axis rather than a [CostGating] because a
 *   gate decides *whether* a matching spell is discounted from game state, while this names which
 *   of the spell's costs the text modifies — so it composes with any gate.
 * @property optionalCost Scopes the modifier to the mana of the optional additional cost declared
 *   under this slot (CR 601.2f): "Buyback costs cost {2} less" is `optionalCost =
 *   ChoiceSlot.BOUGHT_BACK` (Memory Crystal). The rest of the spell's cost is never touched, however
 *   much of the reduction the optional cost can't absorb.
 *
 * A [ProjectedStaticAbility], so a [GrantStaticAbility] can hand it to other permanents — Jubilant
 * Skybonder's "creatures you control with flying have 'Spells your opponents cast that target this
 * creature cost {2} more to cast'". Each holder's granted instance is its own modifier, read
 * relative to the holder: a spell targeting two such creatures costs {4} more.
 */
@SerialName("ModifySpellCost")
@Serializable
data class ModifySpellCost(
    val target: SpellCostTarget,
    val modification: CostModification,
    val gating: CostGating = CostGating.None,
    /** Optional additional life payment elected once per instance while announcing the spell. */
    val optionalLifePayment: Int? = null,
    val castUsing: com.wingedsheep.sdk.core.Keyword? = null,
    val optionalCost: ChoiceSlot? = null,
) : ProjectedStaticAbility {
    init {
        require(modification !is CostModification.MinimumMana ||
            (optionalLifePayment == null && target != SpellCostTarget.MorphActivation)) {
            "A minimum applies to a spell's total mana cost, after optional payments"
        }
        require(optionalLifePayment == null || optionalLifePayment > 0)
        require(castUsing == null || castUsing in CAST_USING_KEYWORDS) {
            "castUsing must be one of $CAST_USING_KEYWORDS, was $castUsing"
        }
        require(castUsing == null || target !is SpellCostTarget.FaceDownYouCast && target != SpellCostTarget.MorphActivation) {
            "castUsing scopes a spell's alternative cost; face-down and morph costs have none"
        }
        require(castUsing == null || optionalLifePayment == null && modification !is CostModification.IncreaseLife) {
            "castUsing scopes the mana of an alternative cost; life payments aren't priced per cast mode"
        }
        require(optionalCost == null || optionalCost in OPTIONAL_COST_NAMES) {
            "optionalCost must be one of ${OPTIONAL_COST_NAMES.keys}, was $optionalCost"
        }
        require(optionalCost == null || modification is CostModification.ReduceGeneric && gating == CostGating.None &&
            castUsing == null && optionalLifePayment == null &&
            (target is SpellCostTarget.AnyCaster || target is SpellCostTarget.YouCast || target is SpellCostTarget.OpponentsCast)) {
            "optionalCost takes an ungated ReduceGeneric over spells you, your opponents or any player casts"
        }
    }

    companion object {
        /** The alternative-cost keywords the engine prices a [castUsing] modifier against. */
        val CAST_USING_KEYWORDS: Set<com.wingedsheep.sdk.core.Keyword> = setOf(
            com.wingedsheep.sdk.core.Keyword.DASH,
            com.wingedsheep.sdk.core.Keyword.BLITZ,
            com.wingedsheep.sdk.core.Keyword.FLASHBACK,
        )

        /** The optional additional costs an [optionalCost] modifier can name, as Oracle text spells them. */
        val OPTIONAL_COST_NAMES: Map<ChoiceSlot, String> = mapOf(ChoiceSlot.BOUGHT_BACK to "Buyback")
    }

    /**
     * This modifier, applying only while [condition] holds: the condition goes into [gating], next to
     * one already there. A [ConditionalStaticAbility] around the modifier would hide it — a cost is
     * priced from the modifiers themselves, never from the layer system — so that wrapper rejects it.
     */
    fun onlyIf(condition: Condition): ModifySpellCost = copy(
        gating = when (val existing = gating) {
            CostGating.None -> CostGating.OnlyIf(condition)
            is CostGating.OnlyIf -> {
                // "You" in [condition] is the modifier's controller, so it can't share a slot with a
                // condition read from the caster's seat.
                require(!existing.conditionFromCaster) {
                    "A condition cannot join a ModifySpellCost gate that is read from the caster"
                }
                val conditions = (existing.condition as? AllConditions)?.conditions ?: listOf(existing.condition)
                CostGating.OnlyIf(AllConditions(conditions + condition))
            }
            // Holds a count, not a condition, so the two can't be merged into one slot.
            is CostGating.NthOfTypePerTurn -> throw IllegalArgumentException(
                "A condition cannot join a ModifySpellCost that already uses NthOfTypePerTurn gating"
            )
        }
    )

    override val description: String = buildDescription()

    private fun buildDescription(): String {
        castUsing?.let { return describeCastUsing(it) }
        optionalCost?.let { return describeOptionalCost(it) }
        // Only the Nth-of-type gate rephrases the subject as a single spell ("The second spell ...").
        // A conditional (OnlyIf) gate leaves the subject plural and tacks the condition on at the end.
        val nthGating = gating as? CostGating.NthOfTypePerTurn
        val declared = nthGating?.declaredCost?.let { "${it.name.lowercase().replace('_', ' ')} " } ?: ""
        val gate = if (nthGating != null) "The ${ordinal(nthGating.n)} $declared" else ""
        // A gated description ("The Nth ...") refers to a single spell, so phrase it in the singular.
        val noun = if (nthGating != null) "spell" else "spells"
        val subject = when (target) {
            SpellCostTarget.SelfCast -> "This spell"
            is SpellCostTarget.YouCast -> "${filterAdjective(target.filter)}$noun you cast"
            is SpellCostTarget.AnyCaster -> "${filterAdjective(target.filter)}$noun"
            is SpellCostTarget.OpponentsCast -> "${filterAdjective(target.filter)}$noun your opponents cast"
            is SpellCostTarget.PlayerCasts -> "${filterAdjective(target.filter)}$noun ${target.player.description} casts"
            is SpellCostTarget.OpponentsCastTargeting ->
                "Spells your opponents cast that target " + describeTargeting(target)
            is SpellCostTarget.OpponentsCastFromZones ->
                "Spells your opponents cast from ${describeZones(target.zones)}"
            is SpellCostTarget.YouCastFromZones ->
                "Spells you cast from ${describeZones(target.zones)}"
            SpellCostTarget.FaceDownYouCast -> "Face-down creature $noun you cast"
            SpellCostTarget.MorphActivation -> "All morph costs"
        }
        val verb = when (modification) {
            is CostModification.ReduceGeneric -> "cost {${modification.amount}} less to cast"
            is CostModification.ReduceGenericBy -> "cost {X} less to cast, where X is ${modification.source.description}"
            is CostModification.ReduceColored -> "cost ${modification.symbols} less to cast"
            is CostModification.ReduceColoredPerUnit ->
                "cost ${modification.symbols} less to cast for each ${modification.countSource.description}"
            is CostModification.ReduceColoredIfAnyTargetMatches ->
                "cost ${modification.symbols} less to cast if it targets ${modification.filter.description}"
            is CostModification.IncreaseGeneric -> "cost {${modification.amount}} more"
            is CostModification.IncreaseGenericBy ->
                "cost {X} more to cast, where X is ${fromCasterPerspective(modification.source.description)}"
            is CostModification.IncreaseColored -> "cost ${modification.symbols} more to cast"
            is CostModification.IncreaseManaPerUnit ->
                "cost ${modification.symbols} more to cast for each ${modification.countSource.description}"
            is CostModification.IncreaseGenericPerOtherSpellThisTurn ->
                "cost {${modification.amountPerSpell}} more to cast for each other spell that player has cast this turn"
            is CostModification.IncreaseGenericIfAnyTargetMatches ->
                "cost {${modification.amount}} more to cast if it targets ${modification.filter.description}"
            is CostModification.MinimumMana -> "cost at least ${modification.amount} mana to cast"
            is CostModification.IncreaseLife -> "cost an additional ${modification.amount} life to cast"
        }
        val perTurn = if (nthGating != null) " each turn" else ""
        // The gated subject is singular, so make the verb agree ("cost" -> "costs").
        val agreedVerb = if (nthGating != null) verb.replaceFirst("cost ", "costs ") else verb
        val prefix = if (gate.isNotEmpty()) gate + subject.replaceFirstChar { it.lowercase() } else subject
        val conditionSuffix = when (val g = gating) {
            is CostGating.OnlyIf -> " ${g.condition.description}"
            else -> ""
        }
        return "$prefix $agreedVerb$perTurn$conditionSuffix" +
            (optionalLifePayment?.let { " if you pay an additional $it life" } ?: "")
    }

    /**
     * Re-person a [CostReductionSource] description for a tax that isn't aimed at its own
     * controller.
     *
     * Every source phrases itself from the *reducing* player's point of view ("the number of
     * artifacts you control") because a reduction is always something you give yourself. An
     * increase pointed at [SpellCostTarget.AnyCaster] or at opponents taxes whoever casts the
     * spell, so "you" names the wrong player — Hum of the Radix reads "for each artifact **its
     * controller** controls". Rewriting the possessive here keeps that in one place instead of
     * giving all thirty sources a second-person twin they would otherwise never use.
     */
    private fun fromCasterPerspective(sourceDescription: String): String =
        when (target) {
            is SpellCostTarget.AnyCaster,
            is SpellCostTarget.OpponentsCast,
            is SpellCostTarget.OpponentsCastTargeting,
            is SpellCostTarget.OpponentsCastFromZones,
            is SpellCostTarget.PlayerCasts ->
                sourceDescription
                    .replace("you control", "its controller controls")
                    .replace("you own", "its controller owns")
                    .replace("your ", "its controller's ")
            else -> sourceDescription
        }

    // "Buyback costs cost {2} less", "Buyback costs you pay cost {2} less".
    private fun describeOptionalCost(slot: ChoiceSlot): String {
        val payer = when (target) {
            is SpellCostTarget.YouCast -> " you pay"
            is SpellCostTarget.OpponentsCast -> " your opponents pay"
            else -> ""
        }
        val amount = (modification as? CostModification.ReduceGeneric)?.amount
        return "${OPTIONAL_COST_NAMES[slot]} costs$payer cost {$amount} less"
    }

    // "Dash costs you pay cost {2} less" — the alternative cost is the subject, paid by the caster.
    private fun describeCastUsing(keyword: com.wingedsheep.sdk.core.Keyword): String {
        val payer = when (target) {
            SpellCostTarget.SelfCast, is SpellCostTarget.YouCast, is SpellCostTarget.YouCastFromZones -> "you pay"
            is SpellCostTarget.OpponentsCast, is SpellCostTarget.OpponentsCastTargeting,
            is SpellCostTarget.OpponentsCastFromZones -> "your opponents pay"
            is SpellCostTarget.PlayerCasts -> "${target.player.description} pays"
            else -> "players pay"
        }
        val change = when (val m = modification) {
            is CostModification.ReduceGeneric -> "{${m.amount}} less"
            is CostModification.MinimumMana -> "at least ${m.amount} mana"
            is CostModification.IncreaseGeneric -> "{${m.amount}} more"
            is CostModification.ReduceColored -> "${m.symbols} less"
            is CostModification.IncreaseColored -> "${m.symbols} more"
            is CostModification.ReduceGenericBy -> "{X} less, where X is ${m.source.description}"
            is CostModification.IncreaseGenericBy -> "{X} more, where X is ${m.source.description}"
            else -> "a modified amount"
        }
        val conditionSuffix = (gating as? CostGating.OnlyIf)?.let { " ${it.condition.description}" } ?: ""
        return "${keyword.displayName} costs $payer cost $change$conditionSuffix"
    }

    // "that target you or a permanent you control": with a player alongside, a battlefield group
    // reads as one member ("a permanent you control"), as Oracle prints it.
    private fun describeTargeting(target: SpellCostTarget.OpponentsCastTargeting): String {
        val player = target.targetPlayer ?: return target.targetFilter.description
        val group = target.targetFilter
        val member = if (group.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Battlefield) {
            val noun = group.baseFilter.singularPermanentDescription
            (if (noun.first().lowercaseChar() in "aeiou") "an " else "a ") + noun
        } else group.description
        return "${player.description} or $member"
    }

    // A filter that narrows nothing (e.g. GameObjectFilter.Any) describes itself as "card", which
    // reads wrong as an adjective ("the second card spell you cast"). Emit no adjective in that case
    // so the unconstrained form is just "spell(s)".
    private fun filterAdjective(filter: GameObjectFilter): String {
        val desc = filter.description
        return if (desc.isBlank() || desc == "card") "" else "$desc "
    }

    // Phrase a set of cast-from zones the way the oracle text reads — "graveyards or from exile".
    private fun describeZones(zones: Set<com.wingedsheep.sdk.core.Zone>): String {
        val parts = zones.toList().sortedBy { it.ordinal }.map { zone ->
            when (zone) {
                com.wingedsheep.sdk.core.Zone.GRAVEYARD -> "graveyards"
                com.wingedsheep.sdk.core.Zone.EXILE -> "exile"
                else -> zone.displayName
            }
        }
        return when (parts.size) {
            0 -> ""
            1 -> parts[0]
            else -> parts.dropLast(1).joinToString(", ") + " or from " + parts.last()
        }
    }

    private fun ordinal(n: Int): String = when (n) {
        1 -> "first"
        2 -> "second"
        3 -> "third"
        4 -> "fourth"
        5 -> "fifth"
        else -> {
            val suffix = when {
                n % 100 in 11..13 -> "th"
                n % 10 == 1 -> "st"
                n % 10 == 2 -> "nd"
                n % 10 == 3 -> "rd"
                else -> "th"
            }
            "$n$suffix"
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newTarget = target.applyTextReplacement(replacer)
        val newModification = modification.applyTextReplacement(replacer)
        val newGating = gating.applyTextReplacement(replacer)
        return if (newTarget !== target || newModification !== modification || newGating !== gating)
            copy(target = newTarget, modification = newModification, gating = newGating) else this
    }
}

/**
 * What the [ModifySpellCost] applies to.
 */
@Serializable
sealed interface SpellCostTarget {
    /** Identity by default; cases holding a filter override to recurse. */
    fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget = this

    /** Self-reduction on the spell card itself — applies when this card is cast. */
    @SerialName("SelfCast")
    @Serializable
    data object SelfCast : SpellCostTarget {
    }

    /** Spells the source's controller casts that match the filter. */
    @SerialName("YouCast")
    @Serializable
    data class YouCast(val filter: GameObjectFilter) : SpellCostTarget {
        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** Spells matching the filter cast by any player (global tax effect). */
    @SerialName("AnyCaster")
    @Serializable
    data class AnyCaster(val filter: GameObjectFilter) : SpellCostTarget {
        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Spells matching [filter] cast by an **opponent** of the source's controller, from any zone —
     * "Noncreature spells your opponents cast cost {1} more to cast" (Thalia, the Survivor).
     *
     * The opponent-only half of [AnyCaster]: the source's own controller is never taxed. Narrower
     * siblings add a second axis on top of "an opponent cast it" — [OpponentsCastFromZones] (where
     * the spell was cast from) and [OpponentsCastTargeting] (what it targets). Being a tax, it also
     * applies to alternative costs (CR 118.9d), so the cost calculator's alternative-base path reads
     * it alongside [AnyCaster].
     */
    @SerialName("OpponentsCast")
    @Serializable
    data class OpponentsCast(val filter: GameObjectFilter = GameObjectFilter.Any) : SpellCostTarget {
        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Spells the source's controller casts **from one of [zones]**, matching [filter]
     * (default: any spell). The you-cast analogue of [OpponentsCastFromZones].
     *
     * Used for Doc Aurlock, Grizzled Genius ("Spells you cast from your graveyard or from
     * exile cost {2} less to cast") via
     * `YouCastFromZones(setOf(Zone.GRAVEYARD, Zone.EXILE))` paired with
     * [CostModification.ReduceGeneric]. The cost calculator matches it only when the casting
     * player controls the source and the spell is being cast from one of the named zones.
     */
    @SerialName("YouCastFromZones")
    @Serializable
    data class YouCastFromZones(
        val zones: Set<com.wingedsheep.sdk.core.Zone>,
        val filter: GameObjectFilter = GameObjectFilter.Any,
    ) : SpellCostTarget {
        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Spells opponents of the source's controller cast that target one or more
     * permanents matching [targetFilter] relative to the source, or the player [targetPlayer] names.
     *
     * The filter is a [GroupFilter] so callers can express:
     *   - `GroupFilter.source()` — "this permanent" (Terror of the Peaks, Sphinx of New Prahv, ...)
     *   - `GroupFilter.AllCreaturesYouControl` — "creatures you control" (Kasmina, Kopala, ...)
     *   - `GroupFilter(GameObjectFilter.Creature.youControl().withKeyword(Keyword.FLYING))`
     *     — "flying creatures you control" (Jubilant Skybonder)
     *
     * [targetPlayer] widens the match to a player target: "spells your opponents cast that target
     * **you** or a permanent you control" (Monastery Siege) is `targetPlayer = Player.You` over
     * `GroupFilter.AllPermanentsYouControl`. It is read relative to the source — [Player.You] is the
     * source's controller, [Player.EnchantedPlayer] / [Player.ChosenPlayer] / [Player.ChosenOpponent]
     * the player the source names. Still once per spell, however many matching targets it has.
     * `null` (default) matches permanents only.
     *
     * Pair with [CostModification.IncreaseGeneric] for "{N} more" cards (Sphinx of New Prahv,
     * Boreal Elemental, Charix, ...) or [CostModification.IncreaseLife] for "N life to cast"
     * (Terror of the Peaks).
     */
    @SerialName("OpponentsCastTargeting")
    @Serializable
    data class OpponentsCastTargeting(
        val targetFilter: GroupFilter,
        val targetPlayer: Player? = null,
    ) : SpellCostTarget {
        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = targetFilter.applyTextReplacement(replacer)
            return if (newFilter !== targetFilter) copy(targetFilter = newFilter) else this
        }
    }

    /**
     * Spells opponents of the source's controller cast **from one of [zones]**, matching [filter]
     * (default: any spell). The zone-of-cast analogue of [OpponentsCastTargeting].
     *
     * Used for Aven Interrupter ("Spells your opponents cast from graveyards or from exile cost
     * {2} more to cast") via `OpponentsCastFromZones(setOf(Zone.GRAVEYARD, Zone.EXILE))` paired
     * with [CostModification.IncreaseGeneric]. The cost calculator matches it only when the
     * casting player is an opponent of the source's controller and the spell is being cast from
     * one of the named zones.
     */
    @SerialName("OpponentsCastFromZones")
    @Serializable
    data class OpponentsCastFromZones(
        val zones: Set<com.wingedsheep.sdk.core.Zone>,
        val filter: GameObjectFilter = GameObjectFilter.Any,
    ) : SpellCostTarget {
        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Spells matching [filter] cast by the one player [player] names relative to the source —
     * "Spells with the chosen name enchanted player casts cost {2} more to cast" (Curse of Silence,
     * [Player.EnchantedPlayer]).
     *
     * [player] must resolve to a single player recorded on the source:
     * [Player.EnchantedPlayer] (the player the source Aura is attached to),
     * [Player.ChosenOpponent] or [Player.ChosenPlayer] (the player chosen as the source entered).
     * Any other reference is rejected — "you" and "your opponents" are [YouCast] and
     * [OpponentsCast]. A source that doesn't currently name a player taxes nobody.
     */
    @SerialName("PlayerCasts")
    @Serializable
    data class PlayerCasts(
        val player: Player,
        val filter: GameObjectFilter = GameObjectFilter.Any,
    ) : SpellCostTarget {
        init {
            require(player == Player.EnchantedPlayer || player == Player.ChosenOpponent || player == Player.ChosenPlayer) {
                "PlayerCasts names a source-recorded player (EnchantedPlayer, ChosenOpponent, ChosenPlayer), not $player"
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): SpellCostTarget {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** Face-down (morph) creature spells the source's controller casts. */
    @SerialName("FaceDownYouCast")
    @Serializable
    data object FaceDownYouCast : SpellCostTarget {
    }

    /** The morph (turn face-up) activated cost, applied globally. */
    @SerialName("MorphActivation")
    @Serializable
    data object MorphActivation : SpellCostTarget {
    }
}

/**
 * How a spell's cost is modified.
 */
@Serializable
sealed interface CostModification {
    fun applyTextReplacement(replacer: TextReplacer): CostModification = this

    /** Reduce generic mana by a fixed amount. */
    @SerialName("ReduceGeneric")
    @Serializable
    data class ReduceGeneric(val amount: Int) : CostModification

    /** Reduce generic mana by a dynamic amount sourced from the game state. */
    @SerialName("ReduceGenericBy")
    @Serializable
    data class ReduceGenericBy(val source: CostReductionSource) : CostModification {
        override fun applyTextReplacement(replacer: TextReplacer): CostModification {
            val newSource = source.applyTextReplacement(replacer)
            return if (newSource !== source) copy(source = newSource) else this
        }
    }

    /**
     * Remove specific colored mana symbols from the cost (e.g. `"{W}{B}"`).
     * Excess that cannot match is silently dropped (does NOT overflow to generic).
     */
    @SerialName("ReduceColored")
    @Serializable
    data class ReduceColored(val symbols: String) : CostModification

    /**
     * Remove `symbols` per unit of [countSource]. Excess overflows to generic reduction
     * (e.g. Eluge: "{U} less for each flood-counter land you control").
     */
    @SerialName("ReduceColoredPerUnit")
    @Serializable
    data class ReduceColoredPerUnit(
        val symbols: String,
        val countSource: CostReductionSource,
    ) : CostModification {
        override fun applyTextReplacement(replacer: TextReplacer): CostModification {
            val newCountSource = countSource.applyTextReplacement(replacer)
            return if (newCountSource !== countSource) copy(countSource = newCountSource) else this
        }
    }

    /**
     * Remove specific colored mana [symbols] from the cost if the spell targets any object
     * matching [filter]. The colored analogue of
     * [CostReductionSource.FixedIfAnyTargetMatches] (which only reduces generic), and the
     * reduction counterpart of [IncreaseGenericIfAnyTargetMatches].
     *
     * Used for cards like Brush Off ("This spell costs {1}{U} less to cast if it targets an
     * instant or sorcery spell") — pair this `{U}` reduction with a
     * `ReduceGenericBy(FixedIfAnyTargetMatches(1, filter))` for the `{1}` so both halves apply
     * together once a matching target is chosen.
     *
     * At cast resolution, the reduction applies if any of the spell's chosen targets match.
     * Like [CostReductionSource.FixedIfAnyTargetMatches], excess that cannot match is silently
     * dropped (does NOT overflow to generic).
     */
    @SerialName("ReduceColoredIfAnyTargetMatches")
    @Serializable
    data class ReduceColoredIfAnyTargetMatches(
        val symbols: String,
        val filter: GameObjectFilter,
    ) : CostModification {
        override fun applyTextReplacement(replacer: TextReplacer): CostModification {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Raise the mana in a spell's total cost to at least [amount] after all increases and
     * reductions. [IncreaseGeneric] and [IncreaseGenericBy] both add to the cost before
     * reductions and cannot inspect the resulting total. Multiple minima take the greatest.
     */
    @SerialName("MinimumMana")
    @Serializable
    data class MinimumMana(val amount: Int) : CostModification {
        init { require(amount >= 0) }
    }

    /** Increase generic mana by a fixed amount (tax effect). */
    @SerialName("IncreaseGeneric")
    @Serializable
    data class IncreaseGeneric(val amount: Int) : CostModification

    /**
     * Increase generic mana by a dynamic amount sourced from the game state — the tax mirror of
     * [ReduceGenericBy], reading the same [CostReductionSource] vocabulary.
     *
     * Used for Hum of the Radix ("Each artifact spell costs {1} more to cast for each artifact its
     * controller controls") as
     * `IncreaseGenericBy(CostReductionSource.ArtifactsYouControl)`.
     *
     * The source is evaluated against the **casting** player, exactly as it is on the reduction
     * side. That is what makes "its controller controls" work without a second vocabulary: paired
     * with [SpellCostTarget.AnyCaster] the counted permanents are the taxed player's, not the
     * taxing permanent's controller's.
     */
    @SerialName("IncreaseGenericBy")
    @Serializable
    data class IncreaseGenericBy(val source: CostReductionSource) : CostModification {
        override fun applyTextReplacement(replacer: TextReplacer): CostModification {
            val newSource = source.applyTextReplacement(replacer)
            return if (newSource !== source) copy(source = newSource) else this
        }
    }

    /**
     * Add specific colored mana symbols to the cost (e.g. `"{W}"`), a colored tax effect.
     * Used for the Invasion "Leech" creatures ("White spells you cast cost {W} more to cast").
     */
    @SerialName("IncreaseColored")
    @Serializable
    data class IncreaseColored(val symbols: String) : CostModification

    /**
     * Add [symbols] — generic and colored alike — to the cost once per unit of [countSource]: the
     * per-unit tax, reading the same [CostReductionSource] vocabulary as [ReduceColoredPerUnit].
     *
     * Used for strive and its kin, whose printed tax is one mana cost per target beyond the first:
     * Officious Interrogation ("{W}{U} more ... for each target beyond the first") as
     * `IncreaseManaPerUnit("{W}{U}", CostReductionSource.ChosenTargets(beyond = 1))`, Ajani's
     * Presence ("{2}{W} more ...") as `IncreaseManaPerUnit("{2}{W}", ...)`. The generic part of
     * [symbols] adds to the generic total and each colored symbol is appended, so one modifier
     * carries the whole printed tax (a purely generic one still reads as [IncreaseGenericBy]).
     *
     * Unlike the reduction side there is no overflow question: added symbols always land, so a
     * count of N simply adds N copies of [symbols].
     */
    @SerialName("IncreaseManaPerUnit")
    @Serializable
    data class IncreaseManaPerUnit(
        val symbols: String,
        val countSource: CostReductionSource,
    ) : CostModification {
        override fun applyTextReplacement(replacer: TextReplacer): CostModification {
            val newCountSource = countSource.applyTextReplacement(replacer)
            return if (newCountSource !== countSource) copy(countSource = newCountSource) else this
        }
    }

    /**
     * Damping-Sphere-style scaling tax: increase by `amountPerSpell` for each spell
     * the casting player has already cast this turn.
     */
    @SerialName("IncreaseGenericPerOtherSpellThisTurn")
    @Serializable
    data class IncreaseGenericPerOtherSpellThisTurn(
        val amountPerSpell: Int = 1,
    ) : CostModification

    /**
     * Increase generic mana by a fixed amount if the spell targets any object matching
     * the filter. The increase analogue of
     * [CostReductionSource.FixedIfAnyTargetMatches]; used for cards like Dragon's Prey
     * ("This spell costs {2} more to cast if it targets a Dragon").
     *
     * At cast resolution, the increase applies if any of the spell's chosen targets match.
     * For affordability enumeration (before targets are chosen) the increase is treated as
     * NOT applying, since the minimum possible cost is achieved by targeting something the
     * filter doesn't match.
     */
    @SerialName("IncreaseGenericIfAnyTargetMatches")
    @Serializable
    data class IncreaseGenericIfAnyTargetMatches(
        val amount: Int,
        val filter: GameObjectFilter,
    ) : CostModification {
        override fun applyTextReplacement(replacer: TextReplacer): CostModification {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Pay [amount] additional life as part of the casting cost (CR 601.2f).
     * Validated at cast time; the spell never reaches the stack if the caster
     * cannot pay. Currently only meaningful when paired with
     * [SpellCostTarget.OpponentsCastTargeting] (Terror of the Peaks).
     */
    @SerialName("IncreaseLife")
    @Serializable
    data class IncreaseLife(val amount: Int) : CostModification
}

/**
 * Optional gating restriction layered on top of [SpellCostTarget].
 */
@Serializable
sealed interface CostGating : TextReplaceable<CostGating> {
    /** No extra restriction — the modifier applies to every matching cast. */
    @SerialName("None")
    @Serializable
    data object None : CostGating

    /**
     * Modifier applies only when the matching spell being cast is the Nth such spell the casting
     * player has cast this turn (1-indexed; counts itself). Use `n = 1` for "the first ... each
     * turn" (e.g. Eluge) and `n = 2` for Uthros Psionicist's "the second spell you cast each turn
     * costs {2} less to cast".
     *
     * [declaredCost] narrows "such spell" to casts that declared that optional additional cost
     * (CR 601.2b) — `ChoiceSlot.KICKED` is Vine Gecko's "the first **kicked** spell you cast each
     * turn costs {1} less to cast". The spell being priced must declare it, and only earlier casts
     * this turn that declared it count toward N — including ones cast before the modifier's source
     * was on the battlefield. `null` (default) ignores optional costs entirely.
     */
    @SerialName("NthOfTypePerTurn")
    @Serializable
    data class NthOfTypePerTurn(val n: Int, val declaredCost: ChoiceSlot? = null) : CostGating

    /**
     * Modifier applies only while [condition] holds at cast time. "You" in the condition is the
     * modifier's controller: the controller of the permanent or emblem it's printed on, or the
     * casting player for a [SpellCostTarget.SelfCast] modifier (the card *is* the spell). So
     * player-scoped conditions ("during your turn", "if you've cast another spell this turn",
     * "if your opponents control three or more creatures") read the right player even when the
     * modifier taxes someone else's spells — Paladin Class's "spells your opponents cast during
     * your turn cost {1} more" is `OpponentsCast(Any)` gated by `OnlyIf(IsYourTurn)`.
     *
     * Gates the *entire* modification, so it composes with any [CostModification] — including the
     * dynamic per-unit reductions ([CostModification.ReduceGenericBy]) that a fixed-amount source
     * cannot express. This is the home for "During your turn, ..." cost effects such as
     * Temur Battlecrier; for a fixed conditional reduction pair it with [CostModification.ReduceGeneric]
     * (e.g. Mental Modulation: `ReduceGeneric(1)` gated by `OnlyIf(IsYourTurn)`).
     */
    @SerialName("OnlyIf")
    @Serializable
    data class OnlyIf(
        val condition: Condition,
        /**
         * Read "you" in [condition] as the player casting the spell instead: "each spell costs {3}
         * more to cast except during its controller's turn" (Defense Grid).
         */
        val conditionFromCaster: Boolean = false
    ) : CostGating {
        override fun applyTextReplacement(replacer: TextReplacer): CostGating {
            val newCondition = condition.applyTextReplacement(replacer)
            return if (newCondition !== condition) copy(condition = newCondition) else this
        }
    }
}

/**
 * Sources for cost reduction amounts.
 */
@Serializable
sealed interface CostReductionSource : TextReplaceable<CostReductionSource> {
    val description: String

    /** Number of the colors chosen by the modifier's source that the spell has. */
    @SerialName("ChosenColorsOfSpell")
    @Serializable
    data object ChosenColorsOfSpell : CostReductionSource {
        override val description: String = "the number of chosen colors this spell is"
    }

    /**
     * Vivid - reduces cost by number of colors among permanents you control.
     */
    @SerialName("ColorsAmongPermanentsYouControl")
    @Serializable
    data object ColorsAmongPermanentsYouControl : CostReductionSource {
        override val description: String = "the number of colors among permanents you control"
    }

    /**
     * Reduces cost by a fixed amount.
     */
    @SerialName("Fixed")
    @Serializable
    data class Fixed(val amount: Int) : CostReductionSource {
        override val description: String = "$amount"
    }

    /**
     * Reduces cost by your speed, 0–4 (CR 702.179) — "Noncreature spells you cast cost {X} less to
     * cast, where X is your speed" (Samut, the Driving Force).
     *
     * "No speed" reads as 0 (CR 702.179f), so there is no has-speed distinction to make here: a
     * player who never started their engines simply gets no reduction. Speed is per-player and never
     * pooled in team games, so this always reads the *casting* player's speed.
     */
    @SerialName("YourSpeed")
    @Serializable
    data object YourSpeed : CostReductionSource {
        override val description: String = "your speed"
    }

    /**
     * Reads the spell's own history if it is one of the modifier controller's commanders.
     * [Dynamic] can count all commanders but cannot identify the particular spell being priced.
     * [ChosenTargets] sees that spell's targets, not its identity.
     */
    @SerialName("CommanderSpellCasts")
    @Serializable
    data object CommanderSpellCasts : CostReductionSource {
        override val description: String = "each time your commander has been cast from the command zone this game"
    }

    /**
     * Reduces cost by number of creatures you control.
     */
    @SerialName("CreaturesYouControl")
    @Serializable
    data object CreaturesYouControl : CostReductionSource {
        override val description: String = "the number of creatures you control"
    }

    /**
     * Reduces cost by total power of creatures you control.
     * Used for Ghalta, Primal Hunger.
     */
    @SerialName("TotalPowerYouControl")
    @Serializable
    data object TotalPowerYouControl : CostReductionSource {
        override val description: String = "the total power of creatures you control"
    }

    /**
     * Reduces cost by number of artifacts you control.
     * Used for Affinity for artifacts.
     */
    @SerialName("ArtifactsYouControl")
    @Serializable
    data object ArtifactsYouControl : CostReductionSource {
        override val description: String = "the number of artifacts you control"
    }

    /**
     * Reduces cost by a fixed amount if you control a permanent matching the filter.
     * Used for cards like Academy Journeymage ("This spell costs {1} less to cast if you control a Wizard").
     * Returns the fixed amount if any controlled permanent matches, otherwise 0.
     */
    @SerialName("FixedIfControlFilter")
    @Serializable
    data class FixedIfControlFilter(val amount: Int, val filter: GameObjectFilter) : CostReductionSource {
        override val description: String = "$amount if you control a permanent matching ${filter.description}"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by 1 for each card in your graveyard matching the filter.
     * Used for Eddymurk Crab ("This spell costs {1} less to cast for each instant and sorcery card in your graveyard").
     *
     * @property filter The filter that graveyard cards must match to count toward the reduction
     * @property amountPerCard The amount of generic mana reduced per matching card (typically 1)
     */
    @SerialName("CardsInGraveyardMatchingFilter")
    @Serializable
    data class CardsInGraveyardMatchingFilter(
        val filter: GameObjectFilter,
        val amountPerCard: Int = 1
    ) : CostReductionSource {
        override val description: String = "the number of ${filter.description} cards in your graveyard"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by 1 for each card you own in exile and in your graveyard matching the filter.
     * Used for Huskburster Swarm ("costs {1} less for each creature card you own in exile and in your graveyard").
     *
     * @property filter The filter that cards must match to count toward the reduction
     * @property amountPerCard The amount of generic mana reduced per matching card (typically 1)
     */
    @SerialName("CardsInGraveyardAndExileMatchingFilter")
    @Serializable
    data class CardsInGraveyardAndExileMatchingFilter(
        val filter: GameObjectFilter,
        val amountPerCard: Int = 1
    ) : CostReductionSource {
        override val description: String = "the number of ${filter.description} cards you own in exile and in your graveyard"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by number of permanents you control matching a filter that have a specific counter.
     * Used for Eluge: "costs {U} less for each land you control with a flood counter on it."
     *
     * @property filter The filter permanents must match (e.g., Land)
     * @property counterType The counter type permanents must have (e.g., "flood")
     */
    @SerialName("PermanentsWithCounterYouControl")
    @Serializable
    data class PermanentsWithCounterYouControl(
        val filter: GameObjectFilter,
        val counterType: CounterType
    ) : CostReductionSource {
        override val description: String = "${filter.description} you control with a ${counterType.printed} counter on it"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by a fixed amount if the spell targets any object matching the filter.
     * Used for cards like Dire Downdraft ("This spell costs {1} less to cast if it targets
     * an attacking or tapped creature").
     *
     * At cast resolution, the reduction applies if any of the spell's chosen targets match.
     * For affordability enumeration (before targets are chosen), the reduction is treated as
     * applicable if at least one of the spell's legal targets matches — in whatever zone the spell
     * targets (No One Left Behind finds its discounted creature card in the graveyard).
     */
    @SerialName("FixedIfAnyTargetMatches")
    @Serializable
    data class FixedIfAnyTargetMatches(
        val amount: Int,
        val filter: GameObjectFilter
    ) : CostReductionSource {
        override val description: String = "$amount if it targets ${filter.description}"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * The number of different players and objects the spell targets, less [beyond] — "for each
     * target" (Hinata, Dawn-Crowned: `ChosenTargets()`) and "for each target beyond the first"
     * (Officious Interrogation, Fireball: `ChosenTargets(beyond = 1)`). Never negative.
     *
     * Counts *targets*, not uses of the word "target": a spell that targets the same creature with
     * two "target creature" phrases has one target (Hinata's ruling).
     *
     * The count is the spell's own, so it means something wherever the spell's chosen targets are
     * known: on a self-cast modifier ([SpellCostTarget.SelfCast]) and on a battlefield modifier
     * pricing other spells ([SpellCostTarget.YouCast], [SpellCostTarget.OpponentsCast]). Before
     * targets are chosen, affordability prices the cheapest reachable count — the most distinct
     * legal targets under a reduction, the fewest the spell requires under an increase.
     *
     * [filter] narrows the count to the targets that match it — "for each creature it targets"
     * (Battlefield Thaumaturge: `ChosenTargets(filter = GameObjectFilter.Creature.onBattlefield())`,
     * since a creature card in a graveyard is not a creature). On a battlefield modifier it is
     * evaluated relative to that permanent, like [FixedIfAnyTargetMatches]'s. Null counts every
     * target.
     *
     * Pair with [CostModification.ReduceGenericBy] / [CostModification.IncreaseGenericBy] for a
     * generic amount per target and with [CostModification.IncreaseManaPerUnit] for a colored one.
     */
    @SerialName("ChosenTargets")
    @Serializable
    data class ChosenTargets(val beyond: Int = 0, val filter: GameObjectFilter? = null) : CostReductionSource {
        override val description: String = run {
            val each = filter?.let { "each ${it.description} it targets" } ?: "each target"
            when (beyond) {
                0 -> each
                1 -> "$each beyond the first"
                else -> "$each beyond the first $beyond"
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by the greatest value of a numeric [property] among permanents the caster
     * controls matching a [filter] — "{X} less, where X is the greatest <property> among
     * <filter> you control". Empty matches yield 0 reduction.
     *
     * Parameterized over the property so one source shape covers the whole family instead of a
     * type-per-property:
     *  - `GreatestPropertyAmongPermanentsYouControl(EntityNumericProperty.Power, Filters.Creature)`
     *    — The Skullspore Nexus ("the greatest power among creatures you control").
     *  - `GreatestPropertyAmongPermanentsYouControl(EntityNumericProperty.ManaValue, <Elementals>)`
     *    — Sunderflock ("the greatest mana value among Elementals you control").
     *
     * Power/toughness are read from projected state (CR 613), so counters and continuous buffs
     * count; mana value is read from the card definition (X-cost permanents contribute X = 0).
     *
     * @property property Which numeric characteristic to take the greatest of
     * @property filter The filter that controlled permanents must match
     */
    @SerialName("GreatestPropertyAmongPermanentsYouControl")
    @Serializable
    data class GreatestPropertyAmongPermanentsYouControl(
        val property: EntityNumericProperty,
        val filter: GameObjectFilter
    ) : CostReductionSource {
        override val description: String = "the greatest ${property.description} among ${filter.description} you control"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newProperty = property.applyTextReplacement(replacer)
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newProperty !== property || newFilter !== filter)
                copy(property = newProperty, filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by the *sum* of a numeric [property] over the permanents the caster controls
     * matching a [filter] — "{X} less, where X is the total <property> of <filter> you control".
     * Empty matches yield 0 reduction.
     *
     * The sum twin of [GreatestPropertyAmongPermanentsYouControl], sharing its `(property, filter)`
     * axes and its read rules: power/toughness come from projected state (CR 613) so counters and
     * lords count, and mana value comes from the card definition (X-cost permanents contribute
     * X = 0). Negative power subtracts from the total, per Ghalta's ruling on the same "total
     * power" wording; only the finished sum is floored at 0.
     *
     * The filtered generalization of [TotalPowerYouControl], the same way
     * [PermanentsYouControlMatching] generalizes [CreaturesYouControl]:
     *  - `TotalPropertyAmongPermanentsYouControl(EntityNumericProperty.Power, Filters.Creature.withKeyword(FLYING))`
     *    — The Lord of the Eagles ("the total power of creatures you control with flying").
     *
     * @property property Which numeric characteristic to sum
     * @property filter The filter that controlled permanents must match
     */
    @SerialName("TotalPropertyAmongPermanentsYouControl")
    @Serializable
    data class TotalPropertyAmongPermanentsYouControl(
        val property: EntityNumericProperty,
        val filter: GameObjectFilter
    ) : CostReductionSource {
        override val description: String = "the total ${property.description} of ${filter.description} you control"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newProperty = property.applyTextReplacement(replacer)
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newProperty !== property || newFilter !== filter)
                copy(property = newProperty, filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by a numeric [property] of the permanent the *reducing ability's own source* is
     * attached to — "{X} less to cast, where X is equipped creature's power" (Glamdring,
     * Foe-hammer).
     *
     * The odd one out in this family: every other source aggregates over a group the caster
     * controls, while this one reads a single permanent found by walking the Equipment's/Aura's
     * attachment. It is therefore only meaningful on a [ModifySpellCost] printed on a permanent
     * that can be attached; an unattached (or non-attaching) source contributes 0, which is exactly
     * what an Equipment sitting on the battlefield with nothing equipped should do.
     *
     * Shares the read rules of [GreatestPropertyAmongPermanentsYouControl] and
     * [TotalPropertyAmongPermanentsYouControl]: power/toughness come from projected state (CR 613),
     * so counters, anthems, and the Equipment's own bonus all count; mana value comes from the card
     * definition. Negative power floors at 0 — a cost can't be *increased* by a reduction clause.
     *
     * @property property Which numeric characteristic of the attached permanent to read
     */
    @SerialName("AttachedPermanentProperty")
    @Serializable
    data class AttachedPermanentProperty(
        val property: EntityNumericProperty
    ) : CostReductionSource {
        override val description: String = "the attached permanent's ${property.description}"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newProperty = property.applyTextReplacement(replacer)
            return if (newProperty !== property) copy(property = newProperty) else this
        }
    }

    /**
     * Reduces cost by an arbitrary [DynamicAmount], evaluated at cast time with the permanent that
     * carries the [ModifySpellCost] as the amount's *source* — "{X} less to cast, where X is
     * `<amount>`".
     *
     * The general variable-amount shape, and deliberately the same vocabulary
     * [ReduceActivatedAbilityCost.amount] already takes on the activated-ability rail, so both cost
     * rails read a number out of game state exactly one way:
     *  - `Dynamic(DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Power))`
     *    — The Scarlet Witch ("Instant and sorcery spells you cast with mana value 4 or greater cost
     *    {X} less to cast, where X is The Scarlet Witch's power"). This *self-referential* read is
     *    what the group aggregates above cannot express: two sources each discount by **their own**
     *    value and stack additively, whereas a name-filtered
     *    [GreatestPropertyAmongPermanentsYouControl] reads the biggest same-named permanent — wrong
     *    the moment a token copy, a clone, or a second (non-legendary) copy shares the name.
     *  - `Dynamic(DynamicAmount.Multiply(<source power>, 2))` — "twice this creature's power";
     *    `Dynamic(DynamicAmount.LifeTotal(Player.You))` — "your life total". Under a property-only
     *    shape each of those would need its own member here.
     *
     * `EffectTarget.Self` resolves to the permanent the static lives on. The amount goes
     * through the engine's ordinary `DynamicAmountEvaluator`, so the whole vocabulary behaves as it
     * does everywhere else: `Power` / `Toughness` from projected state (CR 613 — counters, Auras,
     * and anthems on the source count), `BasePower` / `BaseToughness` / `ManaValue` from the printed
     * card, and `CounterCount(...)` for a "where X is the number of charge counters on this
     * artifact" reduction. Note this is a *fuller* read than the two group aggregates above, which
     * resolve their [EntityNumericProperty] through the cost calculator's own smaller switch; the
     * shared thing is the property type, not the evaluation.
     *
     * The evaluated amount is floored at 0 per CR 107.1b (a calculation that would yield a negative
     * number uses zero instead), so a source shrunk below 0 power reduces nothing rather than taxing
     * the spell. Prefer [Fixed] for a literal amount — `Dynamic(DynamicAmount.Fixed(n))` is the same
     * reduction spelled the long way.
     *
     * Under [SpellCostTarget.SelfCast] there is no source permanent — the card is the spell being
     * cast — so "you" is the caster and a source-relative amount (`EffectTarget.Self`'s power)
     * contributes 0. Player-scoped amounts work: Deem Inferior's "costs {1} less for each card
     * you've drawn this turn" is `Dynamic(DynamicAmounts.cardsDrawnThisTurn())`, Bloodsoaked
     * Insight's "for each 1 life your opponents have lost this turn" is
     * `Dynamic(DynamicAmounts.lifeLostThisTurn(Player.EachOpponent))`.
     *
     * @property amount The reduction, evaluated at cast time against the source permanent (or,
     *   for a self-cast reduction, the caster)
     */
    @SerialName("Dynamic")
    @Serializable
    data class Dynamic(
        val amount: DynamicAmount
    ) : CostReductionSource {
        override val description: String = amount.description

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount !== amount) copy(amount = newAmount) else this
        }
    }

    /**
     * Reduces cost by a fixed amount if a creature is currently attacking the caster.
     * Used for cards like Swat Away ("This spell costs {2} less to cast if a creature
     * is attacking you").
     *
     * Evaluated at cast time against the live combat state — any creature on the
     * battlefield whose attack is declared against the casting player (directly or
     * against one of their planeswalkers) satisfies the condition. During the
     * declare-attackers step and combat damage step, this exposes the reduction
     * defensively; outside combat, the reduction does not apply.
     */
    @SerialName("FixedIfCreatureAttackingYou")
    @Serializable
    data class FixedIfCreatureAttackingYou(val amount: Int) : CostReductionSource {
        override val description: String = "$amount if a creature is attacking you"
    }

    /**
     * Reduces cost by a fixed amount if a creature died this turn under *any* player's control —
     * the morbid family's cost-reduction shape ("This spell costs {3} less to cast if a creature
     * died this turn", Dreaded Bat-Cloud).
     *
     * Reads the same per-player died-this-turn tally as
     * [com.wingedsheep.sdk.scripting.conditions.CreatureDiedThisTurnCondition], summed across the
     * table, so an opponent's creature dying counts. Turn history, not a graveyard scan: a creature
     * that died and was then exiled or reanimated still counts.
     */
    @SerialName("FixedIfCreatureDiedThisTurn")
    @Serializable
    data class FixedIfCreatureDiedThisTurn(val amount: Int) : CostReductionSource {
        override val description: String = "$amount if a creature died this turn"
    }

    /**
     * Reduces cost by a fixed amount if the Void condition is met this turn — i.e.,
     * a nonland permanent left the battlefield this turn or a spell was warped this turn.
     * Used for Edge of Eternities cards like Temporal Intervention
     * ("This spell costs {2} less to cast if a nonland permanent left the battlefield
     * this turn or a spell was warped this turn").
     */
    @SerialName("FixedIfVoid")
    @Serializable
    data class FixedIfVoid(val amount: Int) : CostReductionSource {
        override val description: String =
            "$amount if a nonland permanent left the battlefield this turn or a spell was warped this turn"
    }

    /**
     * Reduces cost by the number of permanents the caster controls matching a filter.
     * The "you control" analogue of [PermanentsOnBattlefieldMatching]; the filter carries the
     * narrowing (type, power, subtype, ...). Power/type checks honor projected state, so buffs
     * and lords count (e.g. Temur Battlecrier: "for each creature you control with power 4 or
     * greater" via `PermanentsYouControlMatching(Creature.powerAtLeast(4))`).
     *
     * Generalizes the fixed [CreaturesYouControl] / [ArtifactsYouControl] shorthands to an
     * arbitrary filter.
     */
    @SerialName("PermanentsYouControlMatching")
    @Serializable
    data class PermanentsYouControlMatching(
        val filter: GameObjectFilter
    ) : CostReductionSource {
        override val description: String =
            "the number of ${filter.description} you control"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by the number of differently named permanents the caster controls
     * matching a filter. Used for Fungal Colossus ("This spell costs {X} less to cast,
     * where X is the number of differently named lands you control") via
     * `DifferentlyNamedPermanentsYouControl(Filters.Land)`.
     */
    @SerialName("DifferentlyNamedPermanentsYouControl")
    @Serializable
    data class DifferentlyNamedPermanentsYouControl(
        val filter: GameObjectFilter
    ) : CostReductionSource {
        override val description: String =
            "the number of differently named ${filter.description} you control"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by the number of permanents on the battlefield matching a filter,
     * regardless of who controls them. Used for cards like Blasphemous Act
     * ("This spell costs {1} less to cast for each creature on the battlefield") via
     * `PermanentsOnBattlefieldMatching(Filters.Creature)`.
     */
    @SerialName("PermanentsOnBattlefieldMatching")
    @Serializable
    data class PermanentsOnBattlefieldMatching(
        val filter: GameObjectFilter
    ) : CostReductionSource {
        override val description: String =
            "the number of ${filter.description} on the battlefield"

        override fun applyTextReplacement(replacer: TextReplacer): CostReductionSource {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reduces cost by [amountPerPermanent] for each permanent sacrificed this turn —
     * by ANY player, not just the caster (the wording is "for each permanent sacrificed
     * this turn", which is not controller-scoped). Reads the turn-scoped
     * `GameState.permanentsSacrificedThisTurn` counter, which the central sacrifice hook
     * (`ZoneTransitionService.trackPermanentSacrifice`) increments on every sacrifice and
     * `TurnManager.startTurn` resets to 0 at each new turn.
     *
     * Used for The Balrog, Durin's Bane ("This spell costs {1} less to cast for each
     * permanent sacrificed this turn") via `PermanentsSacrificedThisTurn()`.
     */
    @SerialName("PermanentsSacrificedThisTurn")
    @Serializable
    data class PermanentsSacrificedThisTurn(
        val amountPerPermanent: Int = 1
    ) : CostReductionSource {
        override val description: String = "the number of permanents sacrificed this turn"
    }

    /**
     * Reduces cost by [amountPerCreature] for each creature that was declared as an attacker this
     * turn — by any player, or only by the caster with [yoursOnly] ("for each creature that
     * attacked this turn" is not controller-scoped), counting every combat phase this turn.
     *
     * The turn-history sibling of [PermanentsSacrificedThisTurn], and deliberately *not*
     * `PermanentsOnBattlefieldMatching(Creature.attackedThisTurn())`: that reads the live
     * battlefield, so an attacker that died in combat would stop counting. The count here is
     * the union of every player's `PlayerAttackersThisTurnComponent.attackerIds` — the same set
     * the engine already maintains for raid — which survives the attacker leaving the
     * battlefield, so a trick cast after combat damage still sees the creatures that traded.
     *
     * Used for Witchstalker Frenzy ("This spell costs {1} less to cast for each creature that
     * attacked this turn"). Per its ruling the reduction never touches the colored part of the
     * cost, so it can't reduce below `{R}` — that clamping is the generic-reduction rail's, not
     * this source's.
     *
     * [yoursOnly] narrows the count to the caster's own attack declarations — "for each creature
     * you attacked with this turn" (Search Party Captain). Same turn history, read from the
     * caster's `PlayerAttackersThisTurnComponent` alone, so a creature that attacked and then
     * died (or changed control) still counts for the player who declared it.
     */
    @SerialName("CreaturesThatAttackedThisTurn")
    @Serializable
    data class CreaturesThatAttackedThisTurn(
        val amountPerCreature: Int = 1,
        val yoursOnly: Boolean = false
    ) : CostReductionSource {
        override val description: String =
            if (yoursOnly) "the number of creatures you attacked with this turn"
            else "the number of creatures that attacked this turn"
    }

    /**
     * Reduces cost by [amountPerType] for each *card type* among the cards in the caster's
     * graveyard — Emrakul, the Promised End ("This spell costs {1} less to cast for each card type
     * among cards in your graveyard").
     *
     * Counts distinct card types (CR 205.2a: artifact, battle, creature, enchantment, instant,
     * kindred, land, planeswalker, sorcery), never supertypes or subtypes. A single card with
     * several types (an artifact creature) contributes each of its types once, and the same type
     * across many cards still counts once — so the cap is the number of card types in the game,
     * not the graveyard's size.
     *
     * The counting sibling of [CardsInGraveyardMatchingFilter], which totals *cards*: nine
     * creature cards reduce by nine there and by one here. Uses the same aggregation as
     * `Conditions.Delirium` (`Aggregation.DISTINCT_TYPES` over the graveyard), so a card that
     * satisfies delirium sees a matching reduction.
     */
    @SerialName("CardTypesInYourGraveyard")
    @Serializable
    data class CardTypesInYourGraveyard(
        val amountPerType: Int = 1
    ) : CostReductionSource {
        override val description: String = "the number of card types among cards in your graveyard"
    }

    /**
     * Reduces cost by [amountPerType] for each *card type* the spell being cast shares with the
     * cards exiled with the reducing permanent — Cemetery Prowler ("Spells you cast cost {1} less
     * to cast for each card type they share with cards exiled with this creature").
     *
     * The one [CostReductionSource] whose amount is a function of the spell rather than of the
     * board: it intersects the spell's card types (CR 205.2a) with the union of the card types in
     * the source's linked-exile pile ([com.wingedsheep.sdk.scripting.targets.EffectTarget.LinkedExiledCard]'s
     * pile, written by a `linkToSource = true` exile) and counts the intersection.
     *
     * Distinct types, both sides. Per the Cemetery Prowler ruling, two exiled *creature* cards
     * still reduce a creature spell by {1}, not {2} — the count is over card types, not cards.
     * Supertypes and subtypes never count. A face-down spell (morph) has no visible card types and
     * correctly reduces by 0.
     */
    @SerialName("SharedCardTypesWithLinkedExile")
    @Serializable
    data class SharedCardTypesWithLinkedExile(
        val amountPerType: Int = 1
    ) : CostReductionSource {
        override val description: String =
            "the number of card types it shares with cards exiled with this permanent"
    }

    /**
     * Reduces cost by [amountPerCard] for each card in the caster's graveyard with the same name as
     * the spell being cast — Locket of Yesterdays ("Spells you cast cost {1} less to cast for each
     * card with the same name as that spell in your graveyard").
     *
     * Like [SharedCardTypesWithLinkedExile], the amount is a function of the *spell*, so it is
     * priced against the caster's own `CardDefinition`. The two closest types don't take the axis:
     * [CardsInGraveyardMatchingFilter] counts graveyard cards against a fixed filter that knows
     * nothing of the spell being priced (no `GameObjectFilter` can name "that spell" in a cost
     * context), and [SharedCardTypesWithLinkedExile] intersects card *types* with a linked-exile
     * pile rather than counting graveyard cards by name.
     *
     * "Same name" is CR 201.2a — at least one name in common, so a split card in the graveyard
     * (two names, CR 709.4a) matches a spell cast as either half; a spell cast as one face has only
     * that face's name. A face-down spell has no name and shares none (CR 201.2a), reducing by 0.
     */
    @SerialName("CardsInGraveyardSharingNameWithSpell")
    @Serializable
    data class CardsInGraveyardSharingNameWithSpell(
        val amountPerCard: Int = 1
    ) : CostReductionSource {
        override val description: String =
            "the number of cards with the same name as that spell in your graveyard"
    }
}

/**
 * Static ability that modifies the cost of a **special action** (CR 116.2) — plotting a card,
 * unlocking a door, foretelling a card. None of these is a spell, so [ModifySpellCost] doesn't touch
 * them; the engine's `SpecialActionCostReducer` sums every matching static the acting player
 * controls and applies it to the action's printed cost, consulted by both the action's legal-action
 * enumerator (affordability) and its handler (validate + pay) so the two stay in lockstep.
 *
 *  - Doc Aurlock, Grizzled Genius ("Plotting cards from your hand costs {2} less") →
 *    `ModifySpecialActionCost(SpecialActionKind.PLOT, CostModification.ReduceGeneric(2))`.
 *  - Inquisitive Glimmer ("Unlock costs you pay cost {1} less") →
 *    `ModifySpecialActionCost(SpecialActionKind.UNLOCK_DOOR, CostModification.ReduceGeneric(1))`.
 *  - Cosmos Charger ("Foretelling cards from your hand costs {1} less") →
 *    `ModifySpecialActionCost(SpecialActionKind.FORETELL, CostModification.ReduceGeneric(1))`.
 *
 * Applies to the special actions the source's **controller** takes. Only generic [CostModification]
 * reductions/increases are meaningful — each action's printed cost is a flat mana cost, and a
 * reduction never takes coloured pips off it (CR 118.7). Several statics stack additively.
 *
 * @property action Which special action's cost is modified.
 * @property modification How the cost is changed (the spell-cost [CostModification] vocabulary).
 */
@SerialName("ModifySpecialActionCost")
@Serializable
data class ModifySpecialActionCost(
    val action: SpecialActionKind,
    val modification: CostModification,
    /** Only the first such action its controller takes in a turn, even if this enters mid-turn. */
    val firstEachTurn: Boolean = false,
) : StaticAbility {
    override val description: String = buildString {
        if (firstEachTurn) append("The first time each turn, ")
        append(action.costPhrase)
        val verb = if (action == SpecialActionKind.UNLOCK_DOOR) "cost" else "costs"
        append(
            when (val m = modification) {
                is CostModification.ReduceGeneric -> " $verb {${m.amount}} less"
                is CostModification.IncreaseGeneric -> " $verb {${m.amount}} more"
                else -> " ${if (verb == "cost") "have" else "has"} a modified cost"
            }
        )
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newModification = modification.applyTextReplacement(replacer)
        return if (newModification !== modification) copy(modification = newModification) else this
    }
}

/**
 * A special action (CR 116.2) whose cost [ModifySpecialActionCost] can modify.
 *
 * @property costPhrase How the action's cost is named in rules text, as the subject of "costs".
 */
@Serializable
enum class SpecialActionKind(val costPhrase: String) {
    /** Plotting a card from your hand (CR 702.170, CR 116.2k). */
    PLOT("Plotting cards from your hand"),

    /** Unlocking a door of a Room (CR 709.5e). */
    UNLOCK_DOOR("Unlock costs you pay"),

    /** Foretelling a card from your hand — the {2} paid as you exile it face down (CR 702.143a). */
    FORETELL("Foretelling cards from your hand"),
}

/**
 * The activated abilities of permanents matching [filter] cost [amount] generic mana less to
 * activate, with the mana in each cost floored at [manaFloor] total mana (generic + colored).
 *
 * The activated-ability sibling of [ModifySpellCost] / [ModifySpecialActionCost] / [ReduceEquipCost],
 * generalized so one type covers the family:
 *  - **Power Artifact** ("Enchanted artifact's activated abilities cost {2} less to activate. This
 *    effect can't reduce the mana in that cost to less than one mana.") →
 *    `ReduceActivatedAbilityCost(GroupFilter.attachedCreature(), amount = DynamicAmount.Fixed(2), manaFloor = 1)`. The
 *    `attachedCreature()` scope resolves to the enchanted permanent, so the reduction keys to the
 *    artifact this Aura is attached to.
 *  - A "your creatures' activated abilities cost {X} less, where X is this creature's power" lord →
 *    `ReduceActivatedAbilityCost(GroupFilter(GameObjectFilter.Creature.youControl()),
 *    amount = DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Power))`.
 *
 * Only the **generic** portion of the ability's mana cost is reduced; colored/hybrid/Phyrexian pips
 * are untouched (CR 118.7). [manaFloor] is the minimum *total* mana the cost may be reduced to: with
 * `manaFloor = 1`, a `{1}` ability stays `{1}` and a `{2}` ability becomes `{1}` (not `{0}`), while
 * a `{2}{U}` ability becomes `{U}` (already 1 mana). `manaFloor = 0` (default) floors at `{0}` like
 * an ordinary reduction. Non-mana costs (`{T}`, sacrifice) and abilities with no mana cost are
 * unaffected. Multiple sources stack additively before the floor is applied.
 *
 * [onceOnlyKind] narrows the reduction to one "activate only once" keyword's abilities
 * (`ActivatedAbility.onceOnlyKind`) — exhaust (CR 702.177): Boom Scholar's "Exhaust abilities of
 * other permanents you control cost {2} less to activate"; power-up (CR 702.193): Hulk, Gamma
 * Goliath's "Power-up abilities of other creatures you control cost {3} less to activate"; boast
 * (CR 702.142): Dragonkin Berserker's "Boast abilities you activate cost {1} less to activate for
 * each Dragon you control" (with [ActivatedAbilityReach.ACTIVATED_BY_YOU]). It gates on the
 * *ability*, not the permanent, so a matching permanent's ordinary activated abilities cost full
 * price while its exhaust ability is discounted.
 *
 * [targeting] narrows it to activations that **target a permanent the group matches**, read
 * relative to the static's source — Bladegraft Aspirant's "Activated abilities of Equipment you
 * control that target this creature cost {1} less to activate." →
 * `ReduceActivatedAbilityCost(GroupFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT).youControl()), DynamicAmounts.fixed(1), targeting = GroupFilter.source())`.
 * Targets are chosen before the total cost is determined (CR 601.2c before 601.2f, via CR 602.2b),
 * so at payment the reduction is exact; at enumeration (targets not yet chosen) it is offered
 * optimistically for any targeted ability. It is the same axis as
 * [IncreaseActivatedAbilityCost.targeting]. The activated-ability
 * sibling of [ReduceEquipCost.targetFilter], which covers *equip* abilities whatever their
 * source.
 *
 * [reach] widens *which activations* the reduction sees. The default,
 * [ActivatedAbilityReach.MATCHING_PERMANENTS], is every card above: abilities of permanents on the
 * battlefield that [filter] matches, whoever activates them. [ActivatedAbilityReach.ACTIVATED_BY_YOU]
 * is Zirda, the Dawnwaker's "Abilities you activate that aren't mana abilities cost {2} less to
 * activate. This effect can't reduce the mana in that cost to less than one mana." — every ability
 * the static's controller activates, from **any zone** (its ruling names cycling; channel, unearth
 * and the rest of the hand/graveyard keyword abilities follow), whose source [filter]'s
 * `baseFilter` matches →
 * `ReduceActivatedAbilityCost(GroupFilter(GameObjectFilter.Any), DynamicAmounts.fixed(2), manaFloor = 1, excludeManaAbilities = true, reach = ActivatedAbilityReach.ACTIVATED_BY_YOU)`.
 *
 * [excludeManaAbilities] leaves mana abilities (CR 605) at full price — the same flag, with the
 * same meaning, as [IncreaseActivatedAbilityCost.excludeManaAbilities].
 *
 * [firstEachTurn] narrows the reduction to the **first** activated ability of a matching permanent
 * that the static's controller begins to activate each turn — Tezzeret, Betrayer of Flesh's "The
 * first activated ability of an artifact you activate each turn costs {2} less to activate." →
 * `ReduceActivatedAbilityCost(GroupFilter(GameObjectFilter.Artifact), DynamicAmounts.fixed(2), firstEachTurn = true)`.
 * Only the controller's own activations are reduced ("you activate"), and only while they have
 * activated no ability of a permanent matching [filter]'s `baseFilter` this turn. Every activation
 * counts toward "first", whether or not it had mana to reduce: a `{T}:` ability, a mana ability
 * (tapping an artifact for mana, sacrificing a Treasure — by hand or by auto-pay), crew. So does an
 * activation made before this static's source was on the battlefield. The total cost is locked in
 * as the ability is announced, before any mana ability is activated to pay it (CR 601.2f–h, via
 * CR 602.2b), so the ability being paid for is still the first. It pairs with the default
 * [ActivatedAbilityReach.MATCHING_PERMANENTS] reach: "an artifact" is an artifact permanent
 * (CR 109.2), and permanents are what the turn's activations are remembered by.
 *
 * @property filter Which permanents' activated abilities are cheaper (matched via projected state;
 *   use [GroupFilter.attachedCreature] for an Aura's enchanted permanent, [GroupFilter.source] for
 *   "this permanent's abilities", or a battlefield filter for a group). Under
 *   [ActivatedAbilityReach.ACTIVATED_BY_YOU], its `baseFilter` is matched against the ability's
 *   source in whatever zone it is activated from.
 * @property amount Dynamic generic-mana reduction applied to each matching ability's cost.
 * @property manaFloor Minimum total mana the cost may be reduced to (default 0).
 * @property onceOnlyKind When set, only abilities of that keyword (`ActivatedAbility.onceOnlyKind`) are reduced.
 * @property targeting When set, only activations with a chosen target matching this group (relative
 *   to the static's source: [GroupFilter.source] is "this creature") are reduced.
 * @property excludeManaAbilities When true, mana abilities (CR 605) are not reduced.
 * @property reach Which activations the reduction sees — see [ActivatedAbilityReach].
 * @property firstEachTurn When true, only the controller's first activation this turn of an ability
 *   of a permanent matching [filter] is reduced (Tezzeret, Betrayer of Flesh).
 * @property keyword When set, only activations of that keyword ability (the ability's
 *   `ActivatedAbility.keyword` marker) are reduced — Silver-Fur Master's "Ninjutsu abilities you
 *   activate cost {1} less to activate" is
 *   `ReduceActivatedAbilityCost(GroupFilter(GameObjectFilter.Any), DynamicAmounts.fixed(1), reach = ActivatedAbilityReach.ACTIVATED_BY_YOU, keyword = Keyword.NINJUTSU)`.
 *   [com.wingedsheep.sdk.core.Keyword.CYCLING] covers typecycling too (CR 702.29e) — Fluctuator.
 */
@SerialName("ReduceActivatedAbilityCost")
@Serializable
data class ReduceActivatedAbilityCost(
    val filter: GroupFilter,
    val amount: DynamicAmount,
    val manaFloor: Int = 0,
    val onceOnlyKind: OnceOnlyAbilityKind? = null,
    val targeting: GroupFilter? = null,
    val excludeManaAbilities: Boolean = false,
    val reach: ActivatedAbilityReach = ActivatedAbilityReach.MATCHING_PERMANENTS,
    val keyword: com.wingedsheep.sdk.core.Keyword? = null,
    val firstEachTurn: Boolean = false
) : StaticAbility {
    init {
        require(!firstEachTurn || reach == ActivatedAbilityReach.MATCHING_PERMANENTS ||
            (reach == ActivatedAbilityReach.ACTIVATED_BY_YOU && targeting != null)) {
            "firstEachTurn requires a permanent source filter or an activation targeting a matching permanent"
        }
    }

    override val description: String = buildString {
        val abilities = when {
            keyword != null -> "${keyword.displayName.lowercase()} abilities"
            onceOnlyKind != null -> "${onceOnlyKind.displayName} abilities"
            else -> "activated abilities"
        }
        if (firstEachTurn && reach == ActivatedAbilityReach.ACTIVATED_BY_YOU) {
            append("The first activated ability you activate each turn")
        } else if (firstEachTurn) {
            val noun = filter.baseFilter.description
            val article = if (noun.firstOrNull()?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u')) "an" else "a"
            append("The first activated ability of $article $noun you activate each turn")
        } else if (reach != ActivatedAbilityReach.MATCHING_PERMANENTS) {
            val who = reach.activatorPhrase
            append(
                when {
                    keyword != null -> "${keyword.displayName} abilities $who"
                    onceOnlyKind != null -> "${onceOnlyKind.displayName.replaceFirstChar { it.uppercase() }} abilities $who"
                    else -> "Abilities $who"
                }
            )
            if (excludeManaAbilities) append(" that aren't mana abilities")
            if (targeting != null) append(" that target ${targeting.description}")
        } else if (targeting != null) {
            append(abilities.replaceFirstChar { it.uppercase() })
            append(" of ${filter.description} that target ${targeting.description}")
        } else {
            append(filter.description.replaceFirstChar { it.uppercase() })
            append("'s $abilities")
            if (excludeManaAbilities) append(" that aren't mana abilities")
        }
        when (amount) {
            is DynamicAmount.Fixed -> append(" cost {${amount.amount}} less to activate")
            else -> append(" cost {X} less to activate, where X is ${amount.description}")
        }
        if (manaFloor > 0) {
            append(". This effect can't reduce the mana in that cost to less than ")
            append(if (manaFloor == 1) "one mana" else "$manaFloor mana")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAmount = amount.applyTextReplacement(replacer)
        val newTargeting = targeting?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAmount !== amount || newTargeting !== targeting) {
            copy(filter = newFilter, amount = newAmount, targeting = newTargeting)
        } else this
    }
}

/**
 * Which activations a [ReduceActivatedAbilityCost] or [IncreaseActivatedAbilityCost] sees.
 */
@Serializable
enum class ActivatedAbilityReach(
    /** How the description names the activator ("you activate"); empty for [MATCHING_PERMANENTS]. */
    val activatorPhrase: String,
) {
    /**
     * Abilities of permanents on the battlefield that the static's `filter` matches, whoever
     * activates them — "activated abilities of creatures you control" (Training Grounds). An ability
     * activated from a hand or graveyard card is not reduced (Training Grounds' ruling: cycling and
     * unearth are untouched).
     */
    MATCHING_PERMANENTS(""),

    /**
     * Every ability the static's controller activates, from any zone — the battlefield, a hand
     * card's cycling or channel, a graveyard card's unearth — whose source matches the static's
     * `filter.baseFilter`. "Abilities you activate" (Zirda, the Dawnwaker).
     */
    ACTIVATED_BY_YOU("you activate"),

    /**
     * Every ability an **opponent** of the static's controller activates, from any zone, whose
     * source matches the static's `filter.baseFilter` — the opponent-side mirror of
     * [ACTIVATED_BY_YOU]. "Abilities your opponents activate cost {1} more to activate" (Tithe
     * Taker): the activator decides, so an opponent's cycling from hand is taxed, and so is an
     * ability of a permanent the static's controller owns that an opponent activates.
     */
    ACTIVATED_BY_OPPONENTS("your opponents activate")
}

/**
 * The activated abilities of sources matching [filter] cost [amount] generic mana **more** to
 * activate — the taxing mirror of [ReduceActivatedAbilityCost], summed against it into a single
 * net delta so a reduction and an increase on the same ability cancel (CR 601.2f: increases and
 * reductions are applied to the mana part of the cost, and the two are netted before payment).
 *
 * Unlike a reduction, an increase applies even when the ability has *no* mana in its cost — a bare
 * `{T}:` ability taxed by {2} becomes `{2}, {T}:`. There is no floor parameter: costs only grow.
 *
 * Used by Skyseer's Chariot — "Activated abilities of sources with the chosen name cost {2} more to
 * activate", where [filter] is the bare chosen-name predicate
 * ([com.wingedsheep.sdk.scripting.GameObjectFilter.namedFromChosenComponent]) so the tax keys off
 * the Vehicle's durable as-enters card-name choice.
 *
 * @property filter Which sources' activated abilities are taxed (matched via projected state; use
 *   [com.wingedsheep.sdk.scripting.filters.unified.GroupFilter.source] for "this permanent's
 *   abilities" or a battlefield filter for a group).
 * @property amount Dynamic generic-mana increase applied to each matching ability's cost.
 * @property excludeManaAbilities Leave mana abilities (CR 605) untaxed — Suppression Field's
 *   "unless they're mana abilities". A board-wide tax without this would price every land's
 *   `{T}: Add …` at {2} more, which is the opposite of what the card says. The flag is the mirror of
 *   [PreventActivatedAbilities]'s `abilities = NON_MANA`; the ability's own `isManaAbility` flag
 *   (CR 605.1a, enforced by `CardLinter`) is what the engine reads.
 * @property loyaltyAbilitiesOnly Tax only loyalty abilities (the ability's `isPlaneswalkerAbility`
 *   flag) — Eidolon of Obstruction's "Loyalty abilities of planeswalkers your opponents control cost
 *   {1} more to activate". The tax is mana prepended to the loyalty cost ("{1}, +1:"); the loyalty
 *   change itself is untouched.
 * @property reach Which activations the tax sees — the same axis as
 *   [ReduceActivatedAbilityCost.reach]. The default taxes abilities of battlefield sources [filter]
 *   matches; [ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS] is Tithe Taker's "abilities your
 *   opponents activate cost {1} more to activate unless they're mana abilities" — every opponent
 *   activation from any zone whose source matches [filter]'s `baseFilter`. Wrap it in a
 *   [ConditionalStaticAbility] for a "during your turn" gate.
 * @property targeting When set, only activations with a chosen target matching this group (relative
 *   to the static's source) are taxed — Kopala, Warden of Waves' "Abilities your opponents activate
 *   that target a Merfolk you control cost {2} more to activate" is
 *   `IncreaseActivatedAbilityCost(GroupFilter(GameObjectFilter.Any), DynamicAmounts.fixed(2), reach = ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS, targeting = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.MERFOLK).youControl()))`.
 *   An ability targeting several matching permanents is taxed once (Kopala's ruling). Targets are
 *   chosen before the total cost is determined (CR 601.2c before 601.2f, via CR 602.2b), so the tax
 *   is exact at payment; enumeration, before targets exist, offers the ability untaxed. Triggered
 *   abilities are never taxed — this prices activations only. The same axis as
 *   [ReduceActivatedAbilityCost.targeting].
 */
@SerialName("IncreaseActivatedAbilityCost")
@Serializable
data class IncreaseActivatedAbilityCost(
    val filter: GroupFilter,
    val amount: DynamicAmount,
    val excludeManaAbilities: Boolean = false,
    val loyaltyAbilitiesOnly: Boolean = false,
    val reach: ActivatedAbilityReach = ActivatedAbilityReach.MATCHING_PERMANENTS,
    val targeting: GroupFilter? = null,
    /** A nonmana tax paid by the activator. Each matching static adds one sacrifice. */
    val additionalSacrifice: GameObjectFilter? = null,
) : StaticAbility {
    override val description: String = buildString {
        val kind = if (loyaltyAbilitiesOnly) "loyalty" else "activated"
        if (reach == ActivatedAbilityReach.MATCHING_PERMANENTS) {
            append(filter.description.replaceFirstChar { it.uppercase() })
            append("'s $kind abilities")
        } else {
            append(if (loyaltyAbilitiesOnly) "Loyalty abilities ${reach.activatorPhrase}" else "Abilities ${reach.activatorPhrase}")
        }
        if (targeting != null) append(" that target ${targeting.description}")
        if (additionalSacrifice != null) append(" cost an additional \"Sacrifice a ${additionalSacrifice.description}\" to activate")
        if (additionalSacrifice == null || amount != DynamicAmount.Fixed(0)) when (amount) {
            is DynamicAmount.Fixed -> append(" cost {${amount.amount}} more to activate")
            else -> append(" cost {X} more to activate, where X is ${amount.description}")
        }
        if (excludeManaAbilities) append(" unless they're mana abilities")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAmount = amount.applyTextReplacement(replacer)
        val newTargeting = targeting?.applyTextReplacement(replacer)
        val newSacrifice = additionalSacrifice?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAmount !== amount || newTargeting !== targeting || newSacrifice !== additionalSacrifice) {
            copy(filter = newFilter, amount = newAmount, targeting = newTargeting, additionalSacrifice = newSacrifice)
        } else this
    }
}

/**
 * Planeswalkers' loyalty abilities this permanent's controller activates cost an additional
 * [+amount] — Carth the Lion's "Planeswalkers' loyalty abilities you activate cost an additional
 * [+1] to activate."
 *
 * The loyalty part of the cost is totalled before any counter moves (CR 601.2f via CR 602.2b): a
 * [+1] costs [+2], a [0] costs [+1], a [−3] costs [−2] — two counters removed at once, so it can be
 * activated with only two loyalty — and a [−X] costs [−X+1] (X itself is unchanged, so the
 * ability's effect still reads the chosen X). Several of these are cumulative (printed ruling). The
 * extra counters of a [+N] are *put* on the planeswalker as part of the one payment, so placement
 * replacements (Vorinclex) apply once, to the total.
 *
 * Scope is the activator, not the planeswalker's controller or the ability's origin: it reaches
 * every loyalty ability its controller activates, granted ones included.
 *
 * @property amount Loyalty added to each such cost (positive).
 */
@SerialName("LoyaltyAbilitiesCostAdditional")
@Serializable
data class LoyaltyAbilitiesCostAdditional(
    val amount: Int = 1
) : StaticAbility {
    override val description: String =
        "Planeswalkers' loyalty abilities you activate cost an additional [+$amount] to activate"
}

/**
 * The mana abilities of permanents matching [filter] cost an additional [amount] life to activate
 * — Thran Portal's "Mana abilities of this land cost an additional 1 life to activate."
 *
 * The life is an extra *cost* (CR 118.3 — it can be paid only if the player's life total is at
 * least [amount], CR 119.4), folded into **every** mana ability the matching permanent has: its
 * printed ones, the intrinsic ability its basic land types give it (CR 305.6), and any ability
 * granted to it. It is the life-cost counterpart of [IncreaseActivatedAbilityCost] restricted to
 * mana abilities, and like any static ability it stops applying once the permanent loses its
 * abilities.
 *
 * Lowered by the engine to a Layer 6 projected value, so manual activation, legal-action
 * enumeration and every auto-pay path read one answer.
 *
 * @property amount Additional life each mana-ability activation costs.
 * @property filter Which permanents' mana abilities are taxed — [GroupFilter.source] (the
 *   default) for "this land". Several Thran Portals each tax only themselves (printed ruling).
 */
@SerialName("ManaAbilitiesCostAdditionalLife")
@Serializable
data class ManaAbilitiesCostAdditionalLife(
    val amount: Int = 1,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String =
        "Mana abilities of ${filter.description} cost an additional $amount life to activate"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * "Players can't pay life to cast spells or to activate abilities [that aren't mana abilities]" —
 * Karn's Sylex. A prohibition on *paying life as a cost* of casting a spell or activating an
 * ability (CR 119.4 / 118.3): life in an additional or alternative cost, a "pay N life" activation
 * cost, and Phyrexian mana symbols paid with life (CR 107.4f) all become unpayable.
 *
 * Deliberately scoped to those two contexts. Damage and "lose N life" are untouched (that is
 * [com.wingedsheep.sdk.scripting.effects.LockLifeLossEffect]'s lock, which also forbids paying
 * life), and so is life paid while something *resolves* — ward's "pay N life", "unless that
 * player pays N life" — since that payment is neither part of casting nor of activating.
 *
 * Neighbours: [ManaAbilitiesCostAdditionalLife] taxes life onto mana abilities rather than
 * forbidding it; [PlayersCantActivateAbilities] forbids the activation itself, not one way of
 * paying for it. Neither carries a "which payment" axis, so this is its own type.
 *
 * Applies to every player. Like any static ability it stops once its source loses its abilities.
 *
 * @property excludeManaAbilities true for "abilities that aren't mana abilities" (Karn's Sylex):
 *   a mana ability's life cost — Mana Confluence, Thran Portal's tax — stays payable, even while
 *   it pays for a spell. false (default) forbids life for every activated ability.
 */
@SerialName("PlayersCantPayLifeForCosts")
@Serializable
data class PlayersCantPayLifeForCosts(
    val excludeManaAbilities: Boolean = false
) : StaticAbility {
    override val description: String =
        "Players can't pay life to cast spells or to activate abilities" +
            if (excludeManaAbilities) " that aren't mana abilities" else ""

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility = this
}
