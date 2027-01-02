package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.mechanics.cost.ManaSymbolCosts
import com.wingedsheep.engine.handlers.actions.ability.hasTapCost
import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.core.ManaAbilitySourcesContinuation
import com.wingedsheep.engine.core.ManaSpendingObligationsContinuation
import com.wingedsheep.engine.mechanics.layers.ContinuousEffectSourceComponent
import com.wingedsheep.engine.mechanics.layers.ProjectionReuse
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.legality.abilitiesSharedByOthers
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureType
import com.wingedsheep.engine.state.components.battlefield.chosenColor

import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.player.RestrictedManaEntry
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.legalactions.utils.CastPermissionUtils
import com.wingedsheep.engine.legalactions.utils.donorCardsActivatedAbilities
import com.wingedsheep.engine.legalactions.utils.donorGrantReaches
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.activeManaSpendingScope
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.engine.state.manaAbilitySourceAllowed
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.engine.mechanics.SummoningSicknessRules
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.TappedForManaType
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.DampLandManaProduction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.MultiplyManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect

/**
 * Represents the mana production capability of a source.
 */
data class ManaSource(
    val entityId: EntityId,
    val name: String,
    /** Colors this source can produce (empty means colorless-only) */
    val producesColors: Set<Color>,
    /** Whether this source can produce colorless mana */
    val producesColorless: Boolean = false,
    /** Whether this source is a snow permanent — its mana pays `{S}` (CR 107.4h). */
    val isSnow: Boolean = false,
    /** Whether this is a basic land (Plains, Island, Swamp, Mountain, Forest) */
    val isBasicLand: Boolean = false,
    /** Whether this source is a land (any land type) */
    val isLand: Boolean = false,
    /** Whether this source is a creature */
    val isCreature: Boolean = false,
    /** Whether this source has non-mana activated abilities (utility land/creature) */
    val hasNonManaAbilities: Boolean = false,
    /** Whether tapping this source costs life (pain land) */
    val hasPainCost: Boolean = false,
    /** Amount of life paid when tapping (for pain lands) */
    val painAmount: Int = 0,
    /**
     * Life its controller loses to its own "whenever this becomes tapped" trigger (City of Brass),
     * whatever it is tapped for. Kept apart from [painAmount] because the trigger resolves only
     * after the payment: it makes the source worse to tap, but takes no life the payment needs.
     */
    val tapTriggerPain: Int = 0,
    /** Whether this creature can attack (no summoning sickness or has haste) */
    val canAttack: Boolean = false,
    /**
     * Amount of mana this source produces per tap (e.g., 3 for Elvish Aberration). A *dynamic*
     * amount — Elvish Archdruid's "Add {G} for each Elf you control", Gaea's Cradle, Marwyn — is
     * evaluated against the current board, so this is what the tap would actually yield right now.
     */
    val manaAmount: Int = 1,
    /**
     * Per-kind override of [manaAmount] for a source whose mana abilities yield *different amounts
     * of different kinds* — a Forest that also has a granted "{T}: Add {C}{C}" (Emrakul, the
     * Exigent Doom) taps for {G} **or** {C}{C}, never {G}{G}. Each tap picks one ability, so the
     * amount depends on the kind produced: a color missing here yields [manaAmount]. Empty for the
     * overwhelmingly common source whose every ability yields the same amount. Read through
     * [amountFor].
     */
    val colorAmounts: Map<Color, Int> = emptyMap(),
    /** Colorless counterpart of [colorAmounts]; null means colorless yields [manaAmount]. */
    val colorlessAmount: Int? = null,
    /** Extra mana produced per tap from auras like Elvish Guidance */
    val bonusManaPerTap: Int = 0,
    /** Color of the bonus mana */
    val bonusManaColor: Color? = null,
    /**
     * When true, the bonus mana ([bonusManaPerTap]) is "one mana of any color" (Fertile Ground) —
     * the solver may spend it toward any colored or generic cost. [bonusManaColor] then only acts
     * as the fallback color for any bonus left unspent.
     */
    val bonusManaIsAnyColor: Boolean = false,
    /**
     * How many of [bonusManaPerTap] come from a snow aura. The aura is that mana's source
     * (CR 106.3), so it is snow mana and pays `{S}` whether or not this source is snow
     * (Glittering Frost).
     */
    val bonusManaSnowPerTap: Int = 0,
    /**
     * Extra *colorless* {C} mana produced per tap by an [AdditionalManaOnSourceTap] whose bonus is
     * colorless (Ultima's "tap a land for {C}, add an additional {C}"). Kept separate from
     * [bonusManaPerTap]/[bonusManaColor] because colorless is not a [Color]; floated as a colorless
     * [BonusManaEntry] when the source is tapped, so it can pay {C}/generic pips or land in the pool.
     */
    val bonusManaColorlessPerTap: Int = 0,
    /** How many of [bonusManaColorlessPerTap] come only when this source is tapped for {C} (Ultima). */
    val bonusOnlyForColorless: Int = 0,
    /** How many of [bonusManaPerTap] come only when this source is tapped for a color. */
    val bonusOnlyForColored: Int = 0,
    /**
     * The *additional* fixed-color mana one tap adds beyond its primary leaf, per color — a
     * composite mana ability that adds several kinds at once (Gruul Turf's "{T}: Add {R}{G}",
     * Timeless Lotus's "{T}: Add {W}{U}{B}{R}{G}"). Kept apart from [bonusManaColor], which holds a
     * single color, so every fixed color survives and an aura bonus on the same source can't
     * overwrite it. Floated as one [BonusManaEntry] per color when the source is tapped.
     */
    val compositeBonusMana: Map<Color, Int> = emptyMap(),
    /** Mana spending restriction (e.g., "only for instant/sorcery"). Null = unrestricted. */
    val restriction: ManaRestriction? = null,
    /**
     * Per-color spell riders attached to mana this source produces (e.g. Cavern of
     * Souls' colored mana carries [ManaSpellRider.MakesSpellUncounterable]). Tracked
     * per-color so a fused source with mixed rider/non-rider abilities (e.g. an
     * uncounterable colored ability alongside a plain colorless ability) attributes
     * riders only to the color the rider-bearing ability actually produces.
     */
    val colorRiders: Map<Color, Set<ManaSpellRider>> = emptyMap(),
    /**
     * Spell riders attached to the *colorless* mana this source produces (Boseiju, Who Shelters
     * All's `{T}, Pay 2 life: Add {C}` carries a filtered [ManaSpellRider.MakesSpellUncounterable]).
     * The colorless twin of [colorRiders], kept apart because colorless is not a [Color].
     */
    val colorlessRiders: Set<ManaSpellRider> = emptySet(),
    /** Per-color mana restrictions. Colors not in this map are unrestricted. */
    val colorRestrictions: Map<Color, ManaRestriction> = emptyMap(),
    /**
     * True when this source has multiple mana abilities with mutually-different
     * restrictions (e.g. Steelswarm Operator's two abilities), so the cached aggregate
     * collapses to "unrestricted" and is only correct without a spell/ability payment
     * context. The solver re-runs [findAvailableManaSources] with the context when any
     * cached source carries this flag.
     */
    val hasContextSensitiveAbilities: Boolean = false,
    /**
     * Additional mana cost required (beyond tapping) to produce each color.
     * Entries reflect the *cheapest* ability producing that color on this permanent.
     * For filter lands like Hidden Grotto ({1}, {T}: Add one mana of any color),
     * every color maps to 1 because the only ability producing colors costs {1}.
     * Colors not present in this map can be produced for free (or not at all).
     */
    val colorActivationManaCost: Map<Color, Int> = emptyMap(),
    /** [colorActivationManaCost] for colorless mana: what the cheapest ability making it costs. */
    val colorlessActivationManaCost: Int = 0,
    /**
     * Life required to produce each color, from the *cheapest* ability producing that color.
     * Covers both pain modeled as a cost atom (Starting Town's "{T}, Pay 1 life: Add one mana
     * of any color") and pain modeled as a self-damage side effect (Battlefield Forge's
     * "{T}: Add {R} or {W}. This land deals 1 damage to you."). Colors not in this map are
     * pain-free. Unlike the source-level [hasPainCost]/[painAmount] pair — which only flags a
     * source whose *every* ability pains — this lets the solver see that a mixed source (free
     * "{T}: Add {C}" alongside a painful colored ability) charges life for its colors but not
     * for colorless, so auto-pay can route generic pips through the free ability.
     */
    val colorPainCost: Map<Color, Int> = emptyMap(),
    /**
     * Life required to produce colorless via the cheapest colorless-producing ability
     * (0 = free, the overwhelmingly common case). Only meaningful when [producesColorless].
     */
    val colorlessPainCost: Int = 0,
    /**
     * Tapping this source also requires sacrificing it (e.g. Treasure tokens —
     * "{T}, Sacrifice this artifact: Add one mana of any color"). The auto-pay
     * solver (`solve()`) refuses to pick these because silently sacrificing a
     * permanent would surprise the player; manual mana-source selection menus
     * may offer them so the choice is explicit.
     */
    val requiresSacrifice: Boolean = false,
    /**
     * Colors this source can produce *only* by sacrificing itself, when it also has at
     * least one non-sacrifice mana ability (e.g. Irrigation Ditch — `{T}: Add {W}` plus
     * `{T}, Sacrifice this land: Add {G}{U}`). The source-level [requiresSacrifice] flag
     * stays false for such mixed sources (the {W} path is sacrifice-free), so the auto-pay
     * solver must drop these specific colors instead — otherwise it would silently pick the
     * sacrifice ability to produce {G}/{U}. Manual mana-source selection still offers the
     * sacrifice ability for these colors so the choice is explicit.
     */
    val colorsRequiringSacrifice: Set<Color> = emptySet(),
    /**
     * Tapping this source also requires tapping another permanent (e.g. Springleaf
     * Drum — "{T}, Tap an untapped creature you control: Add one mana of any color").
     * Auto-pay refuses to pick these because silently tapping someone else's permanent
     * choice would surprise the player; manual mana-source selection menus offer the
     * source and the resumer prompts for the secondary tap target. Null when no such
     * sub-cost is present.
     */
    val tapPermanentsSubCost: TapPermanentsSubCost? = null,
    /** Fixed-output {T} choices eligible in an independent planning environment. */
    val exactIndependentTap: Boolean = false,
    /**
     * The colored units one tap makes are each a *different* color ("Add two mana of different
     * colors" — Firemind Vessel, [AddDynamicManaEffect.differentColors]). A tap for color C makes
     * one C; the other `amountFor(C) - 1` units float as any-color bonus mana that excludes C and
     * each other ([BonusManaEntry.excludedColors]), so one tap never pays {G}{G}.
     */
    val differentColors: Boolean = false,
    /** Triggered units whose type is chosen from the mana made by the actual tap. */
    val mirrorManaPerTap: Int = 0,
    /** The original mana must float. Only the separate trigger can pay the immediate pip. */
    internal val mirrorOnly: Boolean = false,
    /** Colorless units made by the tap itself, separate from a triggered {C} bonus. */
    val compositeColorlessMana: Int = 0,
    /** The activation producing the composite leaves. Null is a colorless primary. */
    val compositePrimaryColor: Color? = null,
    /** A cheaper activation of the same color cannot also supply this tap's extra mana. */
    val compositeActivationCost: Int = 0,
    /** Restrictions of the additional leaves only. A mirror is a separate, unrestricted unit. */
    val compositeRestrictions: Map<Color?, ManaRestriction> = emptyMap(),
    /** A more expensive tap for the same color can pay a cost the cheapest tap could not. */
    val largerTaps: Map<Color, PaidTap> = emptyMap(),
) {
    data class PaidTap(val amount: Int, val activationCost: Int)

    internal fun useLargerTaps(): ManaSource {
        if (largerTaps.isEmpty()) return this
        return copy(
            colorAmounts = colorAmounts + largerTaps.mapValues { it.value.amount },
            colorActivationManaCost = colorActivationManaCost + largerTaps.mapValues { it.value.activationCost },
            // The retry needs the paid tap, not the additional colors of a cheaper ability.
            compositeBonusMana = if (compositePrimaryColor in largerTaps) emptyMap() else compositeBonusMana,
            compositeColorlessMana = if (compositePrimaryColor in largerTaps) 0 else compositeColorlessMana,
        )
    }

    val totalBonusMana: Int
        get() = bonusManaPerTap + bonusManaColorlessPerTap + mirrorManaPerTap +
            compositeColorlessMana + compositeBonusMana.values.sum()

    /**
     * Mana one tap yields when it produces [color] (null = colorless). [manaAmount] is the most any
     * of the source's abilities yields; a per-kind entry narrows it for the kind actually produced.
     */
    fun amountFor(color: Color?): Int =
        if (color == null) colorlessAmount ?: manaAmount else colorAmounts[color] ?: manaAmount

    /** Whether the mana this source makes as [color] (null = colorless) may pay a generic symbol. */
    fun paysGenericWith(color: Color?): Boolean =
        ((color?.let { colorRestrictions[it] }) ?: restriction)?.paysGeneric != false

    /** True when some of this source's mana can't pay generic (Jegantha, the Wellspring). */
    val barsGeneric: Boolean
        get() = restriction?.paysGeneric == false || colorRestrictions.values.any { !it.paysGeneric }

    val hasComposite: Boolean get() = compositeBonusMana.isNotEmpty() || compositeColorlessMana > 0

    /** The tap makes just the chosen ability's mana. Triggered bonuses see every type it makes. */
    fun tappedFor(color: Color?): ManaSource {
        val composite = hasComposite && color == compositePrimaryColor &&
            compositeActivationCost <= (if (color == null) colorlessActivationManaCost else colorActivationManaCost[color] ?: 0)
        val lost = if (color == null && !(composite && compositeBonusMana.isNotEmpty())) bonusOnlyForColored else 0
        val lostColorless = if (color != null && !(composite && compositeColorlessMana > 0)) bonusOnlyForColorless else 0
        if (composite == hasComposite && lost == 0 && lostColorless == 0) return this
        return copy(
            compositeBonusMana = if (composite) compositeBonusMana else emptyMap(),
            compositeColorlessMana = if (composite) compositeColorlessMana else 0,
            bonusManaPerTap = bonusManaPerTap - lost,
            bonusManaColorlessPerTap = bonusManaColorlessPerTap - lostColorless,
            bonusOnlyForColored = bonusOnlyForColored - lost,
            bonusOnlyForColorless = bonusOnlyForColorless - lostColorless,
        )
    }

    /** Prefer an unrestricted, free composite tap over a grant duplicating one of its extra colors. */
    fun autoPayChoices(): ManaSource {
        val primary = compositePrimaryColor
        if (!hasComposite || compositeActivationCost > 0 || restriction != null || compositeRestrictions.isNotEmpty() || (primary != null &&
            (primary in colorActivationManaCost || primary in colorPainCost ||
                primary in colorRestrictions || primary in colorsRequiringSacrifice)) ||
            producesColors.none { it != primary && it in compositeBonusMana }
        ) return this
        return copy(producesColors = producesColors.filterTo(mutableSetOf()) { it == primary || it !in compositeBonusMana })
    }

    internal val freeColorlessTap get() = producesColorless && colorlessActivationManaCost == 0 && paysGenericWith(null)

    internal fun freeActivationColor(context: SpellPaymentContext?) =
        availableColorsFor(context).firstOrNull { it !in colorActivationManaCost && paysGenericWith(it) }

    /** The source's colors whose restrictions admit the current payment. */
    fun availableColorsFor(spellContext: SpellPaymentContext?): Set<Color> {
        if (mirrorOnly || colorRestrictions.isEmpty() || spellContext == null) return producesColors
        return producesColors.filter { color ->
            val restriction = colorRestrictions[color]
            restriction == null || restriction.isSatisfiedBy(spellContext)
        }.toSet()
    }
}

/**
 * Secondary tap-permanents sub-cost attached to a tap-based mana ability
 * (e.g. Springleaf Drum's "Tap an untapped creature you control").
 *
 * Mirrors [com.wingedsheep.sdk.scripting.AbilityCost.TapPermanents] but lives on
 * [ManaSource] so consumers don't need to re-resolve the ability's cost shape.
 */
data class TapPermanentsSubCost(
    val count: Int,
    val filter: GameObjectFilter,
    val excludeSelf: Boolean
)

/**
 * Result of solving mana payment.
 *
 * @property sources The mana sources to tap to pay the cost
 * @property manaProduced Map of each source to the mana it will produce for this payment
 */
data class ManaSolution(
    val sources: List<ManaSource>,
    val manaProduced: Map<EntityId, ManaProduction>,
    /**
     * Bonus mana remaining after the solver consumed some to pay the cost. Entries that
     * came from a restricted mana ability retain the restriction so callers can
     * preserve it when adding the leftover to the player's pool — losing the
     * restriction would let an artifact-only or creature-spell-only mana be spent
     * arbitrarily on the next action.
     */
    val remainingBonusMana: List<BonusManaEntry> = emptyList(),
    /**
     * Spell riders consumed by this solution — the union of riders attached to the
     * specific (source, color) slots actually tapped (e.g. Cavern of Souls' colored
     * ability contributes [ManaSpellRider.MakesSpellUncounterable] when tapped for
     * a color, but its colorless `{T}: Add {C}` ability does not).
     */
    val consumedRiders: List<ManaSpellRider> = emptyList(),
    /**
     * For a color-restricted `{X}` cost ("spend only [colors] on X"), the per-color
     * breakdown of mana this solution allocated to the X portion specifically. Empty
     * when the cost has no X restriction. The cast/ability payment path adds this to the
     * mana-spent-on-X accumulator that backs `DynamicAmount.ManaSpentOnX`.
     */
    val xRestrictedManaSpent: Map<Color, Int> = emptyMap(),
    /** Extra units spent on this payment, excluding any spent activating other sources. */
    val spentBonuses: List<BonusManaEntry> = emptyList(),
) {
    val bonusSnowManaSpent: Int get() = spentBonuses.sumOf { if (it.snow) it.amount else 0 }
    val bonusSnowColorsSpent: Set<Color> get() = if (spentBonuses.isEmpty()) emptySet() else spentBonuses.mapNotNullTo(mutableSetOf()) {
        if (it.snow && !it.colorless) it.color else null
    }
}

/**
 * Rebuild the pool before deducting the payment. When only a trigger's copy may pay,
 * the land's own mana must stay tagged with its original source and restriction.
 */
internal fun ManaPool.withTapProduction(state: GameState, solution: ManaSolution): ManaPool {
    var pool = this
    for (source in solution.sources) {
        // A tap spent on a filter's activation contributes no primary mana to the final payment.
        val made = solution.manaProduced[source.entityId] ?: continue
        val tag = ManaProvenanceTracker.sourceTag(state, source.entityId)
        val color = made.color
        val amount = if (color == null) made.colorless else made.amount
        val restriction = color?.let { source.colorRestrictions[it] } ?: source.restriction
        pool = if (restriction != null) {
            val riders = if (color == null) source.colorlessRiders else source.colorRiders[color].orEmpty()
            val units = List(amount) { RestrictedManaEntry(color, restriction, riders, source = tag) } +
                made.extraColors.flatMap { (extra, n) -> List(n) { RestrictedManaEntry(extra, restriction, riders, source = tag) } }
            pool.copy(restrictedMana = pool.restrictedMana + units)
        } else {
            val units = List(amount) { ManaUnit(color, tag) } +
                made.extraColors.flatMap { (extra, n) -> List(n) { ManaUnit(extra, tag) } }
            pool.addProduction(made).copy(manaUnits = pool.manaUnits + units)
        }
    }
    // Activation costs have already been deducted. Add the separate units that paid this cost
    // or floated, retaining tags on a composite tap's other units but not an Aura's bonus.
    if (solution.spentBonuses.isEmpty() && solution.remainingBonusMana.isEmpty()) return pool
    fun credit(entry: BonusManaEntry) {
        if (!entry.countsTowardSpent) return // Excess already included in manaProduced.
        val color = entry.color.takeUnless { entry.colorless }
        val tag = if (entry.ofSource && entry.sourceId != null) ManaProvenanceTracker.sourceTag(state, entry.sourceId) else null
        if (entry.restriction != null) {
            val units = List(entry.amount) { RestrictedManaEntry(color, entry.restriction, source = tag) }
            pool = pool.copy(restrictedMana = pool.restrictedMana + units)
        } else {
            pool = if (color == null) pool.addColorless(entry.amount) else pool.add(color, entry.amount)
            if (tag != null) pool = pool.copy(manaUnits = pool.manaUnits + List(entry.amount) { ManaUnit(color, tag) })
        }
        if (entry.snow) pool = pool.markSnow(color, entry.amount)
    }
    solution.spentBonuses.forEach(::credit)
    solution.remainingBonusMana.forEach(::credit)
    return pool
}

/** Fallback for a tap whose own output must float while an unrestricted trigger pays the cost. */
internal fun ManaSource.restrictedMirrorTap(context: SpellPaymentContext): ManaSource? {
    if (mirrorManaPerTap == 0 || hasContextSensitiveAbilities || differentColors) return null
    val colors = producesColors - availableColorsFor(context)
    val colorless = producesColorless && restriction?.isSatisfiedBy(context) == false
    if (colors.isEmpty() && !colorless) return null
    val keepExtras = if (compositePrimaryColor == null) colorless else compositePrimaryColor in colors
    return copy(
        producesColors = colors, producesColorless = colorless, mirrorOnly = true,
        restriction = restriction.takeIf { colorless },
        compositeBonusMana = if (keepExtras) compositeBonusMana else emptyMap(),
        compositeColorlessMana = if (keepExtras) compositeColorlessMana else 0,
    )
}

internal fun ManaSource.mirrorTypes(primary: Color?) = buildSet<Color?> {
    add(primary)
    addAll(compositeBonusMana.keys)
    if (compositeColorlessMana > 0) add(null)
}

/**
 * A unit of bonus mana that wasn't consumed by the current solve. Carries the source's
 * mana restriction (when any) so the caller can route it back into the floating pool
 * via [ManaPool.addRestricted] instead of [ManaPool.add].
 */
data class BonusManaEntry(
    val color: Color,
    val amount: Int = 1,
    val restriction: ManaRestriction? = null,
    /**
     * When true this bonus mana may be spent toward a cost of any color (Fertile Ground's
     * "one mana of any color"). [color] then only acts as the fallback if the bonus is left
     * unspent and lands in the pool.
     */
    val anyColor: Boolean = false,
    /**
     * When true this entry is colorless excess from a multi-mana colorless source (e.g. the
     * second {C} of Sol Ring's "{T}: Add {C}{C}"). It can pay generic and {C} costs but never
     * a colored pip; [color] is an unused placeholder and the entry floats back as colorless.
     */
    val colorless: Boolean = false,
    /**
     * True when this entry is genuinely-extra mana from an aura tap-bonus (Shimmerwilds Growth,
     * Fertile Ground, Wild Growth, …) that is NOT already reflected in [ManaSolution.manaProduced].
     * Consuming such an entry to pay a pip therefore contributes its color to the mana-spent tally
     * (so "if {B}{B} was spent" gates like Deceit's see the bonus black mana). It is false for
     * multi-mana excess (e.g. a 3-green source), whose full amount the solver already records in
     * [manaProduced] — counting that again would double the spend.
     */
    val countsTowardSpent: Boolean = false,
    /**
     * The source whose tap produced this entry. A source's own bonus mana arrives only *after*
     * its activation cost is paid, so it can never pay that cost (Dimir Signet's second mana
     * must not fund its own {1}).
     */
    val sourceId: EntityId? = null,
    /** Mana from a snow source (CR 107.4h): it is marked snow when it floats, and counts as `{S}` spent. */
    val snow: Boolean = false,
    /**
     * Colors an [anyColor] entry may *not* become — the units of a "different colors" tap
     * ([ManaSource.differentColors]) exclude the colors that tap already made, plus any color the
     * ability can't make at all. Each unit spent as a color adds that color here, so the
     * remaining units stay distinct. [color] is always a color outside this set (the fallback).
     */
    val excludedColors: Set<Color> = emptySet(),
    /** Nonempty for one unit that can copy any of these types. Null denotes colorless. */
    val mirrorTypes: Set<Color?> = emptySet(),
    /** The tap itself made this unit. A separate trigger (e.g. an Aura or mirror) doesn't inherit its tag. */
    val ofSource: Boolean = true,
)

/**
 * Alternative abilities contribute only the chosen primary type. Composite leaves add all their
 * types, while other tap bonuses and mana already in the pool are never eligible to be copied.
 */
private fun MutableList<BonusManaEntry>.floatColorlessAndMirrors(source: ManaSource, primary: Color?) {
    if (source.compositeColorlessMana > 0) add(BonusManaEntry(
        Color.WHITE, source.compositeColorlessMana, source.compositeRestrictions[null],
        colorless = true, countsTowardSpent = true, sourceId = source.entityId, snow = source.isSnow
    ))
    val triggered = source.bonusManaColorlessPerTap
    if (triggered > 0) add(BonusManaEntry(Color.WHITE, triggered, colorless = true, ofSource = false,
        countsTowardSpent = true, sourceId = source.entityId))
    if (source.mirrorManaPerTap == 0) return
    val types = source.mirrorTypes(primary)
    repeat(source.mirrorManaPerTap) {
        add(BonusManaEntry(primary ?: Color.WHITE, colorless = primary == null, countsTowardSpent = true,
            sourceId = source.entityId, mirrorTypes = types, ofSource = false))
    }
}

/**
 * The mana a single source produces for a payment.
 */
data class ManaProduction(
    val color: Color? = null,
    val amount: Int = 1,
    val colorless: Int = 0,
    /** The source is a snow permanent, so this mana pays `{S}` once it floats (CR 107.4h). */
    val snow: Boolean = false,
    /**
     * Further colored units the same activation made beside [amount] of [color] — the other
     * colors of a "two mana of different colors" tap ([ManaSource.differentColors]).
     */
    val extraColors: Map<Color, Int> = emptyMap(),
) {
    /** The colors of this mana — empty for colorless. "The mana that land produced" (C.A.M.P.). */
    val producedColors: Set<Color> get() = setOfNotNull(color) + extraColors.keys

    /** How much mana this is — [amount] of [color], or [colorless] when it has no color. */
    val total: Int get() = (if (color != null) amount else colorless) + extraColors.values.sum()

    /** Every colored unit by color: [amount] of [color] plus [extraColors]. */
    val coloredAmounts: Map<Color, Int> get() {
        val primary = color ?: return extraColors
        return extraColors + (primary to (extraColors[primary] ?: 0) + amount)
    }
}

/**
 * Solves mana payment by finding which lands/sources to tap for AutoPay.
 *
 * The solver uses a greedy algorithm:
 * 1. Pay colored costs first, using sources that ONLY produce that color when possible
 * 2. Pay colorless costs with sources that only produce colorless
 * 3. Pay generic costs with any remaining sources
 *
 * This heuristic preserves flexibility by saving multi-color lands for later.
 *
 * @param cardRegistry Optional registry to look up card definitions for mana abilities.
 *                     When provided, non-land permanents with mana abilities can be used as sources.
 */
/**
 * Tap-priority cost of each mana a generic-payment tap would make beyond what is still owed.
 * Above a basic land with a hand-colour penalty (~5) and a utility land (~10-14), below a pain
 * land (~16+) and an attacking mana creature (~20+): floating a mana beats taking damage or
 * losing an attacker, never beats tapping a plain land.
 */
private const val WASTED_MANA_PENALTY = 15

/** How many snow-source reservations [ManaSolver.solve] tries for a cost's `{S}` pips. */
private const val MAX_SNOW_RESERVATIONS = 64

class ManaSolver private constructor(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    private val scopedPlanner: (() -> ScopedManaActivationPlanner)?,
    private val reservedLife: Int,
) {
    constructor(cardRegistry: CardRegistry, predicateEvaluator: PredicateEvaluator,
        scopedPlanner: (() -> ScopedManaActivationPlanner)? = null) : this(cardRegistry, predicateEvaluator, scopedPlanner, 0)

    fun reservingLife(amount: Int): ManaSolver = ManaSolver(cardRegistry, predicateEvaluator, scopedPlanner, amount)

    private val conditionEvaluator = predicateEvaluator.conditions
    private val dynamicAmountEvaluator = predicateEvaluator.amounts

    // Auto-tap asks the same kernel the enumerators and ActivateAbilityHandler do, so it never taps
    // a mana ability they would refuse (or skips one they would allow).
    private val legality = LegalityKernel(cardRegistry, conditionEvaluator)

    // The activation locks and taxes a mana ability obeys (Phyrexian Revoker, Oppressive Rays) are
    // read by the same CastPermissionUtils the enumerators and ActivateAbilityHandler use.
    private val castPermissions by lazy(LazyThreadSafetyMode.PUBLICATION) {
        CastPermissionUtils(cardRegistry, predicateEvaluator, conditionEvaluator)
    }

    // One payment check runs several source walks over the same state; they share one gate so its
    // battlefield scan and per-source verdicts are paid once per (state, player), not once per walk.
    @Volatile private var lastActivationGate: ManaAbilityActivationGate? = null

    /** The "may auto-pay tap this source" check — see [ManaAbilityActivationGate]. */
    private fun manaActivationGate(state: GameState, playerId: EntityId): ManaAbilityActivationGate {
        lastActivationGate?.takeIf { it.isFor(state, playerId) }?.let { return it }
        return ManaAbilityActivationGate(state, playerId, cardRegistry, predicateEvaluator) { castPermissions }
            .also { lastActivationGate = it }
    }

    /** The five subtypes that grant a land its intrinsic `{T}: Add …` mana ability (CR 305.6). */
    private val basicLandSubtypeNames = setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

    /**
     * Finds a valid set of mana sources to pay the cost.
     *
     * @param state The current game state
     * @param playerId The player who needs to pay
     * @param cost The mana cost to pay
     * @param xValue The value of X (for X-cost spells)
     * @return A solution describing which sources to tap, or null if the cost cannot be paid
     */
    fun solve(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        xValue: Int = 0,
        excludeSources: Set<EntityId> = emptySet(),
        spellContext: SpellPaymentContext? = null,
        precomputedSources: List<ManaSource>? = null,
        /**
         * Colors that may be spent on the `{X}` portion of [cost] ("spend only [colors] on X").
         * Empty (default) means X behaves like ordinary generic. When non-empty, the X mana is
         * paid by a dedicated pass that only taps sources able to produce one of these colors,
         * and the per-color amount is reported in [ManaSolution.xRestrictedManaSpent].
         */
        xManaRestriction: Set<Color> = emptySet()
    ): ManaSolution? {
        cost.colorlessHybridChoices()?.let { choices ->
            return choices.firstNotNullOfOrNull {
                solve(state, playerId, it, xValue, excludeSources, spellContext, precomputedSources, xManaRestriction)
            }
        }
        if (cost.snowCount > 0) {
            return solveWithSnow(state, playerId, cost, xValue, excludeSources, spellContext, precomputedSources, xManaRestriction)
        }
        val sources = autoPaySources(state, playerId, excludeSources, spellContext, precomputedSources)
        fun tryPayment(available: List<ManaSource>): ManaSolution? {
            fun solveWith(preferBarred: Boolean = false, preferColorless: Boolean = false) =
                solveOnce(state, playerId, cost, xValue, spellContext, available, xManaRestriction, preferBarred, preferColorless)
            return solveWith()
                // Mana that can't pay generic (Jegantha) is only useful on colored pips.
                ?: if (available.any { it.barsGeneric }) solveWith(preferBarred = true) else null
                // Ultima rewards tapping for colorless. Save those sources for {C} on a retry.
                ?: if (available.any { it.bonusOnlyForColorless > 0 }) solveWith(preferColorless = true) else null
        }
        fun tryTaps(taps: List<ManaSource>) = tryPayment(taps)
            // A grant can offer {T}: Add {G} beside a costlier devotion ability. Never take
            // the larger amount for the cheaper price. Retry only when both choices exist.
            ?: if (taps.any { it.largerTaps.isNotEmpty() }) tryPayment(taps.map { it.useLargerTaps() }) else null
        tryTaps(sources)?.let { return it }
        if (spellContext == null) return null

        // A spending restriction on a land's own mana does not prevent tapping it for
        // an unrestricted trigger. Prefer ordinary taps, then try these alternatives.
        val raw = precomputedSources ?: findAvailableManaSources(state, playerId)
        if (raw.none { it.mirrorManaPerTap > 0 && (it.restriction != null || it.colorRestrictions.isNotEmpty()) }) return null
        val alternatives = autoPaySources(state, playerId, excludeSources, null, raw)
            .mapNotNull { it.restrictedMirrorTap(spellContext) }.associateBy { it.entityId }
        if (alternatives.isEmpty()) return null
        return tryTaps(sources.filterNot { it.entityId in alternatives } + alternatives.values)
    }

    private fun solveOnce(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        xValue: Int,
        spellContext: SpellPaymentContext?,
        availableSources: List<ManaSource>,
        xManaRestriction: Set<Color>,
        /** Tap sources whose mana can't pay generic for colored pips before any other source. */
        preferGenericBarred: Boolean = false,
        /** Tap a source that makes more as {C} for {C} where it can, and for a colored pip last. */
        preferColorless: Boolean = false,
    ): ManaSolution? {
        if (availableSources.isEmpty() && cost.cmc > 0) return null

        // Analyze hand to inform smart tapping decisions
        val handRequirements = analyzeHandRequirements(state, playerId)

        // Count available sources per color for hand-awareness (respecting per-color restrictions)
        val availableSourcesByColor = mutableMapOf<Color, Int>()
        for (color in Color.entries) {
            availableSourcesByColor[color] = availableSources.count { it.availableColorsFor(spellContext).contains(color) }
        }

        // Track which sources we've used
        val usedSources = mutableListOf<ManaSource>()
        val manaProduced = mutableMapOf<EntityId, ManaProduction>()
        var remainingSources = availableSources.toMutableList()

        // Track bonus mana from auras and excess mana from multi-mana sources. The list
        // preserves the originating restriction (if any) per entry so unconsumed bonus
        // mana retains its restriction when it lands in the player's pool.
        val bonusManaPool = mutableListOf<BonusManaEntry>()

        // A filter's production is unavailable to other filters until its own cost is covered.
        val unpaidActivations = mutableMapOf<EntityId, Int>()
        fun charge(source: ManaSource, primary: Color?) {
            val cost = if (primary == null) source.colorlessActivationManaCost
                else source.colorActivationManaCost[primary] ?: 0
            if (cost > 0) unpaidActivations[source.entityId] = cost
        }

        val spentBonuses = mutableListOf<BonusManaEntry>()
        fun creditBonus(entry: BonusManaEntry, color: Color?) {
            if (entry.countsTowardSpent) spentBonuses += entry.copy(
                color = color ?: Color.WHITE, colorless = color == null, amount = 1
            )
        }

        // The extra fixed colors of a composite tap (Timeless Lotus's {U}{B}{R}{G} beside its {W}),
        // one entry per color. Genuinely-extra mana, not in `manaProduced` — count it when spent.
        fun floatCompositeBonus(source: ManaSource) {
            for ((color, amount) in source.compositeBonusMana) {
                bonusManaPool.add(BonusManaEntry(color, amount, source.compositeRestrictions[color],
                    countsTowardSpent = true, sourceId = source.entityId, snow = source.isSnow))
            }
        }

        // The aura tap-bonus of [source] as bonus-pool entries, split into its snow and non-snow
        // shares. Genuinely-extra mana, not in `manaProduced` — count it when spent.
        fun floatAuraBonus(source: ManaSource) {
            if (source.bonusManaPerTap <= 0 || (source.bonusManaColor == null && !source.bonusManaIsAnyColor)) return
            bonusManaPool.addAll(auraBonusEntries(source, source.bonusManaPerTap))
        }

        // Colors each "different colors" tap committed beyond its primary unit, per source —
        // folded into that source's ManaProduction.extraColors when the solution is built.
        val differentColorPicks = mutableMapOf<EntityId, MutableList<Color>>()
        fun floatDifferentColorUnits(source: ManaSource, primary: Color, units: Int) {
            val excluded = (Color.entries.toSet() - source.producesColors) + primary
            val fallback = Color.entries.firstOrNull { it !in excluded } ?: return
            bonusManaPool.add(BonusManaEntry(fallback, units, source.colorRestrictions[primary] ?: source.restriction,
                anyColor = true, sourceId = source.entityId, snow = source.isSnow, excludedColors = excluded,
                countsTowardSpent = source.entityId !in manaProduced))
        }
        // Commit one unit of a "different colors" entry as [color]: the rest of the entry may no
        // longer become it. Returns the entry with one fewer unit.
        fun commitDifferentColorUnit(entry: BonusManaEntry, color: Color): BonusManaEntry {
            entry.sourceId?.let { differentColorPicks.getOrPut(it) { mutableListOf() }.add(color) }
            val excluded = entry.excludedColors + color
            val fallback = Color.entries.firstOrNull { it !in excluded }
            return if (fallback == null) entry.copy(amount = 0, excludedColors = excluded)
                else entry.copy(amount = entry.amount - 1, color = fallback, excludedColors = excluded)
        }

        // Helper to update available counts when a source is used
        fun useSource(candidate: ManaSource, colorUsed: Color?) {
            val source = candidate.tappedFor(colorUsed)
            usedSources.add(source)
            charge(source, colorUsed)
            remainingSources.remove(candidate)
            for (color in source.producesColors) {
                availableSourcesByColor[color] = (availableSourcesByColor[color] ?: 1) - 1
            }
            // Track excess mana from multi-mana sources (e.g., Elvish Aberration produces 3 green).
            // Inherit the source's restriction for that color so leftover restricted mana
            // remains restricted in the pool.
            // The amount is the produced kind's own (ManaSource.amountFor): a Forest with a granted
            // "{T}: Add {C}{C}" leaves one {C} over when tapped for colorless, none when tapped for {G}.
            val producedAmount = source.amountFor(colorUsed)
            val activationPayer = source.entityId !in manaProduced
            if (source.mirrorOnly) {
                val restriction = colorUsed?.let { source.colorRestrictions[it] } ?: source.restriction
                bonusManaPool += BonusManaEntry(colorUsed ?: Color.WHITE, producedAmount, restriction,
                    colorless = colorUsed == null, countsTowardSpent = activationPayer,
                    sourceId = source.entityId, snow = source.isSnow)
            } else if (producedAmount > 1 && colorUsed != null && source.differentColors) {
                // "Two mana of different colors": the tap made one [colorUsed]; the rest are any
                // other colors, decided when spent (or at the end, if they float).
                floatDifferentColorUnits(source, colorUsed, producedAmount - 1)
            } else if (producedAmount > 1) {
                if (colorUsed != null) {
                    val restrictionForExcess = source.colorRestrictions[colorUsed] ?: source.restriction
                    bonusManaPool.add(BonusManaEntry(colorUsed, producedAmount - 1, restrictionForExcess,
                        countsTowardSpent = activationPayer, sourceId = source.entityId, snow = source.isSnow))
                } else if (source.producesColorless) {
                    // Colorless excess (e.g. the second {C} of Sol Ring's "{T}: Add {C}{C}").
                    // Float it as colorless so a later generic/{C} pip can consume it, or it
                    // lands in the pool — instead of being silently dropped.
                    bonusManaPool.add(
                        BonusManaEntry(Color.WHITE, producedAmount - 1, source.restriction, colorless = true,
                            countsTowardSpent = activationPayer, sourceId = source.entityId, snow = source.isSnow)
                    )
                }
            }
            // Collect bonus mana from auras attached to this source (no restriction —
            // the aura grants extra mana on top of the source's printed ability).
            floatAuraBonus(source)
            floatCompositeBonus(source)
            bonusManaPool.floatColorlessAndMirrors(source, colorUsed)
            if (source.mirrorOnly) {
                // The trigger pays this pip. A filter's activation doesn't count as spell spend.
                val copy = bonusManaPool.removeLast()
                if (!activationPayer) creditBonus(copy, colorUsed)
            }
        }

        fun commitColoredUnit(entry: BonusManaEntry, color: Color) = when {
            entry.mirrorTypes.isNotEmpty() -> entry.copy(color = color, colorless = false, amount = 0)
            entry.excludedColors.isNotEmpty() -> commitDifferentColorUnit(entry, color)
            else -> entry.copy(amount = entry.amount - 1)
        }

        fun BonusManaEntry.available() = amount > 0 && restriction?.isEligibleForPayment(spellContext) != false

        fun spendBonusMana(color: Color): Boolean {
            // Spend a fixed unit first, then a constrained mirror, then any-color mana.
            val idx = bonusManaPool.indexOfFirst {
                it.color == color && !it.colorless && !it.anyColor && it.available() && it.mirrorTypes.isEmpty()
            }
                .takeIf { it >= 0 }
                ?: bonusManaPool.indexOfFirst { it.amount > 0 && color in it.mirrorTypes }.takeIf { it >= 0 }
                ?: bonusManaPool.indexOfFirst { it.anyColor && it.available() && color !in it.excludedColors }
            if (idx < 0) return false
            val entry = bonusManaPool[idx]
            bonusManaPool[idx] = commitColoredUnit(entry, color)
            creditBonus(entry, color)
            return true
        }

        // Helper to spend one bonus mana of any color for a generic cost. Same FIFO
        // policy as [spendBonusMana].
        fun spendAnyBonusMana(forActivation: Boolean = false): Boolean {
            val idx = bonusManaPool.indexOfFirst {
                it.available() && it.restriction?.paysGeneric != false &&
                    (!forActivation || it.sourceId == null || it.sourceId !in unpaidActivations)
            }
            if (idx < 0) return false
            val entry = bonusManaPool[idx]
            // A "different colors" unit paying generic still has to be some color; commit its fallback.
            bonusManaPool[idx] = if (entry.excludedColors.isNotEmpty()) commitDifferentColorUnit(entry, entry.color)
                else entry.copy(amount = entry.amount - 1)
            if (!forActivation) {
                creditBonus(entry, entry.color.takeUnless { entry.colorless })
            } else if (entry.excludedColors.isNotEmpty()) {
                // The tap made this color, but it never reached the final payment.
                differentColorPicks[entry.sourceId]?.removeLast()
            } else if (!entry.countsTowardSpent && entry.sourceId != null) {
                // A primary unit spent on a filter must also leave the pool reconstruction.
                manaProduced.computeIfPresent(entry.sourceId) { _, made ->
                    if (made.color == null) made.copy(colorless = made.colorless - 1)
                    else made.copy(amount = made.amount - 1)
                }
            }
            return true
        }

        // Helper to spend one colorless bonus mana for a {C} pip — only colorless excess
        // (e.g. Sol Ring's second {C}) qualifies; colored bonus mana can't pay {C}.
        fun spendColorlessBonusMana(): Boolean {
            val idx = bonusManaPool.indexOfFirst { it.colorless && it.available() && it.mirrorTypes.isEmpty() }
                .takeIf { it >= 0 }
                ?: bonusManaPool.indexOfFirst { it.amount > 0 && null in it.mirrorTypes }
            if (idx < 0) return false
            val entry = bonusManaPool[idx]
            bonusManaPool[idx] = entry.copy(amount = entry.amount - 1, colorless = true)
            creditBonus(entry, null)
            return true
        }

        // Taps [source] with every unit it makes — printed mana included — routed into the bonus
        // pool, so later pips draw on whichever units they need and the rest floats back.
        fun tapIntoBonusPool(untapped: ManaSource) {
            val primaryColor = payerKind(untapped, preferColorless, untapped.availableColorsFor(spellContext))
            val source = untapped.tappedFor(primaryColor)
            usedSources.add(source)
            remainingSources.remove(untapped)
            charge(source, primaryColor)
            for (c in source.producesColors) {
                availableSourcesByColor[c] = (availableSourcesByColor[c] ?: 1) - 1
            }
            // Printed mana → recorded as produced (mana-spent tally) and routed into the bonus pool
            // so the generic pass can consume it (or it floats back to the player's pool).
            if (primaryColor != null && source.differentColors && source.amountFor(primaryColor) > 1) {
                manaProduced[source.entityId] = ManaProduction(color = primaryColor, amount = 1)
                bonusManaPool.add(BonusManaEntry(primaryColor, 1,
                    source.colorRestrictions[primaryColor] ?: source.restriction, sourceId = source.entityId, snow = source.isSnow))
                floatDifferentColorUnits(source, primaryColor, source.amountFor(primaryColor) - 1)
            } else if (primaryColor != null) {
                manaProduced[source.entityId] = ManaProduction(color = primaryColor, amount = source.amountFor(primaryColor))
                bonusManaPool.add(BonusManaEntry(primaryColor, source.amountFor(primaryColor),
                    source.colorRestrictions[primaryColor] ?: source.restriction, sourceId = source.entityId, snow = source.isSnow))
            } else {
                manaProduced[source.entityId] = ManaProduction(colorless = source.amountFor(null))
                bonusManaPool.add(BonusManaEntry(Color.WHITE, source.amountFor(null), source.restriction,
                    colorless = true, sourceId = source.entityId, snow = source.isSnow))
            }
            floatAuraBonus(source)
            floatCompositeBonus(source)
            bonusManaPool.floatColorlessAndMirrors(source, primaryColor)
        }

        // Helper for a colored pip that no *printed* source can produce, but an as-yet-untapped
        // source carries an aura tap-bonus that can (Fertile Ground's "one mana of any color", or a
        // fixed-color bonus matching the pip). Tapping such a source yields its printed mana PLUS the
        // bonus; both flow into the bonus pool so the printed mana stays available for later passes
        // (or floats), and one bonus is spent on this pip. Returns false when no bonus source fits.
        //
        // Without this, the colored pass — which runs before any source is tapped — sees an empty
        // bonus pool and bails on a pip like {R} when the player's only red comes from a Fertile
        // Ground forest, even though tapping that forest would produce it.
        fun payColoredPipFromAuraBonus(color: Color): Boolean {
            val source = remainingSources.firstOrNull { untapped ->
                val src = untapped.tappedFor(payerKind(untapped, preferColorless, untapped.availableColorsFor(spellContext)))
                (src.bonusManaPerTap > 0 && (src.bonusManaIsAnyColor || src.bonusManaColor == color)) ||
                    (src.compositeBonusMana[color] ?: 0) > 0
            } ?: return false
            tapIntoBonusPool(source)
            return spendBonusMana(color)
        }

        val spendingColors = ManaSpendingRules.colors(
            ManaSpendingRules.grants(state, playerId), includeUnowned = spellContext?.isUnownedPayment == true
        ).withSubstitute(spellContext?.substituteColor)
        // "Spend colorless mana / mana from snow sources as though it were mana of any color" for
        // this spell (CR 609.4b): every colored pip may fall back to a colorless (or any snow)
        // source once its own colors run out.
        val colorlessAsAnyColor = spellContext?.spendAsAnyColor == com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor.COLORLESS
        val snowAsAnyColor = spellContext?.spendAsAnyColor == com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor.SNOW
        val substitutes = spendingColors.isNotEmpty() || colorlessAsAnyColor || snowAsAnyColor
        // The mana a snow source taps for when it stands in for a colored pip: its first color,
        // or colorless. Null when the rider is off or the source isn't snow.
        fun snowStandIn(source: ManaSource): PlannedSnowMana? {
            if (!snowAsAnyColor || !source.isSnow) return null
            val color = source.availableColorsFor(spellContext).firstOrNull()
            return when {
                color != null -> PlannedSnowMana(color)
                source.producesColorless -> PlannedSnowMana(null)
                else -> null
            }
        }
        fun payableColors(colors: List<Color>): List<Color> = spendingColors.payableColors(colors)
        val asColorless = spendingColors[null].orEmpty().filterNotNull()
        // Colorless may stand in for a colored pip under the spell's own rider or a player-wide
        // "spend mana as though it were mana of any color" permission (Mycosynth Lattice).
        fun colorlessPays(required: List<Color>): Boolean = required.isNotEmpty() &&
            (colorlessAsAnyColor || required.any { null in spendingColors[it].orEmpty() })
        fun payWithAllowedColors(required: List<Color>, colors: List<Color> = payableColors(required)): Boolean {
            if (colors.any { spendBonusMana(it) }) return true
            // Already-floating colorless costs no tap, so it beats tapping a new colored source.
            if (colorlessPays(required) && spendColorlessBonusMana()) return true
            val best = colors.mapNotNull { color ->
                findBestSourceForColor(remainingSources, color, handRequirements, availableSourcesByColor, spellContext,
                    preferGenericBarred, preferColorless)
                    ?.let { it to color }
            }.minWithOrNull(compareBy<Pair<ManaSource, Color>>(
                // Prefer native colors before spending substitutes that another pip may need.
                { (_, color) -> color !in required },
                { (source, color) -> if (preferGenericBarred && !source.paysGenericWith(color)) 0 else 1 },
                { (source, color) -> calculateTapPriority(source, handRequirements, availableSourcesByColor) +
                    painPenalty(source, source.colorPainCost[color] ?: 0) }
            ))
            if (best != null) {
                val (source, color) = best
                manaProduced[source.entityId] = ManaProduction(color = color, amount = source.amountFor(color))
                useSource(source, color)
                return true
            }
            if (colorlessPays(required)) {
                val colorlessSource = remainingSources.filter { it.producesColorless }.minByOrNull {
                    calculateTapPriority(it, handRequirements, availableSourcesByColor) + painPenalty(it, it.colorlessPainCost)
                }
                if (colorlessSource != null) {
                    manaProduced[colorlessSource.entityId] = ManaProduction(colorless = colorlessSource.amountFor(null))
                    useSource(colorlessSource, null)
                    return true
                }
            }
            if (required.isNotEmpty()) {
                val snowSource = remainingSources.mapNotNull { source -> snowStandIn(source)?.let { source to it } }
                    .minByOrNull { (source, _) -> calculateTapPriority(source, handRequirements, availableSourcesByColor) }
                if (snowSource != null) {
                    val (source, mana) = snowSource
                    manaProduced[source.entityId] = if (mana.color == null) ManaProduction(colorless = source.amountFor(null))
                        else ManaProduction(color = mana.color, amount = source.amountFor(mana.color))
                    useSource(source, mana.color)
                    return true
                }
            }
            return colors.any { payColoredPipFromAuraBonus(it) }
        }
        // Preserve scarce, un-substitutable colors for their strict pips.
        // Retry pass: a source whose mana can't pay generic (Jegantha's {W}{U}{B}{R}{G}) is worth
        // tapping only for colored pips, so tap it up front for every color the cost asks for and
        // let those pips draw on its units before any land the generic part needs.
        if (preferGenericBarred) {
            val wanted = cost.symbols.flatMap { it.colors }.toSet()
            availableSources.filter { source ->
                source.barsGeneric && source.colorActivationManaCost.isEmpty() && source.colorPainCost.isEmpty() &&
                    (source.availableColorsFor(spellContext) + source.compositeBonusMana.keys).any { it in wanted }
            }.forEach(::tapIntoBonusPool)
        }

        val paymentSymbols = if (!substitutes) cost.symbols else cost.symbols.sortedBy { symbol ->
            when (symbol) {
                is ManaSymbol.Colored -> payableColors(listOf(symbol.color)).size
                is ManaSymbol.Phyrexian -> payableColors(listOf(symbol.color)).size
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> payableColors(listOf(symbol.color1, symbol.color2)).size
                else -> 6
            }
        }

        // Single-unit sources admit a bounded bipartite matching. Reserving by accepted-color
        // count alone is insufficient when two permissions share only some actual sources.
        // Sources with activation costs or extra production retain the accounting path below.
        data class PlannedPip(val source: ManaSource, val color: Color?)
        val plannedPips = mutableMapOf<Int, PlannedPip>()
        val strictColors = paymentSymbols.flatMap { symbol ->
            when (symbol) {
                is ManaSymbol.Colored -> payableColors(listOf(symbol.color))
                is ManaSymbol.Phyrexian -> payableColors(listOf(symbol.color))
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> payableColors(listOf(symbol.color1, symbol.color2))
                else -> emptyList()
            }
        }.toSet()
        val needsColorless = paymentSymbols.any { it is ManaSymbol.Colorless } ||
            (strictColors.isNotEmpty() && (colorlessAsAnyColor || spendingColors.values.any { null in it }))
        val matchingSources = if (!substitutes) emptyList() else remainingSources.filter { source ->
            val relevant = source.availableColorsFor(spellContext).any { it in strictColors } ||
                (needsColorless && source.producesColorless)
            (relevant || (strictColors.isNotEmpty() && snowStandIn(source) != null)) && source.totalBonusMana == 0 &&
                source.colorlessActivationManaCost == 0 && source.colorActivationManaCost.values.all { it == 0 } &&
                source.producesColors.all { source.amountFor(it) == 1 } &&
                (!source.producesColorless || source.amountFor(null) == 1)
        }
        val useSourceMatching = substitutes
        if (useSourceMatching) {
            val choices = paymentSymbols.map { symbol ->
                val required = when (symbol) {
                    is ManaSymbol.Colored -> listOf(symbol.color)
                    is ManaSymbol.Phyrexian -> listOf(symbol.color)
                    is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> listOf(symbol.color1, symbol.color2)
                    else -> emptyList()
                }
                val allowed = payableColors(required)
                matchingSources.flatMap { source ->
                    if (symbol is ManaSymbol.Colorless) {
                        source.availableColorsFor(spellContext).filter { it in asColorless }.map { PlannedPip(source, it) } +
                            (if (source.producesColorless) listOf(PlannedPip(source, null)) else emptyList())
                    } else source.availableColorsFor(spellContext).filter { it in allowed }
                        .map { PlannedPip(source, it) } +
                        (if (colorlessPays(required) && source.producesColorless)
                            listOf(PlannedPip(source, null)) else emptyList()) +
                        (snowStandIn(source)?.takeIf { required.isNotEmpty() && it.color !in allowed }
                            ?.let { listOf(PlannedPip(source, it.color)) } ?: emptyList())
                }.distinct().sortedWith(compareBy<PlannedPip>(
                    // Native color first, then a substitute color, then colorless standing in.
                    { when { it.color in required -> 0; it.color != null || required.isEmpty() -> 1; else -> 2 } },
                    { calculateTapPriority(it.source, handRequirements, availableSourcesByColor) +
                        painPenalty(it.source, if (it.color == null) it.source.colorlessPainCost else it.source.colorPainCost[it.color] ?: 0) }
                ))
            }
            val occupied = mutableMapOf<EntityId, Int>()
            fun assign(pip: Int, visited: MutableSet<EntityId>): Boolean {
                for (choice in choices[pip]) {
                    if (!visited.add(choice.source.entityId)) continue
                    val previous = occupied[choice.source.entityId]
                    if (previous == null || assign(previous, visited)) {
                        occupied[choice.source.entityId] = pip
                        plannedPips[pip] = choice
                        return true
                    }
                }
                return false
            }
            val strict = paymentSymbols.indices.filter { index ->
                when (paymentSymbols[index]) {
                    is ManaSymbol.Colored, is ManaSymbol.Phyrexian,
                    is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian, is ManaSymbol.Colorless -> true
                    else -> false
                }
            }
            for (pip in strict.sortedBy { choices[it].size }) {
                if (!assign(pip, mutableSetOf())) {
                    // Complex production may cover the shortfall; use the existing accounting
                    // path with no partial reservations rather than rejecting a payable cost.
                    plannedPips.clear()
                    break
                }
            }
        }

        // 1. Pay colored costs first (most constrained)
        for ((symbolIndex, symbol) in paymentSymbols.withIndex()) {
            val planned = plannedPips[symbolIndex]
            if (planned != null) {
                manaProduced[planned.source.entityId] = if (planned.color == null)
                    ManaProduction(colorless = 1) else ManaProduction(color = planned.color)
                useSource(planned.source, planned.color)
                continue
            }
            when (symbol) {
                is ManaSymbol.Colored -> {
                    if (substitutes) {
                        if (!payWithAllowedColors(listOf(symbol.color))) return null
                        continue
                    }
                    // Try bonus mana first
                    if (spendBonusMana(symbol.color)) continue

                    val source = findBestSourceForColor(remainingSources, symbol.color, handRequirements, availableSourcesByColor, spellContext, preferGenericBarred, preferColorless)
                    if (source == null) {
                        // No printed source makes this color. Fall back to an aura tap-bonus
                        // (e.g. only a Fertile Ground forest can supply the {R}).
                        if (payColoredPipFromAuraBonus(symbol.color)) continue
                        return null // Can't pay this colored cost
                    }

                    manaProduced[source.entityId] = ManaProduction(color = symbol.color, amount = source.amountFor(symbol.color))
                    useSource(source, symbol.color)

                    // Check if the bonus mana from this source can pay remaining colored costs
                    // (handled naturally on next iteration via spendBonusMana)
                }
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> {
                    if (substitutes) {
                        if (!payWithAllowedColors(listOf(symbol.color1, symbol.color2))) return null
                        continue
                    }
                    // Try bonus mana first
                    if (spendBonusMana(symbol.color1)) continue
                    if (spendBonusMana(symbol.color2)) continue

                    // Try first color, then second - use priority to pick the best
                    val source1 = findBestSourceForColor(remainingSources, symbol.color1, handRequirements, availableSourcesByColor, spellContext, preferGenericBarred, preferColorless)
                    val source2 = findBestSourceForColor(remainingSources, symbol.color2, handRequirements, availableSourcesByColor, spellContext, preferGenericBarred, preferColorless)

                    val source = when {
                        source1 == null && source2 == null -> {
                            // Neither color has a printed source; try an aura tap-bonus for either.
                            if (payColoredPipFromAuraBonus(symbol.color1)) continue
                            if (payColoredPipFromAuraBonus(symbol.color2)) continue
                            return null
                        }
                        source1 == null -> source2!!
                        source2 == null -> source1
                        preferGenericBarred && source1.paysGenericWith(symbol.color1) != source2.paysGenericWith(symbol.color2) ->
                            if (source1.paysGenericWith(symbol.color1)) source2 else source1
                        else -> {
                            // Pick the source with lower priority (tap it first)
                            val priority1 = calculateTapPriority(source1, handRequirements, availableSourcesByColor) +
                                painPenalty(source1, source1.colorPainCost[symbol.color1] ?: 0)
                            val priority2 = calculateTapPriority(source2, handRequirements, availableSourcesByColor) +
                                painPenalty(source2, source2.colorPainCost[symbol.color2] ?: 0)
                            if (priority1 <= priority2) source1 else source2
                        }
                    }

                    val availableColors = source.availableColorsFor(spellContext)
                    val colorUsed = if (availableColors.contains(symbol.color1))
                        symbol.color1 else symbol.color2
                    manaProduced[source.entityId] = ManaProduction(color = colorUsed, amount = source.amountFor(colorUsed))
                    useSource(source, colorUsed)
                }
                is ManaSymbol.Phyrexian -> {
                    if (substitutes) {
                        if (!payWithAllowedColors(listOf(symbol.color))) return null
                        continue
                    }
                    // Try bonus mana first
                    if (spendBonusMana(symbol.color)) continue

                    // For now, always pay with mana (not life)
                    val source = findBestSourceForColor(remainingSources, symbol.color, handRequirements, availableSourcesByColor, spellContext, preferGenericBarred, preferColorless)
                    if (source == null) {
                        if (payColoredPipFromAuraBonus(symbol.color)) continue
                        return null
                    }

                    manaProduced[source.entityId] = ManaProduction(color = symbol.color, amount = source.amountFor(symbol.color))
                    useSource(source, symbol.color)
                }
                is ManaSymbol.Colorless -> {
                    // A floated colorless bonus (e.g. the second {C} from a Sol Ring already
                    // tapped for an earlier pip) pays this {C} without tapping another source.
                    if (spendColorlessBonusMana()) continue

                    if (asColorless.isNotEmpty() && payWithAllowedColors(emptyList(), asColorless)) continue
                    // Sort colorless sources by priority
                    val source = remainingSources
                        .filter { it.producesColorless }
                        .minByOrNull {
                            calculateTapPriority(it, handRequirements, availableSourcesByColor) +
                                painPenalty(it, it.colorlessPainCost)
                        }
                    if (source == null) {
                        // A composite may put its colorless leaf after the primary color.
                        val composite = remainingSources.firstOrNull { it.compositeColorlessMana > 0 } ?: return null
                        tapIntoBonusPool(composite)
                        if (!spendColorlessBonusMana()) return null
                        continue
                    }
                    manaProduced[source.entityId] = ManaProduction(colorless = source.amountFor(null))
                    useSource(source, null)
                }
                is ManaSymbol.MonocolorHybrid -> {
                    // Handle in pass 1a below, after all strict colored pips have claimed sources.
                }
                is ManaSymbol.Generic, is ManaSymbol.X -> {
                    // Handle in the generic pass below
                }
                // solve() hands any cost with {S} to solveWithSnow, which strips the pips.
                ManaSymbol.Snow -> return null
            }
        }

        // 1a. Pay monocolored hybrid costs ({2/B}). Prefer one mana of the color (one tap vs the
        //     generic amount); fall back to the generic side, paid in the generic pass below. This
        //     runs after pass 1 so strict pips reserve their colored sources first.
        var monoHybridGeneric = 0
        for (symbol in cost.symbols) {
            if (symbol !is ManaSymbol.MonocolorHybrid) continue
            if (substitutes) {
                if (!payWithAllowedColors(listOf(symbol.color))) monoHybridGeneric += symbol.generic
                continue
            }
            if (spendBonusMana(symbol.color)) continue
            val source = findBestSourceForColor(remainingSources, symbol.color, handRequirements, availableSourcesByColor, spellContext, preferGenericBarred, preferColorless)
            if (source != null) {
                manaProduced[source.entityId] = ManaProduction(color = symbol.color, amount = source.amountFor(symbol.color))
                useSource(source, symbol.color)
            } else {
                monoHybridGeneric += symbol.generic
            }
        }

        // 1b. Pay the internal mana cost of any ability we committed to activate above
        //     (e.g., Hidden Grotto's "{1}, {T}: Add one mana of any color" — producing
        //     the colored mana requires {1} from another source). These extra sources
        //     are tapped but their production is NOT added to manaProduced — it is
        //     consumed by the ability's activation cost rather than flowing into the
        //     spell's payment pool. Excess mana from multi-mana sources does still
        //     flow to the bonus pool and remains available for the generic pass.
        // A filter must be funded before it produces anything, even when two filters would
        // leave enough bonus mana to pay for each other. Start with a free activation.
        fun settleActivationCosts(): Boolean {
            while (true) {
                val next = unpaidActivations.entries.firstOrNull() ?: return true
                var owed = next.value
                while (owed > 0) {
                    if (spendAnyBonusMana(forActivation = true)) {
                        owed--
                        continue
                    }
                    val payer = remainingSources.filter { src ->
                        src.freeColorlessTap || src.freeActivationColor(spellContext) != null
                    }.minByOrNull { calculateTapPriority(it, handRequirements, availableSourcesByColor) } ?: return false
                    useSource(payer, if (payer.freeColorlessTap) null else payer.freeActivationColor(spellContext))
                    owed--
                }
                unpaidActivations.remove(next.key)
            }
        }
        if (!settleActivationCosts()) return null

        // 1c. Pay the color-restricted X portion ("spend only [colors] on X"), if any.
        //     Runs before the generic pass so unrestricted generic mana isn't consumed by a
        //     source that could have paid the restricted X. Only sources able to produce one
        //     of the allowed colors are eligible; the per-color amount is reported back so the
        //     payment path can expose it via DynamicAmount.ManaSpentOnX.
        val xRestrictedSpent = mutableMapOf<Color, Int>()
        if (xManaRestriction.isNotEmpty() && xValue > 0) {
            val allowedOnX = spendingColors.allowedForX(xManaRestriction)
            // Spend bonus mana of an allowed color (or an any-color bonus) toward X.
            fun spendBonusManaOnX(): Color? {
                val idx = bonusManaPool.indexOfFirst {
                    it.available() && it.restriction?.paysGeneric != false &&
                        ((!it.colorless && it.color in allowedOnX) || allowedOnX.any { c ->
                            c in it.mirrorTypes || (it.anyColor && c !in it.excludedColors)
                        })
                }
                if (idx < 0) return null
                val entry = bonusManaPool[idx]
                val color = when {
                    !entry.colorless && entry.color in allowedOnX -> entry.color
                    entry.mirrorTypes.isNotEmpty() -> allowedOnX.first { it in entry.mirrorTypes }
                    else -> allowedOnX.first { it !in entry.excludedColors }
                }
                bonusManaPool[idx] = commitColoredUnit(entry, color)
                creditBonus(entry, color)
                return color
            }
            var xRemaining = xValue
            while (xRemaining > 0) {
                val bonusColor = spendBonusManaOnX()
                if (bonusColor != null) {
                    xRestrictedSpent[bonusColor] = (xRestrictedSpent[bonusColor] ?: 0) + 1
                    xRemaining--
                    continue
                }
                val source = remainingSources
                    .filter { src -> src.availableColorsFor(spellContext).any { it in allowedOnX && src.paysGenericWith(it) } }
                    .minByOrNull { calculateTapPriority(it, handRequirements, availableSourcesByColor) }
                    ?: return null // Can't pay X with the allowed colors
                val colorToUse = source.availableColorsFor(spellContext).first { it in allowedOnX && source.paysGenericWith(it) }
                manaProduced[source.entityId] = ManaProduction(color = colorToUse, amount = source.amountFor(colorToUse))
                useSource(source, colorToUse)
                xRestrictedSpent[colorToUse] = (xRestrictedSpent[colorToUse] ?: 0) + 1
                if (!settleActivationCosts()) return null
                xRemaining--
            }
        }

        // 2. Pay generic costs (and unrestricted X), using bonus mana first.
        // xValue here is the total extra generic mana needed for X (callers handle XX multiplication).
        // When X is color-restricted it was already paid by pass 1c above, so it's excluded here.
        var genericRemaining = cost.genericAmount + monoHybridGeneric +
            (if (xManaRestriction.isEmpty()) xValue else 0)

        while (genericRemaining > 0) {
            // Try to spend bonus mana first
            if (spendAnyBonusMana()) {
                genericRemaining--
                continue
            }

            // Mana that can't pay generic (Jegantha's) never taps for it.
            val genericSources = remainingSources.filter { source ->
                !source.barsGeneric || source.availableColorsFor(spellContext).ifEmpty { source.producesColors }
                    .any { source.paysGenericWith(it) } || (source.producesColorless && source.paysGenericWith(null))
            }
            if (genericSources.isEmpty()) {
                return null // Not enough mana
            }

            // Check if single-mana sources alone can cover the remaining generic cost.
            // If not, prefer multi-mana sources for efficiency (fewer taps overall).
            val singleManaCount = genericSources.count { it.manaAmount == 1 }
            val needMultiMana = singleManaCount < genericRemaining

            // Mana a tap would make beyond what is still owed: it floats and is lost. A Temple of
            // the False God ({C}{C}) tapped for the last generic of a morph wastes one — tap a
            // Forest instead, unless every alternative costs more than the lost mana (a pain land,
            // an attacker). The source's least-yielding kind is what it can be held to.
            fun wastePenalty(source: ManaSource): Int {
                val kinds = source.availableColorsFor(spellContext).ifEmpty { source.producesColors }
                    .map { source.amountFor(it) } +
                    (if (source.producesColorless) listOf(source.amountFor(null)) else emptyList())
                val leastYield = kinds.minOrNull() ?: source.manaAmount
                return maxOf(0, leastYield - genericRemaining) * WASTED_MANA_PENALTY
            }

            val source = if (needMultiMana) {
                // Not enough single-mana sources — prefer multi-mana for efficiency
                genericSources.minByOrNull { source ->
                    val basePriority = calculateTapPriority(source, handRequirements, availableSourcesByColor)
                    // Plan a high-output filter before its funding tap. Spending all of
                    // the latter on the spell first would leave its activation unpaid.
                    val savedTaps = minOf(source.manaAmount + source.totalBonusMana, genericRemaining) - 1
                    basePriority - savedTaps * 25 + wastePenalty(source)
                }
            } else {
                // Enough single-mana sources — use normal priority (preserve multi-mana creatures for attacks)
                genericSources.minByOrNull {
                    calculateTapPriority(it, handRequirements, availableSourcesByColor) + wastePenalty(it)
                }
            } ?: return null

            val colorToUse = cheapestGenericColor(source, genericRemaining, spellContext)
            manaProduced[source.entityId] = if (colorToUse != null) {
                ManaProduction(color = colorToUse, amount = source.amountFor(colorToUse))
            } else {
                ManaProduction(colorless = source.amountFor(null))
            }
            useSource(source, colorToUse)
            if (!settleActivationCosts()) return null
            genericRemaining--
        }

        // Every unit a snow source makes is snow mana (CR 107.4h): it pays a {S} once floated and
        // counts toward "if {S} was spent".
        for (source in usedSources) {
            if (source.isSnow) manaProduced.computeIfPresent(source.entityId) { _, p -> p.copy(snow = true) }
        }
        // A "different colors" tap: its primary unit plus every other unit it made — the ones a
        // pip committed, then the floating rest, each given its own distinct fallback color.
        val floatingBonus = mutableListOf<BonusManaEntry>()
        for (entry in bonusManaPool) {
            if (entry.amount <= 0) continue
            if (entry.excludedColors.isEmpty()) { floatingBonus += entry; continue }
            var unit = entry
            while (unit.amount > 0) {
                floatingBonus += unit.copy(amount = 1, anyColor = false, excludedColors = emptySet())
                unit = commitDifferentColorUnit(unit, unit.color)
            }
        }
        for (source in usedSources) {
            if (!source.differentColors) continue
            val production = manaProduced[source.entityId] ?: continue
            val primary = production.color ?: continue
            val picks = differentColorPicks[source.entityId].orEmpty()
            if (production.amount <= 1 && picks.isEmpty()) continue
            manaProduced[source.entityId] = production.copy(amount = minOf(production.amount, 1),
                extraColors = picks.groupingBy { it }.eachCount())
        }
        return ManaSolution(
            usedSources,
            manaProduced,
            floatingBonus,
            ridersSpent(usedSources, manaProduced),
            xRestrictedManaSpent = xRestrictedSpent,
            spentBonuses = spentBonuses,
        )
    }

    // Stages of [solveOnce], kept out of its body so it stays below HotSpot's 8000-byte limit for
    // JIT compilation (see MethodSizeTest).

    /**
     * The riders on the mana [solveOnce] took from [used]. A List, not a Set: two rider-carrying sources
     * spent on one spell fire the rider twice (Pyromancer's Goggles: "That many copies will be created").
     */
    private fun ridersSpent(used: List<ManaSource>, produced: Map<EntityId, ManaProduction>): List<ManaSpellRider> =
        used.flatMap { source ->
            if (source.mirrorOnly) return@flatMap emptyList()
            val production = produced[source.entityId] ?: return@flatMap emptyList()
            val color = production.color
                ?: return@flatMap if (production.colorless > 0) source.colorlessRiders.toList() else emptyList()
            source.colorRiders[color]?.toList() ?: emptyList()
        }

    /** The untapped sources [solveOnce] may tap on its own for this payment. */
    private fun autoPaySources(
        state: GameState,
        playerId: EntityId,
        excludeSources: Set<EntityId>,
        spellContext: SpellPaymentContext?,
        precomputedSources: List<ManaSource>?,
    ): List<ManaSource> {
        // Get all untapped mana sources controlled by the player.
        //
        // The cached `precomputedSources` is built without a payment context, so for
        // sources that have multiple mana abilities with mismatched restrictions
        // (e.g. Steelswarm Operator) the cached aggregate collapses to "unrestricted"
        // and over-states what the source can produce for a specific spend. When such
        // a source is present and a context is provided, re-run findAvailableManaSources
        // with the context to filter abilities accurately. Otherwise reuse the cache.
        val cachedSources = precomputedSources
        val needsContextRebuild = spellContext != null && (
            cachedSources == null ||
                cachedSources.any { it.hasContextSensitiveAbilities } ||
                // The cache is context-free, so it never holds borrowed sources (Piracy).
                BorrowedManaAbilities.hasAny(state, playerId)
            )
        val rawSources = if (needsContextRebuild) {
            findAvailableManaSources(state, playerId, spellContext)
        } else {
            cachedSources ?: findAvailableManaSources(state, playerId)
        }
        return rawSources
            .filter { it.entityId !in excludeSources && state.manaAbilitySourceAllowed(playerId, it.entityId, predicateEvaluator) }
            // Auto-pay must not silently sacrifice permanents (e.g. Treasure tokens).
            // The bonus-mana accounting in canPay() still counts these via
            // sacrificeSelfManaBySource(), but the solver itself never picks them.
            .filter { !it.requiresSacrifice }
            // Same rule for composite Tap+TapPermanents sources (Springleaf Drum) — the
            // resumer must prompt the player to pick which creature gets tapped, so the
            // auto-pay solver refuses to silently consume the choice. canPay() accounts
            // for these via calculateCompositeTapPermanentsBonusMana().
            .filter { it.tapPermanentsSubCost == null }
            .filter { source ->
                if (source.restriction == null || spellContext == null) true
                else source.restriction.isSatisfiedBy(spellContext)
            }
            // Drop colors a mixed source can only make by sacrificing itself (e.g. Irrigation
            // Ditch's {G}{U}, kept behind its sacrifice-free {W} ability). Auto-pay must not
            // silently sacrifice; the {W} path remains usable, and manual selection still
            // offers the sacrifice ability for these colors.
            .map { source ->
                val allowed = if (source.colorsRequiringSacrifice.isEmpty()) source
                    else source.copy(producesColors = source.producesColors - source.colorsRequiringSacrifice)
                allowed.autoPayChoices()
            }
    }

    /**
     * The primary kind when the tap is chosen for a bonus: use its composite ability, otherwise
     * the first of [colors], unless [preferColorless] and colorless makes more for no more.
     */
    private fun payerKind(source: ManaSource, preferColorless: Boolean, colors: Set<Color>): Color? {
        if (source.hasComposite) return source.compositePrimaryColor
        val first = colors.firstOrNull() ?: return null
        if (!preferColorless) return first
        val colorlessCosts = source.colorlessPainCost + source.colorlessActivationManaCost
        val colorCosts = (source.colorPainCost[first] ?: 0) + (source.colorActivationManaCost[first] ?: 0)
        val colorlessMakesMore = source.producesColorless &&
            source.amountFor(null) + source.bonusOnlyForColorless > source.amountFor(first) + source.bonusOnlyForColored
        return if (colorlessMakesMore && colorlessCosts <= colorCosts) null else first
    }

    /** The color [source] is tapped for to pay generic mana, or null for its colorless ability. */
    private fun cheapestGenericColor(
        source: ManaSource,
        genericRemaining: Int,
        spellContext: SpellPaymentContext?,
    ): Color? {
        // For generic costs any mana works, so pick the cheapest production: prefer
        // unrestricted colors, then colorless — but never pay a color's extra cost
        // (pain or activation mana) when a cheaper colorless ability exists. Without
        // this, a Starting Town tapped for generic would route through "{T}, Pay
        // 1 life: Add one mana of any color" instead of its free "{T}: Add {C}".
        fun coloredExtraCost(color: Color): Int =
            (source.colorPainCost[color] ?: 0) + (source.colorActivationManaCost[color] ?: 0)
        val colorlessExtraCost = source.colorlessPainCost + source.colorlessActivationManaCost
        // Ties on extra cost go to the kind that yields the most mana per tap (a Forest with a
        // granted "{T}: Add {C}{C}" pays generic with {C}{C}, not {G}).
        val cheapestColor = source.availableColorsFor(spellContext)
            .ifEmpty { source.producesColors }
            .filter { source.paysGenericWith(it) }
            .minWithOrNull(
                compareBy<Color>(::coloredExtraCost)
                    .thenByDescending { minOf(source.amountFor(it), genericRemaining) }
                    .thenBy { source.amountFor(it) }
            )
        return when {
            cheapestColor == null -> null
            !source.producesColorless || !source.paysGenericWith(null) -> cheapestColor
            coloredExtraCost(cheapestColor) > colorlessExtraCost -> null
            coloredExtraCost(cheapestColor) == colorlessExtraCost &&
                minOf(source.amountFor(null) + source.bonusOnlyForColorless, genericRemaining) >
                minOf(source.amountFor(cheapestColor), genericRemaining) -> null
            else -> cheapestColor
        }
    }

    /**
     * Solve a cost holding `{S}` pips (CR 107.4h): each pip is paid by tapping its own snow source
     * for any one kind of mana it makes, and the rest of the cost is solved with those sources
     * set aside. Snow sources are tried cheapest-first — a colorless or single-color land before a
     * dual, a land before a creature — and the first reservation whose remainder still solves wins,
     * so a snow Island isn't spent on `{S}` when it is the only blue source for the `{U}`.
     *
     * Sources whose mana ability needs more than a tap (an activation mana cost, a sacrifice, a
     * tap-a-creature rider) aren't reserved for `{S}`; they still pay the rest of the cost.
     */
    private fun solveWithSnow(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        xValue: Int,
        excludeSources: Set<EntityId>,
        spellContext: SpellPaymentContext?,
        precomputedSources: List<ManaSource>?,
        xManaRestriction: Set<Color>,
    ): ManaSolution? {
        val base = ManaCost(cost.symbols.filterNot { it is ManaSymbol.Snow })
        val pips = cost.snowCount
        val sources = if (spellContext != null || precomputedSources == null) {
            findAvailableManaSources(state, playerId, spellContext)
        } else precomputedSources
        val demanded = base.symbols.flatMapTo(mutableSetOf()) { it.colors }
        fun kindFor(source: ManaSource): Color? = when {
            source.producesColorless -> null
            else -> source.availableColorsFor(spellContext).let { colors -> colors.firstOrNull { it !in demanded } ?: colors.first() }
        }
        val candidates = sources.filter { source ->
            source.isSnow && source.entityId !in excludeSources &&
                state.manaAbilitySourceAllowed(playerId, source.entityId, predicateEvaluator) &&
                !source.requiresSacrifice && source.tapPermanentsSubCost == null &&
                source.colorlessActivationManaCost == 0 && source.colorActivationManaCost.values.all { it == 0 } &&
                (source.restriction == null || spellContext != null && source.restriction.isSatisfiedBy(spellContext)) &&
                (source.producesColorless || source.availableColorsFor(spellContext).isNotEmpty())
        }.sortedWith(compareBy<ManaSource>(
            { if (it.producesColorless) 0 else it.availableColorsFor(spellContext).size },
            { if (it.isLand) 0 else 1 },
            { if (it.hasNonManaAbilities) 1 else 0 },
            { it.entityId.value },
        ))
        // How many {S} pips one tap of [source] can pay: all of its own mana is snow, plus an
        // any-color snow aura bonus (Glittering Frost), which takes the tapped kind's color. A
        // fixed-color bonus keeps its own color, so it floats instead.
        fun snowBonusFor(source: ManaSource, kind: Color?): Int =
            if (kind != null && source.bonusManaIsAnyColor && source.bonusManaColor == null) source.bonusManaSnowPerTap else 0
        val coverage = candidates.associate { source ->
            val kind = kindFor(source)
            source.entityId to source.amountFor(kind) + snowBonusFor(source, kind)
        }
        if (candidates.sumOf { coverage.getValue(it.entityId) } < pips) return null
        // Reserving sources only removes options, so a base the whole board can't pay fails every
        // combination — check once before trying up to MAX_SNOW_RESERVATIONS of them.
        if (candidates.size > 1 && !(base.isEmpty() && xValue == 0) &&
            solve(state, playerId, base, xValue, excludeSources, spellContext, precomputedSources, xManaRestriction) == null
        ) return null

        // Lexicographic combinations, fewest sources first and cheapest first within a size;
        // bounded so a board of snow lands can't blow up. Only combinations that cover every pip
        // count toward the bound.
        var tried = 0
        for (size in 1..minOf(pips, candidates.size)) {
            val chosen = IntArray(size) { it }
            while (true) {
                val reserved = chosen.map { candidates[it] }
                if (reserved.sumOf { coverage.getValue(it.entityId) } >= pips) {
                    if (tried++ >= MAX_SNOW_RESERVATIONS) return null
                    reserveForSnow(state, playerId, base, xValue, excludeSources, spellContext, precomputedSources,
                        xManaRestriction, reserved, pips, ::kindFor, ::snowBonusFor)?.let { return it }
                }
                // Advance to the next combination of `size` indices out of candidates.size.
                var i = size - 1
                while (i >= 0 && chosen[i] == candidates.size - size + i) i--
                if (i < 0) break
                chosen[i]++
                for (j in i + 1 until size) chosen[j] = chosen[j - 1] + 1
            }
        }
        return null
    }

    /**
     * Pay [pips] `{S}` with the [reserved] snow sources, in order — each its own mana first, then
     * its snow aura bonus — and solve the rest of the cost without them. Null when the rest
     * doesn't solve.
     */
    private fun reserveForSnow(
        state: GameState,
        playerId: EntityId,
        base: ManaCost,
        xValue: Int,
        excludeSources: Set<EntityId>,
        spellContext: SpellPaymentContext?,
        precomputedSources: List<ManaSource>?,
        xManaRestriction: Set<Color>,
        reserved: List<ManaSource>,
        pips: Int,
        kindFor: (ManaSource) -> Color?,
        snowBonusFor: (ManaSource, Color?) -> Int,
    ): ManaSolution? {
        val rest = if (base.isEmpty() && xValue == 0) ManaSolution(emptyList(), emptyMap())
            else solve(state, playerId, base, xValue, excludeSources + reserved.map { it.entityId },
                spellContext, precomputedSources, xManaRestriction) ?: return null
        val produced = rest.manaProduced.toMutableMap()
        val leftovers = rest.remainingBonusMana.toMutableList()
        val riders = rest.consumedRiders.toMutableList()
        val spent = rest.spentBonuses.toMutableList()
        var unpaid = pips
        val tapped = reserved.map { it to kindFor(it) }.map { (source, kind) -> source.tappedFor(kind) to kind }
        for ((source, kind) in tapped) {
            val amount = source.amountFor(kind)
            val fromOwn = minOf(unpaid, amount)
            val fromBonus = minOf(unpaid - fromOwn, snowBonusFor(source, kind))
            unpaid -= fromOwn + fromBonus
            produced[source.entityId] = if (kind == null) ManaProduction(colorless = amount, snow = true)
                else ManaProduction(color = kind, amount = amount, snow = true)
            // The aura's bonus units that pay a pip take the tapped kind's color; they are spent aura
            // mana (CR 106.3), not the source's own production.
            if (kind != null && fromBonus > 0) {
                spent += BonusManaEntry(kind, fromBonus, countsTowardSpent = true, sourceId = source.entityId, snow = true, ofSource = false)
            }
            // What the tap makes beyond the pips it pays floats.
            if (amount > fromOwn) {
                leftovers += BonusManaEntry(kind ?: Color.WHITE, amount - fromOwn, colorless = kind == null,
                    sourceId = source.entityId, snow = true)
            }
            if (source.bonusManaPerTap > fromBonus && (source.bonusManaColor != null || source.bonusManaIsAnyColor)) {
                leftovers += auraBonusEntries(source, source.bonusManaPerTap - fromBonus)
            }
            leftovers.floatColorlessAndMirrors(source, kind)
            for ((color, extra) in source.compositeBonusMana) {
                leftovers += BonusManaEntry(color, extra, source.compositeRestrictions[color],
                    countsTowardSpent = true, sourceId = source.entityId, snow = source.isSnow)
            }
            riders += (if (kind == null) source.colorlessRiders else source.colorRiders[kind].orEmpty())
        }
        return rest.copy(
            sources = rest.sources + tapped.map { it.first },
            manaProduced = produced,
            remainingBonusMana = leftovers,
            consumedRiders = riders,
            spentBonuses = spent,
        )
    }

    /**
     * Calculates the tap priority for a mana source (lower = tap first).
     *
     * Priority order (tap first to last):
     * 1. Basic lands (priority ~0-1)
     * 2. Non-basic single-color lands without abilities (~2)
     * 3. Dual/tri-lands without abilities (~3-5)
     * 4. Utility lands with non-mana abilities (~10-14)
     * 5. Pain lands (~16+)
     * 6. Mana creatures that can attack (~20+)
     * 7. Five-color lands (~25+)
     */
    private fun calculateTapPriority(
        source: ManaSource,
        handRequirements: Map<Color, Int>,
        availableSourcesByColor: Map<Color, Int>
    ): Int {
        var priority = 0

        // Base: color flexibility (0-10 based on color count)
        priority += when (source.producesColors.size) {
            0 -> 1      // Colorless-only
            1 -> 0      // Single color - tap first
            2 -> 3      // Dual land
            3 -> 4      // Tri-land
            4 -> 5      // Four-color
            else -> 10  // Five-color - tap last
        }

        // Prefer basics (+2 penalty for non-basics)
        if (!source.isBasicLand && source.producesColors.isNotEmpty()) {
            priority += 2
        }

        // Preserve utility lands (+10 for non-mana abilities)
        if (source.hasNonManaAbilities) {
            priority += 10
        }

        // Avoid pain lands (+15 + pain amount)
        if (source.hasPainCost || source.tapTriggerPain > 0) {
            priority += 15 + source.painAmount + source.tapTriggerPain
        }

        // Preserve attackers (+20 for creatures that can attack)
        if (source.isCreature && source.canAttack) {
            priority += 20
        }

        // Hand awareness: penalize tapping sources for colors we need in hand
        // but have limited supply of
        for (color in source.producesColors) {
            val required = handRequirements[color] ?: 0
            val available = availableSourcesByColor[color] ?: 0

            // If tapping this would leave us short for hand cards, add penalty
            if (required > 0 && available <= required) {
                priority += 5  // Medium penalty - still allow if necessary
            }
        }

        return priority
    }

    /**
     * Analyzes cards in hand and returns required color counts.
     * Returns map of Color -> minimum sources needed to cast the most color-demanding card of that color.
     */
    private fun analyzeHandRequirements(state: GameState, playerId: EntityId): Map<Color, Int> {
        val handZone = ZoneKey(playerId, Zone.HAND)
        val handCards = state.getZone(handZone)

        val colorRequirements = mutableMapOf<Color, Int>()

        for (entityId in handCards) {
            val container = state.getEntity(entityId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue

            // A split card is cast one half at a time (CR 709.3), so each half is its own demand.
            val costs = if (cardDef.isSplit) cardDef.cardFaces.map { it.manaCost } else listOf(cardDef.manaCost)
            for (manaCost in costs) {
                // Hybrid symbols don't strictly require either color
                val counts = manaCost.symbols.filterIsInstance<ManaSymbol.Colored>().groupingBy { it.color }.eachCount()
                for ((color, count) in counts) {
                    colorRequirements[color] = maxOf(colorRequirements[color] ?: 0, count)
                }
            }
        }

        return colorRequirements
    }

    /**
     * Finds all untapped mana sources controlled by a player.
     * Supports:
     * - Basic lands and lands with basic land subtypes
     * - Non-land permanents with explicit tap mana abilities (mana dorks, mana rocks)
     * - Respects summoning sickness for creatures (unless they have haste)
     *
     * Populates smart-tapping metadata for each source:
     * - isBasicLand: true for basic land types
     * - isCreature: true for creatures
     * - hasNonManaAbilities: true if the source has activated abilities that aren't mana abilities
     * - hasPainCost/painAmount: true if the mana ability costs life
     * - canAttack: true for creatures that can attack (no summoning sickness or has haste)
     */
    fun findAvailableManaSources(
        state: GameState,
        playerId: EntityId,
        spellContext: SpellPaymentContext? = null,
    ): List<ManaSource> {
        state.knownManaSources?.find(this, playerId, spellContext)?.let { known ->
            if (ProjectionReuse.verify) {
                val fresh = searchManaSources(state, playerId, spellContext).sources
                check(fresh == known) { "Reused mana sources that no longer hold:\n$known\nfound afresh:\n$fresh" }
            }
            return known
        }
        val found = searchManaSources(state, playerId, spellContext)
        state.knownManaSources = KnownManaSources(
            this, playerId, spellContext, found.dependsOnPayment, found.sources, state.knownManaSources
        )
        return found.sources
    }

    /** Whether each of [abilities] is a plain {T} for fixed mana ([ManaSource.exactIndependentTap]). */
    private fun tapsIndependently(
        abilities: List<ActivatedAbility>, state: GameState, entityId: EntityId, playerId: EntityId, spellContext: SpellPaymentContext?,
    ): Boolean = abilities.isNotEmpty() && abilities.all { ability ->
        ability.cost == AbilityCost.Tap && ability.restrictions.isEmpty() &&
            ability.targetRequirements.isEmpty() &&
            isIndependentFixedMana(ability.effect) &&
            // Without a context, aggregation can pair one ability's amount or
            // colorless output with another ability's unrestricted production.
            (spellContext != null || extractManaRestriction(ability.effect, state, entityId, playerId).let {
                it == null || it == ManaRestriction.AnySpend
            })
    }

    /** A land with no mana ability of its own to read: it makes one colorless mana (Wastes). */
    private fun colorlessLand(entityId: EntityId, name: String, isBasicLand: Boolean, hasNonManaAbilities: Boolean) = ManaSource(
        entityId = entityId,
        name = name,
        producesColors = emptySet(),
        producesColorless = true,
        isBasicLand = isBasicLand,
        isLand = true,
        hasNonManaAbilities = hasNonManaAbilities,
    )

    /** [dependsOnPayment] is false when any payment, or none, would find these same [sources]. */
    private class ManaSourceSearch(val sources: List<ManaSource>, val dependsOnPayment: Boolean)

    private fun searchManaSources(
        state: GameState,
        playerId: EntityId,
        spellContext: SpellPaymentContext?,
    ): ManaSourceSearch {
        // A payment decides two things below: which borrowed permanents it may use, and which
        // abilities' mana restrictions it meets.
        var dependsOnPayment = BorrowedManaAbilities.hasAny(state, playerId)

        // Project state once to get all keywords and projected controllers
        val projected = state.projectedState

        // Collect every mana-relevant battlefield static once, rather than re-walking the
        // battlefield inside each of the five per-source helpers below (see ManaStaticsIndex).
        //
        // Lazily, and that matters: this function is called on every affordability check, and a
        // player who is tapped out has no candidate source at all, so the helpers below never run.
        // Building eagerly would charge a battlefield walk to exactly the calls that used to do no
        // scanning whatsoever — measurably the wrong trade in a benchmark full of tapped-out
        // windows. NONE is safe because a solve never leaves the calling thread.
        val manaStatics by lazy(LazyThreadSafetyMode.NONE) { ManaStaticsIndex.build(state, cardRegistry, conditionEvaluator) }
        // Apply the ability controller's replacement to the output after tap-specific rules.
        // Reuse the effect rewriter so amounts, restrictions, riders, and colorless units survive.
        val productionRule by lazy(LazyThreadSafetyMode.NONE) {
            projected.coloredManaReplacement(playerId)?.let {
                com.wingedsheep.sdk.scripting.ReplaceLandManaColor(
                    GameObjectFilter.Any, ManaSymbol.Colored(it), coloredOnly = true
                )
            }
        }
        // Mana abilities handed to a permanent by a resolved effect (GrantActivatedAbilityEffect:
        // Glorious Sunrise, Hydro-Man, Emrakul, the Exigent Doom's "{T}: Add {C}{C}"), indexed once.
        val runtimeGrants = runtimeGrantedManaAbilities(state)

        // Permanents the player doesn't control but may tap for mana (Piracy), each with the grant
        // allowing it. Only for a payment the grant's restriction admits — without a payment
        // context eligibility can't be judged, and the many context-free callers (attack taxes,
        // ward, the pre-cast picker) must never plan to tap an opponent's land.
        val borrowed = if (spellContext == null) emptyMap() else
            BorrowedManaAbilities.borrowable(state, playerId, predicateEvaluator)
                .filterValues { it.restriction == null || it.restriction.isSatisfiedBy(spellContext) }

        // Use projected controller to find all permanents controlled by this player
        // (accounts for control-changing effects like Annex)
        val battlefieldCards = projected.getBattlefieldControlledBy(playerId) + borrowed.keys

        val gate = manaActivationGate(state, playerId)
        val sources = battlefieldCards.mapNotNull { entityId ->
            val container = state.getEntity(entityId) ?: return@mapNotNull null

            // Must be untapped
            if (!state.canTapForCost(entityId, container)) return@mapNotNull null
            if (!gate.allows(entityId, hasTapSymbol = true)) return@mapNotNull null

            val card = container.get<CardComponent>() ?: return@mapNotNull null

            // Check for explicit mana abilities via CardRegistry
            val cardDef = cardRegistry.getCard(card.cardDefinitionId)
            // Suppress the card's own activated abilities when projection has stripped them
            // (e.g., Noggle the Mind / Humility / Deep Freeze). Granted abilities are kept.
            val allAbilities = if (cardDef == null || projected.hasLostManaAbilities(entityId)) emptyList()
                else cardDef.script.activatedAbilities.withTextChangesOf(state, entityId)

            // Include mana abilities granted by static effects from other permanents
            // (e.g., Clement, the Worrywort granting {T}: Add {G} or {U} to Frogs)
            // …and by a resolved effect. Both kinds survive the source losing its own abilities.
            val staticGrantedManaAbilities = getStaticGrantedManaAbilities(entityId, state, manaStatics) +
                runtimeGrants[entityId].orEmpty()
            val rawManaAbilities = (allAbilities.filter { IntrinsicManaAbilities.printedManaAbility(it, projected, entityId) } + staticGrantedManaAbilities).let { all ->
                // A borrowed permanent lends only its {T} mana abilities (CR 106.12).
                if (entityId in borrowed) all.filter(BorrowedManaAbilities::isTapManaAbility) else all
            }

            // When a spell/ability payment context is provided, drop mana abilities whose
            // restriction is incompatible. Otherwise the combiner below would treat a
            // source with two mutually-exclusive restricted abilities (e.g. Steelswarm
            // Operator's "spells only" + "abilities only" variants of
            // CardTypeSpellsOrAbilitiesOnly) as unrestricted and over-produce mana for the
            // actual spend.
            val manaAbilities = rawManaAbilities.filter { ability ->
                val r = extractManaRestriction(ability.effect, state, entityId, playerId)
                if (r != null) dependsOnPayment = true
                r == null || spellContext == null || r.isSatisfiedBy(spellContext)
            }

            // Most permanents make no mana, so they stop here, before the bookkeeping below.
            if (manaAbilities.isEmpty() && !card.typeLine.isLand && !projected.hasType(entityId, "LAND")) return@mapNotNull null

            // Detect non-mana activated abilities (utility land/creature)
            val hasNonManaAbilities = allAbilities.any { !it.isManaAbility }

            // Creature and attack capability detection
            val isCreature = projected.isCreature(entityId)
            // Attack legality reads plain haste (CR 302.6 / 702.10b): an "activate as though hasty"
            // grant must NOT make this creature look like an attacker to the auto-tap heuristic.
            val hasSummoningSickness = container.has<SummoningSicknessComponent>()
            val hasHaste = projected.hasKeyword(entityId, Keyword.HASTE)
            val canAttack = isCreature && (!hasSummoningSickness || hasHaste)
            // The {T}/{Q} half of CR 302.6, which "as though those creatures had haste" does lift.
            val tapBlockedBySickness =
                SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)

            // Basic land detection
            val isBasicLand = card.typeLine.isBasicLand

            // Only short-circuit if the land has no other mana abilities. A basic type
            // gained in addition to its other types leaves the land's printed abilities
            // intact, so combine those with intrinsic and granted abilities (CR 305.7).
            var landSubtypeSeedColors: Set<Color>? = null
            var landSubtypeSeedColorless = false
            // A land that is also a creature can't use its intrinsic {T} ability while summoning
            // sick (Dryad Arbor, a creature made a Forest by Ashaya) — same gate as the loop below.
            if (projected.hasType(entityId, "LAND") && !(isCreature && tapBlockedBySickness) &&
                IntrinsicManaAbilities.retainsIntrinsic(projected, entityId)
            ) {
                val projectedSubtypes = projected.getSubtypes(entityId)
                val subtypeColors = mutableSetOf<Color>()
                if (projectedSubtypes.contains("Plains")) subtypeColors.add(Color.WHITE)
                if (projectedSubtypes.contains("Island")) subtypeColors.add(Color.BLUE)
                if (projectedSubtypes.contains("Swamp")) subtypeColors.add(Color.BLACK)
                if (projectedSubtypes.contains("Mountain")) subtypeColors.add(Color.RED)
                if (projectedSubtypes.contains("Forest")) subtypeColors.add(Color.GREEN)

                if (subtypeColors.isNotEmpty()) {
                    // An attached aura may override the produced mana color
                    // (e.g., Shimmerwilds Growth on a Mountain with Blue chosen → produces {U}),
                    // and filter-based replacements then rewrite that output in turn, exactly as
                    // the manual-tap path does for these basic-land-type abilities: Pulse of Llanowar makes it any of the five colours,
                    // Deep Water makes it {U}, Quarum Trench Gnomes makes a Plains' white colorless.
                    val overrideColor = manaStatics.landColorOverrideByTarget[entityId]
                    val (landColors, effectiveColorless) = replacedLandMana(
                        state, entityId, overrideColor?.let { setOf(it) } ?: subtypeColors, manaStatics
                    )
                    val replacement = projected.coloredManaReplacement(playerId)
                    val effectiveColors = if (replacement != null && landColors.isNotEmpty()) setOf(replacement) else landColors
                    if (manaAbilities.isEmpty()) {
                        return@mapNotNull ManaSource(
                            entityId = entityId,
                            name = card.name,
                            producesColors = effectiveColors,
                            producesColorless = effectiveColorless,
                            isBasicLand = isBasicLand,
                            isLand = true,
                            isCreature = isCreature,
                            hasNonManaAbilities = hasNonManaAbilities,
                            hasPainCost = false,
                            painAmount = 0,
                            canAttack = canAttack,
                            exactIndependentTap = !tapBlockedBySickness
                        )
                    }
                    landSubtypeSeedColorless = effectiveColorless
                    landSubtypeSeedColors = effectiveColors
                }
            }

            // Collect all tap-based mana abilities to build a combined ManaSource
            val combinedColors = mutableSetOf<Color>()
            var producesColorless = false
            val yields = TapYields()
            // Extra mana produced by the SAME tap when one mana ability adds more than one mana of
            // different kinds via a CompositeEffect — Gruul Turf's "{T}: Add {R}{G}" and Mossfire
            // Valley's "{1}, {T}: Add {R}{G}" are `AddMana(RED) then AddMana(GREEN)`. `producesColors`
            // models a *choice* of one color, so it can't hold "R AND G on one tap"; the additional
            // leaves are folded into the bonus-mana channel that auras already use (the solver knows
            // how to spend it — see useSource / spendBonusMana / payColoredPipFromAuraBonus). Without
            // this the second color is dropped and a spell payable only with it (Grumgully {1}{R}{G})
            // is wrongly reported unaffordable, so the client never highlights it.
            var extra: CompositeProduction? = null
            // An ability on this source adds "mana of different colors" (ManaSource.differentColors).
            var producesDifferentColors = false
            var anyAbilityHasNoPainCost = false
            var minPainAmount = Int.MAX_VALUE
            // Track which accepted abilities required sacrificing the source (e.g. Treasure).
            // The source is marked `requiresSacrifice` only when every accepted mana ability
            // requires sacrifice — if any accepted ability is non-sac, prefer that path.
            var anyAcceptedWithSac = false
            var anyAcceptedWithoutSac = false
            // Mirror of anyAcceptedWith[out]Sac for composite tap+TapPermanents abilities
            // (Springleaf Drum). The source surfaces a non-null `tapPermanentsSubCost` only
            // when every accepted mana ability requires the secondary tap.
            var anyAcceptedWithTapPermanents = false
            var anyAcceptedWithoutTapPermanents = false
            var firstAcceptedTapPermanentsSubCost: TapPermanentsSubCost? = null
            // Track restrictions: if any ability is unrestricted, the source is unrestricted
            var hasUnrestrictedAbility = false
            var commonRestriction: ManaRestriction? = null
            var firstRestrictionSeen = false
            // Set when two abilities on this source have different non-null restrictions —
            // the cached aggregate then mis-represents what the source can produce for a
            // specific context, and the solver re-runs us with a context to disambiguate.
            var hasMixedRestrictions = false
            // Track per-color restrictions (for sources with mixed restricted/unrestricted abilities)
            val perColorRestrictions = mutableMapOf<Color, ManaRestriction?>()
            // Track the minimum life cost (pain) per color, and for colorless production,
            // across the abilities producing each — see ManaSource.colorPainCost.
            val perColorPainCost = mutableMapOf<Color, Int>()
            var cheapestColorlessPain = Int.MAX_VALUE
            var cheapestColorlessActivation = Int.MAX_VALUE
            // Set when a mana ability was skipped purely because its dynamic amount is zero right
            // now. It gates the land fallback below: such a land is not a colorless source.
            var hadDryManaAbility = false
            // Set when an ability was skipped because its life cost can't be paid (Mana Confluence
            // at 0 life): like a dry ability, the land must not fall through to a phantom {C}.
            var hadUnpayableLifeAbility = false
            // Track which colors are produceable WITHOUT sacrificing the source. A color is
            // sacrifice-free if any accepted ability producing it has no SacrificeSelf cost.
            // Colors in `combinedColors` but not here can only be made by sacrificing — the
            // auto-pay solver must not pick those (see ManaSource.colorsRequiringSacrifice).
            val sacrificeFreeColors = mutableSetOf<Color>()
            // Spell riders contributed per color by abilities on this source (e.g.
            // Cavern of Souls' "Add one mana of any color" carries
            // MakesSpellUncounterable on every color it can produce, while its
            // plain `{T}: Add {C}` ability contributes nothing).
            val perColorRiders = mutableMapOf<Color, MutableSet<ManaSpellRider>>()
            val colorlessRiders = mutableSetOf<ManaSpellRider>()

            // Seed the accumulators with a basic land's intrinsic subtype mana (Rule 305.7) when a
            // printed or granted mana ability kept us out of the short-circuit. This tap is
            // unrestricted, free, sacrifice-free and rider-free. Other abilities can add
            // their own colors/restrictions on top in the loop below.
            landSubtypeSeedColors?.let { seed ->
                yields.record(0, seed, colorless = landSubtypeSeedColorless, amount = 1)
                if (landSubtypeSeedColorless) {
                    producesColorless = true
                    cheapestColorlessPain = 0
                    cheapestColorlessActivation = 0
                }
                anyAbilityHasNoPainCost = true
                anyAcceptedWithoutSac = true
                anyAcceptedWithoutTapPermanents = true
                combinedColors.addAll(seed)
                sacrificeFreeColors.addAll(seed)
                for (color in seed) {
                    perColorRestrictions[color] = null
                    perColorPainCost[color] = 0
                }
                hasUnrestrictedAbility = true
            }

            // Explicit mana abilities, including a nonbasic land's {T}: Add {R}{G}, must see
            // the same mana replacements as intrinsic abilities and a manual activation: each
            // outcome the player can choose is one more thing the ability can produce.
            val landRules = landManaRules(state, entityId, manaStatics)
            val replacedAbilities = if (landRules.isEmpty() && productionRule == null) manaAbilities else manaAbilities.flatMap { printed ->
                val tapRules = if (printed.cost.hasTapCost()) landRules else emptyList()
                fun colorsOf(set: com.wingedsheep.sdk.scripting.values.ManaColorSet) =
                    ManaColorSetResolver.resolve(set, state, projected, entityId, playerId, cardRegistry, predicateEvaluator)
                val tapped = LandManaReplacement.alternatives(printed.effect, tapRules, ::colorsOf)
                val alternatives = productionRule?.let { rule ->
                    tapped.flatMap { LandManaReplacement.alternatives(it, listOf(rule), ::colorsOf) }.distinct()
                } ?: tapped
                // An ability that adds several kinds of mana at once counts its extra mana per ability, so
                // alternatives of one would add up. One outcome is a safe plan; a manual tap offers them all.
                (if (alternatives.any { LandManaReplacement.leafCount(it) > 1 }) alternatives.take(1) else alternatives)
                    .map { printed.copy(effect = it) }
            }
            for (ability in replacedAbilities) {
                // Skip abilities whose activation restrictions aren't satisfied
                // (e.g., Lys Alana Dignitary's "only if there is an Elf card in your graveyard").
                if (!usableDuringPayment(state, playerId, entityId, ability)) {
                    continue
                }

                // An extra sacrifice must be selected by an explicit activation, never auto-paid.
                if (ManaSymbolCosts.activation(state, ability.cost) !== ability.cost) continue

                // Detect pain cost and mana activation cost in mana abilities
                var abilityHasPainCost = false
                var abilityPainAmount = 0
                var abilityActivationManaCost = 0
                var abilityRequiresSacrifice = false
                var abilityTapPermanentsSubCost: TapPermanentsSubCost? = null
                val abilityCanBeUsed = when (val cost = ability.cost) {
                    is AbilityCost.Tap -> true
                    // No {T}: not a source to tap, and usable more than once. Life-only ones are
                    // counted by lifeFundedMana, the rest by calculateExplicitActivationBonusMana.
                    is AbilityCost.Atom -> false
                    is AbilityCost.Composite -> {
                        var hasTap = false
                        var hasUnsupportedSubCost = false
                        for (subCost in cost.costs) {
                            when (subCost) {
                                is AbilityCost.Tap -> hasTap = true
                                is AbilityCost.Atom -> when (val atom = subCost.atom) {
                                    is CostAtom.PayLife -> {
                                        abilityHasPainCost = true
                                        abilityPainAmount = maxOf(
                                            abilityPainAmount,
                                            CostAtomAmounts.life(state, atom, playerId, predicateEvaluator, entityId),
                                        )
                                    }
                                    is CostAtom.Mana -> {
                                        abilityActivationManaCost += atom.cost.cmc
                                    }
                                    // TapPermanents as a sub-cost (Springleaf Drum:
                                    // "{T}, Tap an untapped creature you control: Add …"). Same
                                    // treatment as SacrificeSelf — auto-pay refuses to silently
                                    // consume the secondary tap target; manual menus offer the
                                    // source and the resumer prompts for the creature.
                                    // The sub-cost can't carry the shared-creature-type group rule,
                                    // so such a cost stays an explicit ActivateAbility entry.
                                    // Nor the untap mirror: the sub-cost only ever taps.
                                    is CostAtom.TapPermanents -> if (atom.sharedCreatureType || atom.untaps) {
                                        hasUnsupportedSubCost = true
                                    } else {
                                        abilityTapPermanentsSubCost = TapPermanentsSubCost(
                                            count = atom.count,
                                            filter = atom.filter,
                                            excludeSelf = atom.excludeSelf
                                        )
                                    }
                                    // Other choice atoms (sacrifice-something-else, discard, …) still
                                    // require explicit ActivateAbility entry.
                                    else -> hasUnsupportedSubCost = true
                                }
                                // SacrificeSelf (Treasure: "{T}, Sacrifice this artifact: Add …").
                                // Auto-tap won't pick these (filtered in solve()), but they appear
                                // in `findAvailableManaSources` so manual-selection UIs can offer
                                // them; selecting one triggers an explicit sacrifice in the resumer.
                                is AbilityCost.SacrificeSelf -> abilityRequiresSacrifice = true
                                // Other choice costs (Forage, sacrifice-something-else, etc.) still
                                // require explicit ActivateAbility entry.
                                else -> hasUnsupportedSubCost = true
                            }
                        }
                        val tapPermSubCost = abilityTapPermanentsSubCost
                        if (hasTap && !hasUnsupportedSubCost && tapPermSubCost != null) {
                            // Verify enough untapped non-source permanents are available to satisfy
                            // the secondary tap. If not, this ability is not usable right now.
                            if (!hasEnoughTapTargets(state, playerId, entityId, tapPermSubCost)) {
                                abilityTapPermanentsSubCost = null
                                false
                            } else {
                                true
                            }
                        } else {
                            hasTap && !hasUnsupportedSubCost
                        }
                    }
                    else -> false // Skip non-tap mana abilities
                }

                if (!abilityCanBeUsed) continue
                // A sacrifice-self mana ability whose source no cost may sacrifice (Angel of
                // Jubilation on a creature) can't be activated at all, so it is no mana source.
                if (abilityRequiresSacrifice && !com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, entityId)) continue

                // A mana ability whose life cost (printed "Pay N life" plus any Thran Portal tax)
                // its controller can't pay can't be activated (CR 119.4), so auto-pay mustn't pick it.
                if (abilityHasPainCost &&
                    !CostAtomAmounts.canPayLife(state, playerId, ManaAbilityLifeCost.total(state, entityId, ability, playerId, predicateEvaluator), LifePaymentPurpose.ACTIVATE_MANA_ABILITY)
                ) {
                    hadUnpayableLifeAbility = true
                    continue
                }

                if (abilityRequiresSacrifice) anyAcceptedWithSac = true else anyAcceptedWithoutSac = true
                if (abilityTapPermanentsSubCost != null) {
                    anyAcceptedWithTapPermanents = true
                    if (firstAcceptedTapPermanentsSubCost == null) {
                        firstAcceptedTapPermanentsSubCost = abilityTapPermanentsSubCost
                    }
                } else {
                    anyAcceptedWithoutTapPermanents = true
                }

                // Check summoning sickness for creatures (non-lands)
                if (isCreature && tapBlockedBySickness) {
                    continue // Can't use this ability due to summoning sickness
                }

                val manaEffect = manaProducingEffect(ability.effect, state, entityId, playerId)

                // A mana ability whose mana goes to a player picked as it resolves (Spectral
                // Searchlight: "Choose a player. That player adds …") isn't an auto-pay source:
                // who gets the mana, and who picks its color, are real decisions the fast path
                // can't make on the player's behalf. It stays activatable by hand.
                if (manaEffect is AddManaOfChoiceEffect && manaEffect.recipient != EffectTarget.Controller) continue

                // A dynamic amount that evaluates to zero right now — Gaea's Cradle with no
                // creatures, Marwyn the Nurturer at 0 power, Quintorius Kand with nothing exiled —
                // adds no mana at all, even though the ability stays activatable. Skip the ability
                // whole rather than just zeroing its amount: it must not contribute its colors,
                // claim a tap's worth of mana, or drag its pain/sacrifice shape into the combined
                // source. A permanent whose every mana ability is dry is not a mana source at all:
                // a non-land drops out below on its own, and the land fallback is gated on the flag
                // set here so it can't quietly re-offer the land as a colorless one.
                val producing = afterOwnCounters(ability.effect, manaEffect, state, entityId, playerId)
                if (addsNoManaRightNow(ability.effect, manaEffect, producing, entityId, playerId)) {
                    hadDryManaAbility = true
                    continue
                }

                // Pain modeled as a self-damage side effect in the ability's effect chain
                // (Battlefield Forge: "{T}: Add {R} or {W}. This land deals 1 damage to you.")
                // counts the same as a PayLife cost atom.
                val effectPain = selfInflictedPain(ability.effect, state, entityId, playerId)
                if (effectPain > 0) {
                    abilityHasPainCost = true
                    abilityPainAmount += effectPain
                }

                if (!abilityHasPainCost) anyAbilityHasNoPainCost = true
                if (abilityHasPainCost) minPainAmount = minOf(minPainAmount, abilityPainAmount)

                // Accumulate production from effect.
                // Note: maxManaAmount tracks the GROSS mana produced per tap (not net of
                // activation cost). The solver accounts for ability activation mana costs
                // separately via colorActivationManaCost / colorlessActivationManaCost,
                // tapping additional sources to cover them.
                val effectColors = mutableSetOf<Color>()
                // A sacrifice or secondary tap has to be chosen explicitly. Its extra leaves
                // must never ride along on an automatic activation of the same source.
                if (extra == null && !abilityRequiresSacrifice && abilityTapPermanentsSubCost == null) {
                    extra = compositeProduction(
                        ability.effect, manaEffect, producing, entityId, playerId, abilityActivationManaCost
                    )
                }
                val effectRestriction: ManaRestriction? = ChosenTypeManaRestriction.bind(when (val effect = manaEffect) {
                    is AddManaEffect -> {
                        combinedColors.add(effect.color)
                        effectColors.add(effect.color)
                        val manaAmount = evaluateManaAmount(effect.amount, producing, entityId, playerId)
                        yields.record(abilityActivationManaCost, listOf(effect.color), colorless = false, amount = manaAmount)
                        if (effect.riders.isNotEmpty()) {
                            perColorRiders.getOrPut(effect.color) { mutableSetOf() }.addAll(effect.riders)
                        }
                        effect.restriction
                    }
                    is AddColorlessManaEffect -> {
                        producesColorless = true
                        val manaAmount = evaluateManaAmount(effect.amount, producing, entityId, playerId)
                        yields.record(abilityActivationManaCost, emptyList(), colorless = true, amount = manaAmount)
                        colorlessRiders.addAll(effect.riders)
                        effect.restriction
                    }
                    is AddManaOfChoiceEffect -> {
                        val resolved = ManaColorSetResolver.resolve(
                            colorSet = effect.colorSet,
                            state = state,
                            projected = state.projectedState,
                            sourceId = entityId,
                            controllerId = playerId,
                            cardRegistry = cardRegistry,
                            predicateEvaluator = predicateEvaluator
                        )
                        // An amount sized by the color picked ("devotion to that color" — Nykthos)
                        // yields per color; a color that would add nothing isn't producible.
                        val perColor = if (effect.amount.readsChosenColor()) {
                            resolved.associateWith { evaluateManaAmount(effect.amount, producing, entityId, playerId, it) }
                                .filterValues { it > 0 }
                        } else null
                        val originalColors = perColor?.keys ?: resolved
                        val output = effect.output
                        val replaced = (output as? ManaSymbol.Colored)?.color
                        val colorless = output != null && replaced == null && originalColors.isNotEmpty()
                        val producible = when {
                            colorless -> emptySet()
                            replaced != null && originalColors.isNotEmpty() -> setOf(replaced)
                            else -> originalColors
                        }
                        if (colorless) {
                            producesColorless = true
                            colorlessRiders.addAll(effect.riders)
                            cheapestColorlessPain = minOf(cheapestColorlessPain, abilityPainAmount)
                            cheapestColorlessActivation = minOf(cheapestColorlessActivation, abilityActivationManaCost)
                        }
                        combinedColors.addAll(producible)
                        effectColors.addAll(producible)
                        if (perColor != null) {
                            for ((color, manaAmount) in perColor) {
                                yields.record(abilityActivationManaCost, if (colorless) emptyList() else listOf(replaced ?: color), colorless = colorless, amount = manaAmount)
                            }
                        } else if (resolved.isNotEmpty()) {
                            val manaAmount = evaluateManaAmount(effect.amount, producing, entityId, playerId)
                            yields.record(abilityActivationManaCost, producible, colorless = colorless, amount = manaAmount)
                            if (effect.riders.isNotEmpty()) {
                                for (color in producible) {
                                    perColorRiders.getOrPut(color) { mutableSetOf() }.addAll(effect.riders)
                                }
                            }
                        }
                        effect.restriction
                    }
                    is AddDynamicManaEffect -> {
                        combinedColors.addAll(effect.allowedColors)
                        effectColors.addAll(effect.allowedColors)
                        if (effect.differentColors) producesDifferentColors = true
                        val manaAmount = evaluateManaAmount(effect.amountSource, producing, entityId, playerId)
                            .let { if (effect.differentColors) minOf(it, effect.allowedColors.size) else it }
                        yields.record(abilityActivationManaCost, effect.allowedColors, colorless = false, amount = manaAmount)
                        effect.restriction
                    }
                    else -> null
                }, state, entityId)

                // Record the cheapest pain per color / for colorless this ability produces.
                for (color in effectColors) {
                    val existing = perColorPainCost[color]
                    perColorPainCost[color] = if (existing == null) abilityPainAmount
                    else minOf(existing, abilityPainAmount)
                }
                if (manaEffect is AddColorlessManaEffect) {
                    cheapestColorlessPain = minOf(cheapestColorlessPain, abilityPainAmount)
                    cheapestColorlessActivation = minOf(cheapestColorlessActivation, abilityActivationManaCost)
                }

                // Record which colors this ability can produce without sacrifice.
                if (!abilityRequiresSacrifice) {
                    sacrificeFreeColors.addAll(effectColors)
                }

                // Track per-color restrictions: null means unrestricted
                for (color in effectColors) {
                    val existing = perColorRestrictions[color]
                    if (existing == null && color in perColorRestrictions) {
                        // Already have an unrestricted ability for this color — stays unrestricted
                    } else if (effectRestriction == null) {
                        // This ability is unrestricted for this color
                        perColorRestrictions[color] = null
                    } else if (existing == null && color !in perColorRestrictions) {
                        // First ability for this color — record its restriction
                        perColorRestrictions[color] = effectRestriction
                    } else if (existing != null && existing != effectRestriction) {
                        // Different restriction — collapse for the cached aggregate
                        // (player can choose which ability to activate) and flag this
                        // source as context-sensitive so solve() re-runs us with the
                        // payment context.
                        perColorRestrictions[color] = null
                        hasMixedRestrictions = true
                    }
                }

                // Track restriction for the combined source
                if (effectRestriction == null) {
                    hasUnrestrictedAbility = true
                } else if (!firstRestrictionSeen) {
                    commonRestriction = effectRestriction
                    firstRestrictionSeen = true
                } else if (commonRestriction != effectRestriction) {
                    // Different restrictions across abilities — treat as unrestricted
                    // (player can choose which ability to activate); flag for the
                    // context-aware re-solve.
                    hasUnrestrictedAbility = true
                    hasMixedRestrictions = true
                }
            }

            // If we found any usable mana abilities, return the combined source
            if (combinedColors.isNotEmpty() || producesColorless) {
                // If any ability has no pain cost, the source is not a pain source
                val hasPainCost = !anyAbilityHasNoPainCost && minPainAmount < Int.MAX_VALUE
                val painAmount = if (hasPainCost) minPainAmount else 0

                // Determine combined restriction: unrestricted if any ability is unrestricted
                val sourceRestriction = if (hasUnrestrictedAbility) null else commonRestriction

                // Build the per-color restrictions map (only include restricted colors)
                val restrictedColors = perColorRestrictions
                    .filter { (_, restriction) -> restriction != null }
                    .mapValues { (_, restriction) -> restriction!! }

                // Only record activation costs > 0 (the default is "free to produce").
                val colorActivationCosts = yields.costs.filterValues { it > 0 }
                val maxManaAmount = yields.maximum
                val colorlessAmountMax = yields.colorless
                // A {U}{U} mode and a {U}{B} mode are different activations, even if the
                // price and primary color match. Never append {B} to the two-blue tap.
                extra = extra?.takeIf { yields.selectComposite(it) }

                // Only record pain > 0 (the default is "pain-free").
                val colorPainCosts = perColorPainCost
                    .filter { (_, pain) -> pain > 0 }

                // Mark the source as sacrifice-required only when every accepted ability
                // demanded sacrifice. If any non-sac ability was accepted, that path is
                // preferred and the source is offered without sacrifice.
                val requiresSacrifice = anyAcceptedWithSac && !anyAcceptedWithoutSac

                // Colors this mixed source can only produce by sacrificing. When the whole
                // source is sacrifice-bound (requiresSacrifice == true) this stays empty — the
                // source is dropped from auto-pay entirely by the existing filter, so there's
                // no need to also tag individual colors.
                val colorsRequiringSacrifice = if (requiresSacrifice) emptySet()
                else combinedColors - sacrificeFreeColors

                // Same rule for the tap-another-permanent sub-cost: surface it only when
                // every accepted ability requires the secondary tap. If any plain mana
                // ability was accepted, that path is preferred.
                val tapPermanentsSubCost = if (anyAcceptedWithTapPermanents && !anyAcceptedWithoutTapPermanents) {
                    firstAcceptedTapPermanentsSubCost
                } else {
                    null
                }

                return@mapNotNull ManaSource(
                    entityId = entityId,
                    name = card.name,
                    producesColors = combinedColors,
                    producesColorless = producesColorless,
                    isBasicLand = isBasicLand,
                    isLand = projected.hasType(entityId, "LAND"),
                    isCreature = isCreature,
                    hasNonManaAbilities = hasNonManaAbilities,
                    hasPainCost = hasPainCost,
                    painAmount = painAmount,
                    canAttack = canAttack,
                    manaAmount = maxManaAmount,
                    // Only kinds that yield less than the best ability are recorded; the common
                    // single-amount source leaves both empty and reads maxManaAmount everywhere.
                    largerTaps = yields.larger.orEmpty(),
                    colorAmounts = yields.amounts.filter { (_, amount) -> amount in 1 until maxManaAmount },
                    colorlessAmount = colorlessAmountMax.takeIf { producesColorless && it in 1 until maxManaAmount },
                    compositeColorlessMana = extra?.colorless ?: 0,
                    compositePrimaryColor = extra?.primary,
                    compositeActivationCost = extra?.cost ?: 0,
                    compositeBonusMana = extra?.colored.orEmpty(),
                    compositeRestrictions = extra?.restrictions.orEmpty(),
                    differentColors = producesDifferentColors,
                    restriction = sourceRestriction,
                    colorRiders = perColorRiders.mapValues { (_, v) -> v.toSet() },
                    colorlessRiders = colorlessRiders.toSet(),
                    colorRestrictions = restrictedColors,
                    colorActivationManaCost = colorActivationCosts,
                    colorlessActivationManaCost = if (producesColorless && cheapestColorlessActivation != Int.MAX_VALUE) {
                        cheapestColorlessActivation
                    } else 0,
                    colorPainCost = colorPainCosts,
                    colorlessPainCost = if (producesColorless && cheapestColorlessPain != Int.MAX_VALUE) {
                        cheapestColorlessPain
                    } else 0,
                    requiresSacrifice = requiresSacrifice,
                    colorsRequiringSacrifice = colorsRequiringSacrifice,
                    hasContextSensitiveAbilities = hasMixedRestrictions,
                    tapPermanentsSubCost = tapPermanentsSubCost,
                    exactIndependentTap = staticGrantedManaAbilities.isEmpty() &&
                        tapsIndependently(rawManaAbilities, state, entityId, playerId, spellContext),
                )
            }

            // Fall back to land subtype logic for lands without explicit abilities
            // (lands without basic land subtypes that also have no explicit mana abilities
            // produce colorless mana, e.g., Wastes)
            // Skip lands that have non-mana activated abilities but no mana abilities
            // (e.g., fetch lands like Windswept Heath)
            if (!card.typeLine.isLand) return@mapNotNull null
            // Do not invent colorless mana for a face-down card or a land stripped of its abilities.
            if (projected.hasLostManaAbilities(entityId)) return@mapNotNull null
            // A summoning-sick creature-land can't pay {T} at all, so it has no fallback mana either.
            if (isCreature && tapBlockedBySickness) return@mapNotNull null
            if (allAbilities.isNotEmpty() && manaAbilities.isEmpty()) return@mapNotNull null
            // A land whose mana ability is dry right now (Gaea's Cradle with no creatures) must not
            // fall through to the colorless default — that would invent a {C} the land cannot
            // produce, which is the same phantom mana this fix exists to remove. Lands whose
            // abilities the loop rejected for *other* reasons (an unsatisfied activation
            // restriction, a cost shape auto-tap doesn't model)
            // still reach the fallback exactly as before; whether they should is a separate
            // question from this one, and not one to settle silently here.
            if (hadDryManaAbility || hadUnpayableLifeAbility) return@mapNotNull null

            colorlessLand(entityId, card.name, isBasicLand, hasNonManaAbilities)
        }.mapNotNull { withLifeTax(state, playerId, it) }
            .map { withTapTriggerPain(state, playerId, it) }
            // Replacements change the source's production before any separate tap bonus mirrors it.
            .map { source -> augmentWithSourceTapManaMultiplier(state, source, manaStatics) }
            .let { sources ->
                if (hasDampLandManaProduction(state)) applyLandManaDampening(sources) else sources
            }
            .map { source -> augmentWithAuraBonusMana(state, source, playerId, manaStatics) }
            .map { source -> augmentWithSourceTapBonusMana(state, source, playerId, manaStatics) }
            // CR 205.4g / 107.4h: a snow permanent's mana pays {S} and counts as "{S} spent".
            .map { source -> if (projected.isSnow(source.entityId)) source.copy(isSnow = true) else source }
            .let { sources ->
                if (borrowed.isEmpty()) sources
                else sources.map { source ->
                    // The grant's restriction rides on the borrowed source's mana, on top of its own.
                    val added = borrowed[source.entityId]?.restriction ?: return@map source
                    source.withBorrowedRestriction(added)
                }
            }
        return ManaSourceSearch(sources, dependsOnPayment)
    }

    /** A borrowing restriction covers every output. A restriction on the first output alone does not. */
    private fun ManaSource.withBorrowedRestriction(added: ManaRestriction): ManaSource {
        val extras = buildList<Color?> {
            addAll(compositeBonusMana.keys)
            if (compositeColorlessMana > 0) add(null)
        }
        return copy(
            restriction = BorrowedManaAbilities.combine(restriction, added),
            colorRestrictions = producesColors.associateWith { color ->
                BorrowedManaAbilities.combine(colorRestrictions[color], added)!!
            },
            compositeRestrictions = extras.associateWith { color ->
                BorrowedManaAbilities.combine(compositeRestrictions[color], added)!!
            },
        )
    }

    /** One tap chooses one ability. Track the cheapest yield of each color together
     * with its price, and keep a larger paid alternative only when it matters. */
    private class TapYields {
        val amounts = mutableMapOf<Color, Int>()
        val costs = mutableMapOf<Color, Int>()
        var larger: MutableMap<Color, ManaSource.PaidTap>? = null
        var colorless = 0
        var maximum = 1

        fun record(cost: Int, colors: Collection<Color>, colorless: Boolean, amount: Int) {
            maximum = maxOf(maximum, amount)
            if (colorless) this.colorless = maxOf(this.colorless, amount)
            for (color in colors) {
                val previous = costs[color]
                val previousAmount = amounts[color] ?: 0
                if (previous == null || cost < previous || (cost == previous && amount > previousAmount)) {
                    costs[color] = cost
                    amounts[color] = amount
                    if ((larger?.get(color)?.amount ?: 0) <= amount) larger?.remove(color)
                    if (previous != null && previousAmount > amount) remember(color, previous, previousAmount)
                } else if (amount > previousAmount) {
                    remember(color, cost, amount)
                }
            }
        }

        private fun remember(color: Color, cost: Int, amount: Int) {
            val options = larger ?: mutableMapOf<Color, ManaSource.PaidTap>().also { larger = it }
            val best = options[color]
            if (best == null || amount > best.amount || (amount == best.amount && cost < best.activationCost)) {
                options[color] = ManaSource.PaidTap(amount, cost)
            }
        }

        fun selectComposite(extra: CompositeProduction): Boolean {
            val color = extra.primary ?: return extra.amount == colorless
            if (extra.cost != costs[color]) return false
            val amount = amounts.getValue(color)
            if (amount > extra.amount) {
                // Both {U}{B} and {U}{U} must be available. Try the flexible tap first.
                remember(color, extra.cost, amount)
                amounts[color] = extra.amount
            }
            return true
        }
    }

    private class CompositeProduction(val primary: Color?, val cost: Int, val amount: Int) {
        val colored = mutableMapOf<Color, Int>()
        var colorless = 0
        val restrictions = mutableMapOf<Color?, ManaRestriction>()
    }

    /** Other fixed outputs of one tap. Each retains its own spending restriction. */
    private fun compositeProduction(
        effect: Effect, primary: Effect, state: GameState, source: EntityId, player: EntityId, cost: Int
    ): CompositeProduction? {
        if (effect !is CompositeEffect || (primary !is AddManaEffect && primary !is AddColorlessManaEffect)) return null
        var result: CompositeProduction? = null
        var skippedPrimary = false
        for (leaf in effect.effects) {
            if (!skippedPrimary && leaf === primary) {
                skippedPrimary = true
                continue
            }
            if (leaf !is AddManaEffect && leaf !is AddColorlessManaEffect) continue
            val amount = manaAmountOf(leaf, state, source, player) ?: continue
            if (amount <= 0) continue
            val extra = result ?: CompositeProduction(
                (primary as? AddManaEffect)?.color, cost, manaAmountOf(primary, state, source, player) ?: return null
            ).also { result = it }
            val color = (leaf as? AddManaEffect)?.color
            if (color == null) extra.colorless += amount else extra.colored.merge(color, amount, Int::plus)
            extractManaRestriction(leaf, state, source, player)?.let { extra.restrictions[color] = it }
        }
        return result
    }

    /**
     * Unwrap an ability's effect down to the mana-producing leaf the solver should read.
     *
     * Two wrappers can hide the mana effect from the structural inspection below:
     *  - [CompositeEffect] — the mana effect sits alongside bookkeeping effects.
     *  - [GatedEffect] from `Effects`/`Effects.If` — a *conditional* mana ability
     *    ("{T}: Add {G}. If you control a creature with power 4 or greater, add {G}{G} instead."
     *    — Raucous Audience) whose branch is chosen at resolution. The battlefield is stable during
     *    a single payment, so we evaluate the [Gate.WhenCondition] against the current state and read
     *    the branch that will actually run. Without this the [GatedEffect] falls through unread, the
     *    solver never sees the green, and the auto-tapper skips the source entirely.
     */
    private fun manaProducingEffect(
        effect: Effect,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
    ): Effect = when (effect) {
        is CompositeEffect -> effect.effects.firstOrNull {
            it is AddManaEffect ||
                it is AddColorlessManaEffect ||
                it is AddManaOfChoiceEffect ||
                it is AddDynamicManaEffect
        } ?: effect
        is GatedEffect -> branchTaken(effect, state, sourceId, playerId)
            ?.let { manaProducingEffect(it, state, sourceId, playerId) } ?: effect
        else -> effect
    }

    /**
     * Life [effect] costs [playerId], the controller of [sourceId], when it resolves right now: fixed
     * damage or life loss (Battlefield Forge, Cryptolith Fragment), including behind a condition that
     * currently holds (Tomb of Urami without an Ogre). Dynamic amounts are ignored (no printed mana
     * ability has one).
     */
    private fun selfInflictedPain(effect: Effect, state: GameState, sourceId: EntityId, playerId: EntityId): Int {
        fun fixedFor(target: EffectTarget, amount: DynamicAmount): Int {
            val hitsYou = target == EffectTarget.Controller ||
                target is EffectTarget.PlayerRef && (target.player == Player.You || target.player == Player.Each)
            return if (hitsYou) (amount as? DynamicAmount.Fixed)?.amount ?: 0 else 0
        }
        return when (effect) {
            is CompositeEffect -> effect.effects.sumOf { selfInflictedPain(it, state, sourceId, playerId) }
            is GatedEffect -> branchTaken(effect, state, sourceId, playerId)
                ?.let { selfInflictedPain(it, state, sourceId, playerId) } ?: 0
            is DealDamageEffect -> fixedFor(effect.target, effect.amount)
            is LoseLifeEffect -> fixedFor(effect.target, effect.amount)
            else -> 0
        }
    }

    /** The branch of a conditional [effect] that would run now, or null if none would or its gate isn't a condition. */
    private fun branchTaken(effect: GatedEffect, state: GameState, sourceId: EntityId, playerId: EntityId): Effect? {
        val gate = effect.gate as? Gate.WhenCondition ?: return null
        val context = EffectContext(sourceId = sourceId, controllerId = playerId, targets = emptyList(), xValue = 0)
        return if (conditionEvaluator.evaluate(state, gate.condition, context)) effect.then else effect.otherwise
    }

    private fun extractManaRestriction(
        effect: Effect,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
    ): ManaRestriction? {
        val restriction = when (val manaEffect = manaProducingEffect(effect, state, sourceId, playerId)) {
            is AddManaEffect -> manaEffect.restriction
            is AddColorlessManaEffect -> manaEffect.restriction
            is AddManaOfChoiceEffect -> manaEffect.restriction
            is AddDynamicManaEffect -> manaEffect.restriction
            else -> null
        }
        return ChosenTypeManaRestriction.bind(restriction, state, sourceId)
    }

    /** A successful result contains actual production; the caller still pays the exact floating allocation. */
    fun planScopedActivations(state: GameState, player: EntityId, cost: ManaCost,
        context: SpellPaymentContext?, xAmount: Int, xColors: Set<Color>, excludeSources: Set<EntityId> = emptySet(),
        reservedLife: Int = 0
    ): ScopedManaPlanResult {
        if (state.continuationStack.any {
                it is com.wingedsheep.engine.core.ScopedManaProductionContinuation && it.playerId == player
            }) return ScopedManaPlanResult.Unknown(setOf(ScopedManaSearchLimit.CONTINUATION_BOUNDARY))
        return scopedPlanner?.invoke()?.plan(state, player, cost, context, xAmount, xColors, excludeSources, reservedLife)
            ?: ScopedManaPlanResult.Unknown(setOf(ScopedManaSearchLimit.NO_EXECUTION_PROVIDER))
    }

    private fun independentTapEnvironment(state: GameState, playerId: EntityId): Boolean {
        // Tapping can change another source's abilities, costs or eligible production. Such
        // dependencies require executing the prefix, not proving it against one projection.
        if (state.floatingEffects.isNotEmpty() || state.grantedStaticAbilities.isNotEmpty() ||
            state.grantedReplacementEffects.isNotEmpty()) return false
        if (state.continuationStack.any { it is ManaAbilitySourcesContinuation &&
                it.playerId == playerId && it.sources.statePredicates.isNotEmpty() }) return false
        return state.getBattlefield().all { id ->
            val container = state.getEntity(id) ?: return@all false
            // Legacy production previews inspect some hidden statics. Decline this public
            // board shape uniformly, rather than let the hidden identity affect a proof.
            if (container.has<FaceDownComponent>()) return@all false
            if (container.get<ContinuousEffectSourceComponent>()
                    ?.effects?.isNotEmpty() == true) return@all false
            val card = container.get<CardComponent>() ?: return@all false
            val definition = cardRegistry.getCard(card.cardDefinitionId) ?: return@all false
            RoomFaceStatics.activeStaticAbilities(state, id, container, definition).all {
                    it is AdditionalManaOnTap || it is AdditionalManaOnSourceTap
                }
        }
    }

    private fun isIndependentFixedMana(effect: Effect): Boolean = when (effect) {
        is AddManaEffect -> effect.amount is DynamicAmount.Fixed
        is AddColorlessManaEffect -> effect.amount is DynamicAmount.Fixed
        is AddManaOfChoiceEffect -> effect.amount is DynamicAmount.Fixed &&
            effect.recipient == EffectTarget.Controller &&
            (effect.colorSet is ManaColorSet.Specific || effect.colorSet == ManaColorSet.AnyColor)
        else -> false
    }

    /**
     * The mana [effect] would add right now, or null when it is not an amount-bearing mana effect
     * (a non-mana leaf of a composite, or a shape with no amount to read such as "add one mana of
     * each color among …"). Null means "don't judge this one", never "zero".
     */
    private fun manaAmountOf(
        effect: Effect,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
    ): Int? = when (effect) {
        is AddManaEffect -> evaluateManaAmount(effect.amount, state, sourceId, playerId)
        is AddColorlessManaEffect -> evaluateManaAmount(effect.amount, state, sourceId, playerId)
        is AddManaOfChoiceEffect -> if (effect.amount.readsChosenColor()) {
            Color.entries.maxOf { evaluateManaAmount(effect.amount, state, sourceId, playerId, it) }
        } else {
            evaluateManaAmount(effect.amount, state, sourceId, playerId)
        }
        is AddDynamicManaEffect -> evaluateManaAmount(effect.amountSource, state, sourceId, playerId)
        else -> null
    }

    /**
     * True when activating this mana ability would add no mana whatsoever at this moment.
     *
     * Only a dynamic amount can be dry — every printed fixed amount is at least one — so this is
     * cheap for the common case: [evaluateManaAmount] returns a [DynamicAmount.Fixed] without
     * touching game state.
     *
     * [manaEffect] is the primary leaf [manaProducingEffect] picked out of [effect]. When that leaf
     * is dry the whole ability still isn't, necessarily: one tap can add several mana of different
     * kinds through a [CompositeEffect] (Gruul Turf's "{T}: Add {R}{G}"), so a sibling leaf that
     * still adds something keeps the ability alive. An effect with no readable amount answers
     * false — unknown shapes are assumed to produce, which is the conservative direction here.
     */
    private fun addsNoManaRightNow(
        effect: Effect,
        manaEffect: Effect,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
    ): Boolean {
        val primaryAmount = manaAmountOf(manaEffect, state, sourceId, playerId) ?: return false
        if (primaryAmount > 0) return false
        if (effect is CompositeEffect) {
            for (leaf in effect.effects) {
                if (leaf === manaEffect) continue
                if ((manaAmountOf(leaf, state, sourceId, playerId) ?: 0) > 0) return false
            }
        }
        return true
    }

    /**
     * [state] with the counters [effect] puts on its own source before [manaEffect] adds mana, so an
     * amount that counts them reads what the activation will (Empowered Autogenerator).
     */
    private fun afterOwnCounters(
        effect: Effect,
        manaEffect: Effect,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
    ): GameState {
        if (effect !is CompositeEffect) return state
        return effect.effects.takeWhile { it !== manaEffect }.filterIsInstance<AddCountersEffect>()
            .filter { it.target == EffectTarget.Self }
            .fold(state) { current, leaf ->
                val placed = ReplacementEffectUtils.applyCounterPlacementModifiers(
                    current, sourceId, leaf.counterType, leaf.count, playerId, predicateEvaluator, byEffect = true
                )
                current.addCounters(sourceId, leaf.counterType, placed)
            }
    }

    private fun evaluateManaAmount(
        amount: DynamicAmount,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
        chosenColor: Color? = null,
    ): Int {
        if (amount is DynamicAmount.Fixed) return amount.amount
        val context = EffectContext(
            sourceId = sourceId,
            controllerId = playerId,
            targets = emptyList(),
            xValue = null,
            chosenColor = chosenColor,
        )
        return maxOf(0, dynamicAmountEvaluator.evaluate(state, amount, context))
    }

    /**
     * The [com.wingedsheep.sdk.scripting.ReplaceLandManaColor] rules [landId] is subject to. They come from
     * [manaStatics] rather than a battlefield walk, so a board with none answers in zero work.
     */
    private fun landManaRules(
        state: GameState,
        landId: EntityId,
        manaStatics: ManaStaticsIndex
    ): List<com.wingedsheep.sdk.scripting.ReplaceLandManaColor> =
        if (manaStatics.landColorReplacements.isEmpty()) emptyList() else manaStatics.landColorReplacements.filter {
            predicateEvaluator.matches(
                state, state.projectedState, landId, it.static.filter,
                PredicateContext(controllerId = it.sourceControllerId, sourceId = it.sourceId)
            )
        }.map { it.static }

    /** The colors a land whose intrinsic mana is [colors] can make under those rules, and whether it makes colorless. */
    private fun replacedLandMana(
        state: GameState,
        landId: EntityId,
        colors: Set<Color>,
        manaStatics: ManaStaticsIndex
    ): Pair<Set<Color>, Boolean> {
        val produced = LandManaReplacement.producible(colors, landManaRules(state, landId, manaStatics))
        return produced.filterNotNull().toSet() to (null in produced)
    }

    /**
     * Checks if a mana source has auras attached with AdditionalManaOnTap
     * and augments the source with bonus mana information.
     */
    private fun augmentWithAuraBonusMana(
        state: GameState,
        source: ManaSource,
        playerId: EntityId,
        manaStatics: ManaStaticsIndex
    ): ManaSource {
        val attachedBonuses = manaStatics.auraBonusManaByTarget[source.entityId] ?: return source
        val landController = state.projectedState.getController(source.entityId) ?: playerId
        if (landController != playerId) return source

        var totalBonus = 0
        var snowBonus = 0
        var bonusColor: Color? = null
        var anyColorBonus = false

        for (bonus in attachedBonuses) {
            val additionalMana = bonus.static

            val context = EffectContext(
                sourceId = bonus.auraId,
                controllerId = landController,
                targets = emptyList(),
                xValue = null
            )

            val amount = dynamicAmountEvaluator.evaluate(state, additionalMana.amount, context)
            if (amount > 0) {
                // The aura is this mana's source (CR 106.3): a snow aura's bonus is snow mana.
                if (state.projectedState.isSnow(bonus.auraId) &&
                    (additionalMana.anyColor || additionalMana.color != null || bonus.chosenColor != null)) snowBonus += amount
                val replacement = state.projectedState.getController(bonus.auraId)
                    ?.let(state.projectedState::coloredManaReplacement)
                if (replacement != null && (additionalMana.anyColor || additionalMana.color != null || bonus.chosenColor != null)) {
                    totalBonus += amount
                    bonusColor = replacement
                } else if (additionalMana.anyColor) {
                    // Fertile Ground: one mana of any color — treat as flexible for the solve.
                    totalBonus += amount
                    anyColorBonus = true
                } else {
                    // Resolve the color: null means "read the aura's chosen color".
                    // If no color is chosen (shouldn't happen in practice), skip.
                    val manaColor = additionalMana.color
                        ?: bonus.chosenColor
                        ?: continue
                    totalBonus += amount
                    bonusColor = manaColor
                }
            }
        }

        return if (totalBonus > 0) {
            source.copy(bonusManaPerTap = totalBonus, bonusManaColor = bonusColor, bonusManaIsAnyColor = anyColorBonus, bonusManaSnowPerTap = snowBonus)
        } else {
            source
        }
    }

    /**
     * Augments a mana source with bonus mana from [AdditionalManaOnSourceTap]
     * statics anywhere on the battlefield. Covers both flavors:
     *  - Lavaleaper: filter = BasicLand, color = null (mirror produced color)
     *  - Badgermole Cub: filter = Creature.youControl(), color = GREEN
     *
     * Filter matching uses projected types and the static's projected controller. A
     * "you tap" condition tests that controller against the actual activator [matchesTap].
     *
     * Keep mirror bonuses separate until the solver knows the type the source tapped for.
     * A source producing two colors together permits either, a source offering a choice only one.
     */
    private fun augmentWithSourceTapBonusMana(
        state: GameState,
        source: ManaSource,
        tappingPlayerId: EntityId,
        manaStatics: ManaStaticsIndex
    ): ManaSource {
        if (manaStatics.sourceTapBonuses.isEmpty()) return source

        var totalBonus = 0
        var bonusColor: Color? = null
        var totalColorlessBonus = 0
        var mirrors = 0
        var onlyForColorless = 0
        var onlyForColored = 0
        var anyColorBonus = false

        for (entry in manaStatics.sourceTapBonuses) {
            val onSourceTap = entry.static
            // A player can explicitly tap to choose this bonus. Do not count the optional,
            // restricted payment as guaranteed unrestricted mana when planning auto-taps.
            if (onSourceTap.optional) continue
            // "Its controller adds …": a borrowed land's bonus isn't the payer's to spend.
            if (onSourceTap.recipient == BonusManaRecipient.PERMANENT_CONTROLLER &&
                state.projectedState.getController(source.entityId) != tappingPlayerId
            ) continue

            // Gate on the produced-mana type. At solve time the produced type is inferred from
            // what the source can supply: COLORLESS applies only to a source that produces {C},
            // COLORED only to one that produces a color.
            when (onSourceTap.whenProducing) {
                TappedForManaType.ANY -> {}
                TappedForManaType.COLORLESS -> if (!source.producesColorless && source.compositeColorlessMana == 0) continue
                TappedForManaType.COLORED -> if (source.producesColors.isEmpty() && source.compositeBonusMana.isEmpty()) continue
                // Predicted only for a source producing the chosen color alone (a basic): which
                // color a multi-color source will be tapped for isn't known at solve time, and a
                // bonus credited for a tap of another color would be mana the card never gives.
                TappedForManaType.CHOSEN_COLOR -> {}
            }
            val chosenColor: Color? = if (onSourceTap.whenProducing == TappedForManaType.CHOSEN_COLOR) {
                val chosen = state.getEntity(entry.sourceId)?.chosenColor() ?: continue
                if (source.producesColorless || source.producesColors != setOf(chosen)) continue
                chosen
            } else null

            if (!onSourceTap.matchesTap(
                    state, source.entityId, tappingPlayerId, entry.sourceId, entry.sourceControllerId, predicateEvaluator
                )) continue

            val effectContext = EffectContext(
                sourceId = entry.sourceId,
                triggeringEntityId = source.entityId,
                controllerId = tappingPlayerId,
                targets = emptyList(),
                xValue = null
            )
            val amount = dynamicAmountEvaluator.evaluate(state, onSourceTap.amount, effectContext)
            if (amount <= 0) continue

            val replacement = state.projectedState.coloredManaReplacement(entry.sourceControllerId)
            if (onSourceTap.anyColor && replacement == null) {
                totalBonus += amount
                if (onSourceTap.whenProducing == TappedForManaType.COLORED) onlyForColored += amount
                anyColorBonus = true
                continue
            }

            val resolvedColor = if (onSourceTap.anyColor || onSourceTap.color != null || chosenColor != null ||
                (source.producesColors.isNotEmpty() && !source.producesColorless && source.compositeColorlessMana == 0)
            ) replacement ?: onSourceTap.color ?: chosenColor else null
            if (resolvedColor == null) {
                if (onSourceTap.whenProducing == TappedForManaType.COLORLESS) {
                    totalColorlessBonus += amount
                    onlyForColorless += amount
                } else mirrors += amount
                continue
            }
            totalBonus += amount
            if (onSourceTap.whenProducing == TappedForManaType.COLORED) onlyForColored += amount
            bonusColor = bonusColor ?: resolvedColor
        }

        return if (totalBonus > 0 || totalColorlessBonus > 0 || mirrors > 0) {
            source.copy(
                mirrorManaPerTap = mirrors,
                bonusManaPerTap = source.bonusManaPerTap + totalBonus,
                bonusManaColor = source.bonusManaColor ?: bonusColor,
                bonusManaIsAnyColor = source.bonusManaIsAnyColor || anyColorBonus,
                bonusManaColorlessPerTap = source.bonusManaColorlessPerTap + totalColorlessBonus,
                bonusOnlyForColorless = source.bonusOnlyForColorless + onlyForColorless,
                bonusOnlyForColored = source.bonusOnlyForColored + onlyForColored,
            )
        } else {
            source
        }
    }

    /**
     * Scales a mana source's own per-tap output by every applicable [MultiplyManaOnSourceTap]
     * (Virtue of Strength: "If you tap a basic land for mana, it produces three times as much of
     * that mana instead").
     *
     * Three deliberate narrowings, all straight from the card's rulings:
     *
     * - Only [ManaSource.manaAmount] is scaled. `bonusManaPerTap` / `bonusManaColorlessPerTap` come
     *   from *separate* triggered mana abilities (Fertile Ground, Lavaleaper), which the multiplier
     *   does not touch.
     * - The source must actually be tapped for its mana ([hasSelfTapManaAbility]); a mana ability
     *   with no `{T}` in its cost is not "tapping a permanent for mana".
     * - Several instances multiply together (two Virtues → nine times as much), so the multipliers
     *   are folded with `*`, not `+`.
     *
     * The filter is evaluated from the static's own controller, exactly as
     * [augmentWithSourceTapBonusMana] does, so `.youControl()` transfers across control changes.
     */
    private fun augmentWithSourceTapManaMultiplier(
        state: GameState,
        source: ManaSource,
        manaStatics: ManaStaticsIndex
    ): ManaSource {
        if (manaStatics.sourceTapMultipliers.isEmpty()) return source
        if (!hasSelfTapManaAbility(state, source.entityId)) return source

        var multiplier = 1
        for (entry in manaStatics.sourceTapMultipliers) {
            if (entry.static.multiplier <= 1) continue
            val filterContext = PredicateContext(
                controllerId = entry.sourceControllerId,
                sourceId = entry.sourceId
            )
            if (!predicateEvaluator.matches(
                    state, state.projectedState, source.entityId, entry.static.sourceFilter, filterContext
                )
            ) continue
            multiplier *= entry.static.multiplier
        }

        // A multiplied "different colors" tap makes [multiplier] of each of several colors — groups
        // the distinct-unit model can't hold. Auto-pay plans and credits it as [multiplier] of the
        // chosen color only: never more than the tap makes, but the other colors' units are not
        // added. A player with a mana doubler gets the full output by activating it by hand.
        if (multiplier > 1 && source.differentColors) {
            return source.copy(
                exactIndependentTap = false,
                differentColors = false,
                manaAmount = multiplier,
                colorAmounts = emptyMap(),
                colorlessAmount = source.colorlessAmount?.let { it * multiplier },
            )
        }
        return if (multiplier > 1) {
            source.copy(
                exactIndependentTap = false,
                manaAmount = source.manaAmount * multiplier,
                colorAmounts = source.colorAmounts.mapValues { (_, amount) -> amount * multiplier },
                largerTaps = source.largerTaps.mapValues { (_, tap) -> tap.copy(amount = tap.amount * multiplier) },
                colorlessAmount = source.colorlessAmount?.let { it * multiplier },
            )
        } else source
    }

    /**
     * True when [entityId] produces mana through an ability that taps it — either an explicit
     * activated mana ability with `{T}` in its cost, or the intrinsic `{T}: Add …` a land gets from
     * its basic land subtypes (CR 305.6), which has no printed cost to inspect.
     */
    private fun hasSelfTapManaAbility(state: GameState, entityId: EntityId): Boolean {
        val container = state.getEntity(entityId) ?: return false
        val card = container.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(card.cardDefinitionId)
        val projected = state.projectedState
        if (projected.hasType(entityId, "LAND") &&
            IntrinsicManaAbilities.retainsIntrinsic(projected, entityId) &&
            projected.getSubtypes(entityId).any { it in basicLandSubtypeNames }
        ) return true
        if (projected.selfGrantedManaAbilities(entityId).any { it.cost.hasTapCost() }) return true
        return cardDef?.script?.activatedAbilities?.any {
            IntrinsicManaAbilities.printedManaAbility(it, projected, entityId) && abilityCostHasTap(it.cost)
        } == true
    }

    private fun abilityCostHasTap(cost: AbilityCost): Boolean = when (cost) {
        is AbilityCost.Tap -> true
        is AbilityCost.Composite -> cost.costs.any { abilityCostHasTap(it) }
        else -> false
    }

    /**
     * Get mana abilities granted to an entity by static abilities on battlefield permanents.
     * E.g., Clement, the Worrywort grants "{T}: Add {G} or {U}" to Frog creatures.
     *
     * Apart from grants projected onto the holder itself, these are collected once into [manaStatics] — including the
     * unlocked-Room-face ones (CR 709.5), so Greenhouse's "Lands you control have '{T}: Add one
     * mana of any color'" feeds the auto-payer only while its door is unlocked. All that is left
     * here is matching [entityId] against each grant's filter, and on a board with no such grant
     * (nearly every board) that is no work at all.
     */
    private fun getStaticGrantedManaAbilities(
        entityId: EntityId,
        state: GameState,
        manaStatics: ManaStaticsIndex
    ): List<ActivatedAbility> {
        val held = state.projectedState.selfGrantedManaAbilities(entityId)
        if (manaStatics.manaAbilityGrantors.isEmpty() && manaStatics.donorGrantors.isEmpty()) return held

        val result = held.toMutableList()
        for (donor in manaStatics.donorGrantors) {
            if (!donorGrantReaches(state, donor.granterId, entityId, donor.grant, predicateEvaluator)) continue
            donorCardsActivatedAbilities(
                state, donor.granterId, cardRegistry, predicateEvaluator,
                donor.grant.donors, donor.grant.cardFilter, donor.grant.oncePerTurnEach
            ).filterTo(result) {
                it.isManaAbility &&
                    !state.projectedState.abilityGrantFromLost(entityId, donor.granterId, isManaAbility = true)
            }
        }
        for (grantor in manaStatics.manaAbilityGrantors) {
            val grant = grantor.grant
            if (state.projectedState.abilityGrantFromLost(
                    entityId, grantor.granterId, isManaAbility = true, grantor.staticGainedAt
                )
            ) continue
            // The index already captured the attachment for this state.
            val matches = if (grant.filter.scope == Scope.AttachedTo) {
                grantor.attachedToId == entityId && entityId !in grant.filter.excludedEntities
            } else {
                predicateEvaluator.matchesStaticGroup(
                    state, state.projectedState, grantor.granterId, entityId, grant.filter, grantor.granterControllerId
                )
            }
            if (matches) {
                result.add(grant.ability)
            }
        }

        return result
    }

    /**
     * Mana abilities granted to permanents by resolved effects ([GameState.grantedActivatedAbilities]
     * — Glorious Sunrise's "{T}: Add {G}{G}{G}", Hydro-Man's "{T}: Add {U}", Emrakul, the Exigent
     * Doom's "{T}: Add {C}{C}"), keyed by the permanent that has them. The same store the mana-ability
     * enumerator and the activation handler read, so the auto-payer and a manual tap agree on what a
     * permanent can produce. A grant whose "for as long as …" duration has already failed is left out
     * even before `EndedDurationExpiryCheck` removes it, and so is one a later "loses all abilities"
     * took ([GrantDurationGate.activatedGrantLive]).
     */
    internal fun runtimeGrantedManaAbilities(state: GameState): Map<EntityId, List<ActivatedAbility>> {
        if (state.activeActivatedGrants.isEmpty()) return emptyMap()
        return state.activeActivatedGrants
            .asSequence()
            .filter { it.ability.isManaAbility }
            .filter { GrantDurationGate.activatedGrantLive(state, it) }
            .groupBy({ it.entityId }, { it.abilityIn(state) })
    }

    /**
     * Check if any permanent on the battlefield has DampLandManaProduction.
     *
     * Deliberately *not* folded into [ManaStaticsIndex]: this runs once per
     * [findAvailableManaSources] call rather than once per candidate source, so it is O(battlefield)
     * already and was never part of the quadratic problem.
     */
    private fun hasDampLandManaProduction(state: GameState): Boolean {
        return state.projectedState.staticAbilityHolders(state, cardRegistry).any { entityId ->
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry)
            cardDef?.script?.staticAbilities?.any { it is DampLandManaProduction } == true
        }
    }

    /**
     * Apply Damping Sphere mana dampening to land sources.
     * Lands that would produce 2+ total mana are converted to produce 1 colorless instead.
     */
    private fun applyLandManaDampening(sources: List<ManaSource>): List<ManaSource> {
        return sources.map { source ->
            // Only dampen lands; non-land mana sources (mana dorks, mana rocks) are unaffected
            val totalMana = source.manaAmount + source.totalBonusMana
            if (source.isLand && totalMana >= 2) {
                source.copy(
                    exactIndependentTap = false,
                    // A distinct one-mana activation survives even when the composite is dampened.
                    producesColors = source.producesColors.filterTo(mutableSetOf()) {
                        source.amountFor(it) == 1 && (!source.hasComposite || it != source.compositePrimaryColor)
                    },
                    producesColorless = true,
                    manaAmount = 1,
                    colorAmounts = emptyMap(),
                    largerTaps = emptyMap(),
                    colorlessAmount = null,
                    compositeColorlessMana = 0,
                    compositeBonusMana = emptyMap()
                )
            } else {
                source
            }
        }
    }

    /**
     * Fold Thran Portal's "mana abilities of this land cost an additional N life" into [source]:
     * every kind it produces now costs that much more life, and a source whose controller can't
     * pay the life (CR 119.4) can't be activated at all, so it is dropped.
     */
    private fun withLifeTax(state: GameState, playerId: EntityId, source: ManaSource): ManaSource? {
        val tax = ManaAbilityLifeCost.tax(state, source.entityId)
        if (tax <= 0) return source
        if (!state.canPayLife(playerId, tax, LifePaymentPurpose.ACTIVATE_MANA_ABILITY)) return null
        return source.copy(
            hasPainCost = true,
            painAmount = source.painAmount + tax,
            colorPainCost = source.producesColors.associateWith { (source.colorPainCost[it] ?: 0) + tax },
            colorlessPainCost = if (source.producesColorless) source.colorlessPainCost + tax else source.colorlessPainCost,
        )
    }

    /** Record on [source] what its own "whenever this becomes tapped" trigger costs its controller (City of Brass). */
    private fun withTapTriggerPain(state: GameState, playerId: EntityId, source: ManaSource): ManaSource {
        val id = source.entityId
        val card = state.getEntity(id)?.get<CardComponent>() ?: return source
        val triggers = cardRegistry.getCard(card.cardDefinitionId)?.script?.triggeredAbilities.orEmpty().filter {
            val trigger = it.trigger
            it.binding == TriggerBinding.SELF && trigger is EventPattern.TapEvent && trigger.reason == null
        }
        if (triggers.isEmpty()) return source
        val projected = state.projectedState
        if (projected.hasLostAllAbilities(id) || projected.hasBasicLandTypesSetByEffect(id) ||
            projected.getController(id) != playerId) return source
        return source.copy(tapTriggerPain = triggers.sumOf { selfInflictedPain(it.effect, state, id, playerId) })
    }

    /**
     * Finds the best source to produce a specific color.
     * Uses priority-based selection to pick the optimal source.
     * Respects per-color mana restrictions when a spell context is provided.
     */
    private fun findBestSourceForColor(
        sources: List<ManaSource>,
        color: Color,
        handRequirements: Map<Color, Int>,
        availableSourcesByColor: Map<Color, Int>,
        spellContext: SpellPaymentContext? = null,
        preferGenericBarred: Boolean = false,
        preferColorless: Boolean = false,
    ): ManaSource? {
        return sources
            .filter { it.availableColorsFor(spellContext).contains(color) }
            .minWithOrNull(compareBy<ManaSource> { if (preferGenericBarred && !it.paysGenericWith(color)) 0 else 1 }
                .thenByDescending { source -> source.largerTaps[color]?.amount == source.amountFor(color) }.thenBy {
                calculateTapPriority(it, handRequirements, availableSourcesByColor) +
                    painPenalty(it, it.colorPainCost[color] ?: 0) +
                    forgoneManaPenalty(it, color, preferColorless)
            })
    }

    /**
     * Penalty for tapping [source] for [color] when another of its abilities would have made more
     * mana from the same tap — a Forest with a granted "{T}: Add {C}{C}" should pay a {G} pip only
     * when no plain Forest can, so its {C}{C} stays available for generic.
     */
    private fun forgoneManaPenalty(source: ManaSource, color: Color, preferColorless: Boolean): Int {
        val colorless = if (preferColorless && source.producesColorless) source.amountFor(null) + source.bonusOnlyForColorless else 0
        val forgone = maxOf(source.manaAmount, colorless) - source.amountFor(color)
        return if (forgone > 0) 25 * forgone else 0
    }

    /**
     * Extra tap-priority penalty for producing mana that costs [pain] life from [source].
     * Mirrors the pain-land rule in [calculateTapPriority], which already charges a source
     * whose *every* ability pains ([ManaSource.hasPainCost]) — such sources are skipped here
     * so the penalty isn't applied twice. This covers mixed sources (a free colorless ability
     * alongside painful colored ones) where the demanded color specifically costs life.
     */
    private fun painPenalty(source: ManaSource, pain: Int): Int =
        if (pain > 0 && !source.hasPainCost) 15 + pain else 0

    /**
     * The Phyrexian pips of [cost] an auto-payer should pay with 2 life each (CR 107.4f) — the
     * fewest that leave the rest of [cost] payable with mana, so life is only spent when mana
     * can't cover a pip. Empty when mana alone pays the whole cost (or it has no Phyrexian pips);
     * null when no split of life and mana pays it.
     *
     * This is the choice the player makes explicitly with [com.wingedsheep.engine.core.PaymentStrategy.Explicit.phyrexianLifePayments];
     * the auto-pay paths ask here so they spend exactly what [canPay] promised was affordable.
     */
    fun choosePhyrexianLifePayments(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        xValue: Int = 0,
        excludeSources: Set<EntityId> = emptySet(),
        spellContext: SpellPaymentContext? = null,
        xManaRestriction: Set<Color> = emptySet(),
        /**
         * What the life pays for. A Phyrexian pip mostly appears in a spell's or a non-mana
         * ability's cost, and every cost-scoped prohibition (Karn's Sylex) covers both alike; an
         * attack tax (Norn's Annex) is neither, so it passes [LifePaymentPurpose.OTHER].
         */
        purpose: LifePaymentPurpose = LifePaymentPurpose.ACTIVATE_ABILITY,
    ): List<Color>? {
        val pipColors = cost.phyrexianSymbols.mapNotNull { it.phyrexianLifeColor }
        if (pipColors.isEmpty()) return emptyList()
        // CR 119.8 — a player who can't lose life pays no Phyrexian pip with life; nor does one
        // forbidden to pay life for [purpose] (Karn's Sylex).
        val life = if (state.isLifePaymentBlocked(playerId, purpose)) 0 else (state.lifeTotal(playerId) - reservedLife).coerceAtLeast(0)
        for (lifePips in 0..pipColors.size) {
            // A player can't pay more life than they have (CR 119.4).
            if (lifePips * 2 > life) return null
            for (choice in colorMultisets(pipColors, lifePips)) {
                val reduced = cost.withPhyrexianPaidByLife(choice) ?: continue
                if (canPay(
                        state, playerId, reduced, xValue, excludeSources, spellContext,
                        xManaRestriction = xManaRestriction, phyrexianLifePipsCommitted = lifePips,
                        allowPhyrexianLife = false
                    )) return choice
            }
        }
        return null
    }

    /** Every distinct multiset of [size] colors drawn from [pool] (itself a multiset). */
    private fun colorMultisets(pool: List<Color>, size: Int): List<List<Color>> {
        val counts = pool.groupingBy { it }.eachCount().entries.toList()
        val out = mutableListOf<List<Color>>()
        fun extend(index: Int, remaining: Int, acc: List<Color>) {
            if (remaining == 0) { out.add(acc); return }
            if (index == counts.size) return
            val (color, available) = counts[index]
            for (take in minOf(available, remaining) downTo 0) {
                extend(index + 1, remaining - take, acc + List(take) { color })
            }
        }
        extend(0, size, emptyList())
        return out
    }

    /**
     * The mana each of a player's hand-picked [chosen] sources is credited with when they pay
     * [cost] — the solver run restricted to exactly those sources. The legacy explicit-payment
     * paths (cycling, plot, unlocking a door, turning face up, special actions) tap the chosen
     * sources directly; this lets them still stamp the tap's `PermanentTappedForManaEvent` with the
     * colour the land produced (C.A.M.P.). Empty when the chosen sources can't pay — the tap then
     * reads as colourless, the same as before the solver knew.
     */
    fun creditExplicitSources(
        state: GameState,
        playerId: EntityId,
        chosen: Collection<EntityId>,
        cost: ManaCost,
        xValue: Int = 0,
        spellContext: SpellPaymentContext? = null,
    ): Map<EntityId, ManaProduction> {
        if (chosen.isEmpty()) return emptyMap()
        val chosenSet = chosen.toSet()
        val excluded = findAvailableManaSources(state, playerId).map { it.entityId }.filter { it !in chosenSet }.toSet()
        return solve(state, playerId, cost, xValue, excludeSources = excluded, spellContext = spellContext)?.manaProduced.orEmpty()
    }

    /**
     * Checks if a player can pay a mana cost (from floating mana pool + auto-pay).
     * Considers floating mana first, then checks if remaining can be paid by tapping sources.
     */
    fun canPay(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        xValue: Int = 0,
        excludeSources: Set<EntityId> = emptySet(),
        spellContext: SpellPaymentContext? = null,
        precomputedSources: List<ManaSource>? = null,
        /** Colors that may pay the `{X}` portion ("spend only [colors] on X"); empty = any. */
        xManaRestriction: Set<Color> = emptySet(),
        /** Internal recursion tally for Phyrexian pips tentatively paid with life. */
        phyrexianLifePipsCommitted: Int = 0,
        /** False to ask whether mana alone pays [cost], every Phyrexian pip included. */
        allowPhyrexianLife: Boolean = true,
        /** Internal recursion tally for coloured pips relaxed by [offBattlefieldColorFixers]. */
        colorFixersCommitted: Int = 0,
        /** False to ask about [cost] with its monocolored hybrids left to the solver, none committed to generic. */
        monoHybridsAsGeneric: Boolean = true,
    ): Boolean {
        cost.colorlessHybridChoices()?.let { choices ->
            return choices.any {
                canPay(state, playerId, it, xValue, excludeSources, spellContext, precomputedSources,
                    xManaRestriction, phyrexianLifePipsCommitted, allowPhyrexianLife, colorFixersCommitted)
            }
        }
        // A Phyrexian pip may be paid with 2 life instead of its color. Try each distinct pip
        // choice before the mana-only solver below; recursive calls see a strictly smaller cost.
        // Paying down to exactly 0 is legal, though state-based actions will make the player lose.
        // CR 119.8 — a player who can't lose life pays no Phyrexian pip with life; nor does one
        // forbidden to pay life for costs (Karn's Sylex). A Phyrexian pip only appears in a spell's
        // or a non-mana ability's cost, and every such prohibition covers both alike.
        val life = if (state.isLifePaymentBlocked(playerId, LifePaymentPurpose.ACTIVATE_ABILITY)) 0 else (state.lifeTotal(playerId) - reservedLife).coerceAtLeast(0)
        if (phyrexianLifePipsCommitted > 0 && phyrexianLifePipsCommitted * 2 > life) return false
        if (allowPhyrexianLife && (phyrexianLifePipsCommitted + 1) * 2 <= life) {
            val triedColors = mutableSetOf<Color>()
            for (pip in cost.phyrexianSymbols) {
                val lifeColor = pip.phyrexianLifeColor ?: continue
                if (!triedColors.add(lifeColor)) continue
                val reduced = cost.withPhyrexianPaidByLife(listOf(lifeColor)) ?: continue
                if (canPay(
                        state, playerId, reduced, xValue, excludeSources, spellContext,
                        precomputedSources, xManaRestriction, phyrexianLifePipsCommitted + 1,
                        colorFixersCommitted = colorFixersCommitted
                    )) return true
            }
        }

        // Get the player's floating mana pool
        val poolComponent = state.getEntity(playerId)?.get<ManaPoolComponent>()
        val pool = if (poolComponent != null) {
            ManaPool(
                white = poolComponent.white,
                blue = poolComponent.blue,
                black = poolComponent.black,
                red = poolComponent.red,
                green = poolComponent.green,
                colorless = poolComponent.colorless,
                restrictedMana = poolComponent.restrictedMana,
                snowMana = poolComponent.snowMana,
                manaUnits = poolComponent.manaUnits,
                snowColorless = poolComponent.snowColorless
            ).withSpendingColors(state, playerId)
        } else {
            ManaPool().withSpendingColors(state, playerId)
        }

        val spendingScope = state.activeManaSpendingScope(playerId)
        if (spendingScope != null) {
            if (spellContext?.isAbilityActivation != true && state.continuationStack.any {
                    it is com.wingedsheep.engine.core.ScopedManaProductionContinuation && it.playerId == playerId
                }) return false
            val pending = if (spellContext?.isAbilityActivation == true) emptySet() else state.continuationStack
                .filterIsInstance<ManaSpendingObligationsContinuation>()
                .filter { it.playerId == playerId }.flatMap { it.pendingIds }.toSet()
            val floating = pool.allocateFloating(cost, spellContext,
                xValue * cost.xCount.coerceAtLeast(1), xManaRestriction)
            if (floating?.pool?.dischargedObligations?.containsAll(pending) == true) return true
            if (spellContext?.isAbilityActivation != true && scopedPlanner != null) {
                return scopedPlanner.invoke().plan(state, playerId, cost, spellContext,
                    xValue * cost.xCount.coerceAtLeast(1), xManaRestriction, excludeSources,
                    reservedLife = reservedLife + phyrexianLifePipsCommitted * 2) is ScopedManaPlanResult.Found
            }
            val sources = if (independentTapEnvironment(state, playerId))
                findAvailableManaSources(state, playerId, spellContext).filter {
                    it.entityId !in excludeSources
                }
                else emptyList()
            // This branch must never fall through to aggregate affordability: every activation
            // needs an exact contribution. Prior identities may wait until the final payment.
            return canPayWithIndependentTaps(pool, pending, sources, cost, spellContext,
                xValue * cost.xCount.coerceAtLeast(1), xManaRestriction)
        }

        // Pay partial from pool for the base cost, leaving what a color-restricted X needs
        val partialResult = pool.holdingForX(xValue * cost.xCount.coerceAtLeast(1), xManaRestriction).payPartial(cost, spellContext)
        val remainingCost = partialResult.remainingCost
        val poolAfterPartial = partialResult.newPool

        // Calculate how much X mana is needed (multiply by X symbol count for XX costs).
        // Eligible restricted floating mana counts toward X exactly like the payment path
        // (CastPaymentProcessor.autoPay) spends it; only allowed-color mana counts toward a
        // color-restricted X.
        val xSymbolCount = cost.xCount.coerceAtLeast(1)
        val totalXMana = xValue * xSymbolCount
        val xPaidFromPool = poolAfterPartial.xCoverage(totalXMana, xManaRestriction, spellContext)
        val xRemainingToPay = totalXMana - xPaidFromPool

        // If nothing remains after using pool (including X), we can pay
        if (remainingCost.isEmpty() && xRemainingToPay == 0) {
            return true
        }

        // Check if we can tap sources for the remaining cost (including remaining X)
        if (solve(state, playerId, remainingCost, xRemainingToPay, excludeSources, spellContext, precomputedSources, xManaRestriction) != null) return true

        // The solver sees only what the floating mana left unpaid, so a {2/W} it left whole can't be
        // paid with floating mana of other colors. Commit such pips to generic one at a time.
        if (monoHybridsAsGeneric) {
            for (relaxed in withMonoHybridAsGeneric(cost)) {
                if (canPay(
                        state, playerId, relaxed, xValue, excludeSources, spellContext, precomputedSources,
                        xManaRestriction, phyrexianLifePipsCommitted, allowPhyrexianLife, colorFixersCommitted
                    )) return true
            }
        }

        // A mana ability that functions from the hand or graveyard and turns {N} into N mana of any
        // color (Jack-o'-Lantern) adds no mana, so the bonus tally below skips it — what it adds is
        // fixing: each of its N mana lets one colored pip be paid by any mana. Try relaxing each
        // distinct colored pip in turn; recursive calls see one more fixer committed.
        val coloredPips = remainingCost.symbols.filterIsInstance<ManaSymbol.Colored>().map { it.color }.distinct()
        if (coloredPips.isNotEmpty() && colorFixersCommitted < offBattlefieldColorFixers(state, playerId, spellContext)) {
            for (color in coloredPips) {
                val index = cost.symbols.indexOfFirst { it == ManaSymbol.Colored(color) }
                if (index < 0) continue
                val relaxed = ManaCost(cost.symbols.toMutableList().also { it[index] = ManaSymbol.Generic(1) })
                if (canPay(
                        state, playerId, relaxed, xValue, excludeSources, spellContext, precomputedSources,
                        xManaRestriction, phyrexianLifePipsCommitted, allowPhyrexianLife, colorFixersCommitted + 1
                    )) return true
            }
        }

        // Fallback: check if "extras" — mana abilities the auto-tap solver doesn't pick — can
        // cover the remaining cost. Two flavors:
        //  1. TapPermanents (e.g. Birchlore Rangers): tap *other* permanents to produce mana.
        //  2. SacrificeSelf (e.g. Treasure tokens): a tap+sacrifice mana ability. The solver
        //     refuses to auto-tap these because paying SacrificeSelf in the auto-pay flow would
        //     mean silently losing the permanent; the player must opt-in by activating the
        //     ability directly. But the spell is still *affordable* — we just need to know it.
        //  3. Cost shapes findAvailableManaSources doesn't model at all (Ashnod's Altar's
        //     "Sacrifice a creature: Add {C}{C}" — no {T} anywhere in the cost).
        val sacrificeManaBySource = sacrificeSelfManaBySource(state, playerId, spellContext)
        val bonus = calculateTapPermanentsBonusMana(state, playerId)
            .plus(sacrificeManaBySource.values.fold(TapPermanentsBonusMana()) { acc, p -> acc + p })
            .plus(calculateCompositeTapPermanentsBonusMana(state, playerId))
            .plus(calculateExplicitActivationBonusMana(state, playerId, spellContext))
        // Spending a permanent's tap+sacrifice ability uses up its {T}, so it can't also be
        // auto-tapped for the rest of the cost. Pure sacrifice sources (Treasures) are already
        // dropped by solve(); this only bites *mixed* sources like Ancient Spring, where counting
        // both abilities would claim {U} and {W}{B} from one land.
        val excluded = excludeSources + sacrificeManaBySource.keys
        if (bonus.totalMana > 0 && paysWithBonus(
                state, playerId, cost, totalXMana, pool, bonus, excluded, spellContext, precomputedSources, xManaRestriction
            )) return true

        //  4. Life-funded mana (Treasonous Ogre's "Pay 3 life: Add {R}", Channel): repeatable, on one
        //     life budget that pain lands draw on too, so each amount of it is tried at the life it leaves.
        val lifeFunded = lifeFundedMana(state, playerId, spellContext)
        if (lifeFunded.isEmpty()) return false
        val owed = remainingCost.cmc + xRemainingToPay
        val withoutLife = unspentSourceMana(state, playerId, precomputedSources, spellContext)
        val spendable = lifeForMana(state, playerId, phyrexianLifePipsCommitted * 2)
        return lifeFundedPlans(lifeFunded, spendable, atLeast = owed - withoutLife, atMost = owed).any { plan ->
            paysWithBonus(
                state.withLifeTotal(playerId, state.lifeTotal(playerId) - plan.life), playerId, cost, totalXMana, pool,
                bonus + plan.mana, excluded, spellContext, precomputedSources = null, xManaRestriction,
            )
        }
    }

    /** Whether floating mana, [bonus] mana the player makes by hand, and [solve]'s sources pay [cost] and [totalXMana]. */
    private fun paysWithBonus(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        totalXMana: Int,
        pool: ManaPool,
        bonus: TapPermanentsBonusMana,
        excludeSources: Set<EntityId>,
        spellContext: SpellPaymentContext?,
        precomputedSources: List<ManaSource>?,
        xManaRestriction: Set<Color>,
    ): Boolean {
        // Allocate any-color bonus mana to the pool based on what the cost needs,
        // then re-check. This correctly handles color requirements.
        val augmentedPool = allocateAnyColorManaToPool(pool, bonus.anyColorMana, cost)
            .let { p ->
                // Also add specific-color bonus mana
                bonus.specificMana.entries.fold(p) { acc, (color, amount) -> acc.add(color, amount) }
            }
            .let { p ->
                // Also add colorless bonus mana
                if (bonus.colorlessMana > 0) p.addColorless(bonus.colorlessMana) else p
            }
        val augmentedResult = augmentedPool.holdingForX(totalXMana, xManaRestriction).payPartial(cost, spellContext)
        val augmentedRemaining = augmentedResult.remainingCost
        val augmentedPoolAfter = augmentedResult.newPool

        val augmentedXPaid = augmentedPoolAfter.xCoverage(totalXMana, xManaRestriction, spellContext)
        val augmentedXRemaining = totalXMana - augmentedXPaid

        if (augmentedRemaining.isEmpty() && augmentedXRemaining == 0) return true
        return solve(
            state,
            playerId,
            augmentedRemaining,
            augmentedXRemaining,
            excludeSources,
            spellContext,
            precomputedSources,
            xManaRestriction
        ) != null
    }

    /** [cost] with one monocolored hybrid turned into its generic half, for each different one it has. */
    private fun withMonoHybridAsGeneric(cost: ManaCost): List<ManaCost> =
        cost.symbols.filterIsInstance<ManaSymbol.MonocolorHybrid>().distinct().map { hybrid ->
            ManaCost(cost.symbols.toMutableList().also { it[it.indexOf(hybrid)] = ManaSymbol.Generic(hybrid.generic) })
        }

    /**
     * [cost] as automatic payment has to pay it: as printed if it can, and otherwise with as few
     * monocolored hybrids as it takes committed to their generic half, which floating mana of any
     * color can then pay.
     */
    fun settleMonoHybrids(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        xValue: Int = 0,
        excludeSources: Set<EntityId> = emptySet(),
        spellContext: SpellPaymentContext? = null,
        xManaRestriction: Set<Color> = emptySet(),
    ): ManaCost {
        fun payable(cost: ManaCost, committing: Boolean) = canPay(
            state, playerId, cost, xValue, excludeSources, spellContext, xManaRestriction = xManaRestriction,
            allowPhyrexianLife = false, monoHybridsAsGeneric = committing,
        )
        if (cost.symbols.none { it is ManaSymbol.MonocolorHybrid } || payable(cost, committing = false)) return cost
        val relaxed = withMonoHybridAsGeneric(cost).firstOrNull { payable(it, committing = true) } ?: return cost
        return settleMonoHybrids(state, playerId, relaxed, xValue, excludeSources, spellContext, xManaRestriction)
    }

    /**
     * The least mana [playerId] can owe for [cost]'s fixed part — everything but its {X}, which
     * adds nothing to [ManaCost.cmc]: one less for each Phyrexian pip their life can pay instead
     * (CR 107.4f, two life each, never more life than they have by CR 119.4). What an {X} ceiling
     * subtracts from [getAvailableManaCount], so "{X}{B/P}" offers every land to X. Only costs
     * whose payment takes Phyrexian life ([choosePhyrexianLifePayments]) may ask.
     */
    fun leastManaOwed(state: GameState, playerId: EntityId, cost: ManaCost): Int {
        val pips = cost.phyrexianSymbols.size
        if (pips == 0 || state.isLifePaymentBlocked(playerId, LifePaymentPurpose.ACTIVATE_ABILITY)) return cost.cmc
        val life = (state.lifeTotal(playerId) - reservedLife).coerceAtLeast(0)
        return cost.cmc - minOf(pips, life / 2)
    }

    /**
     * Gets the total available mana for a player (floating mana + untapped sources).
     *
     * When [spellContext] is provided, floating restricted mana whose restriction the context
     * satisfies is counted too (it is spendable on that payment). Without a context only AnySpend
     * entries qualify: those entries carry metadata but impose no spending restriction.
     */
    fun getAvailableManaCount(
        state: GameState,
        playerId: EntityId,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null,
        includeHand: Boolean = true,
    ): Int = floatingManaCount(state, playerId, spellContext) +
        unspentSourceMana(state, playerId, precomputedSources, spellContext, includeHand) +
        mostLifeFundedMana(lifeFundedMana(state, playerId, spellContext), lifeForMana(state, playerId))

    /** Floating mana, plus the restricted entries eligible for this payment. */
    private fun floatingManaCount(state: GameState, playerId: EntityId, spellContext: SpellPaymentContext?): Int {
        val pool = state.getEntity(playerId)?.get<ManaPoolComponent>() ?: return 0
        return pool.white + pool.blue + pool.black + pool.red + pool.green + pool.colorless +
            pool.restrictedMana.count { it.restriction.isEligibleForPayment(spellContext) }
    }

    /** What [getAvailableManaCount] adds for every source but the life-funded ones. */
    private fun unspentSourceMana(
        state: GameState,
        playerId: EntityId,
        precomputedSources: List<ManaSource>?,
        spellContext: SpellPaymentContext?,
        includeHand: Boolean = true,
    ): Int {

        // Add untapped mana sources (including bonus mana from auras and multi-mana sources).
        // Sacrifice-self sources (treasures) and composite tap+TapPermanents sources
        // (Springleaf Drum) are counted below via their dedicated bonus helpers, so skip
        // them here to avoid double-counting.
        val sacrificeManaBySource = sacrificeSelfManaBySource(state, playerId, spellContext)
        val sourcesForCount = if (spellContext != null && BorrowedManaAbilities.hasAny(state, playerId)) {
            // Borrowed sources (Piracy) exist only for a context-aware lookup; the cache lacks them.
            findAvailableManaSources(state, playerId, spellContext)
        } else {
            precomputedSources ?: findAvailableManaSources(state, playerId)
        }
        val autoTappableSources = sourcesForCount
            .filter { state.manaAbilitySourceAllowed(playerId, it.entityId, predicateEvaluator) }
            .filter { !it.requiresSacrifice && it.tapPermanentsSubCost == null }
        val sourceMana = autoTappableSources
            // A *mixed* source (Ancient Spring — "{T}: Add {U}" plus "{T}, Sacrifice this land:
            // Add {W}{B}") is auto-tappable and so counted here, but its sacrifice ability is also
            // counted by the extras helper below. Both abilities spend the same {T}, so the
            // permanent yields the better of the two — never their sum.
            .sumOf { source ->
                maxOf(
                    source.manaAmount + source.totalBonusMana,
                    sacrificeManaBySource[source.entityId]?.totalMana ?: 0
                )
            }

        // Add extra mana from "extras" abilities the solver doesn't pick:
        //  - TapPermanents (e.g., Birchlore Rangers)
        //  - Tap+SacrificeSelf mana abilities (e.g., Treasure tokens)
        //  - Composite Tap+TapPermanents mana abilities (e.g., Springleaf Drum)
        //  - Costs with no {T} at all, which the solver doesn't model (e.g., Ashnod's Altar)
        val autoTappableIds = autoTappableSources.map { it.entityId }.toSet()
        val sacrificeExtras = sacrificeManaBySource
            .filterKeys { it !in autoTappableIds }
            .values
            .sumOf { it.totalMana }
        val extrasMana = calculateTapPermanentsBonusMana(state, playerId).totalMana +
            sacrificeExtras +
            calculateCompositeTapPermanentsBonusMana(state, playerId).totalMana +
            calculateExplicitActivationBonusMana(state, playerId, spellContext, includeHand).totalMana

        return sourceMana + extrasMana
    }

    /**
     * Whether public information alone leaves open that [playerId] can pay [cost]: the answer
     * every player at the table could compute. Only a `false` here may skip a "pay?" question.
     *
     * [canPay] counts mana abilities that work from the hand (Simian Spirit Guide's "Exile this
     * card from your hand: Add {R}"), so a gate of the form "ask only if they can pay" shows the
     * opponent whether such a card is in hand (#3340). Here the hand is judged by its size alone:
     * any card in it could be one. With an empty hand nothing hidden is left to count, and
     * [canPay] reads only public facts.
     *
     * The gate asks whenever this is true. [canPay] then decides what the question offers: a
     * player who can't actually pay is offered only the refusal, a forced answer.
     */
    fun couldPossiblyPay(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        allowPhyrexianLife: Boolean = true,
        spellContext: SpellPaymentContext? = null,
    ): Boolean = mayHoldHiddenManaAbilities(state, playerId) ||
        canPay(state, playerId, cost, allowPhyrexianLife = allowPhyrexianLife, spellContext = spellContext)

    /** Whether a hidden zone whose mana abilities [canPay] counts (the hand) holds any card. */
    fun mayHoldHiddenManaAbilities(state: GameState, playerId: EntityId): Boolean =
        ManaPaymentWindow.OFF_BATTLEFIELD_MANA_ZONES.any { zone ->
            zone.isHidden && state.getZone(ZoneKey(playerId, zone)).isNotEmpty()
        }

    /**
     * The largest X [playerId] can pay as both the `{X}` of [cost] and that much life (Bond of
     * Agony), given [maxX], the most the mana alone reaches, and [lifeOwed] for the cast's other
     * costs. Life pays for one thing only (CR 119.4): what goes to X can no longer make mana (a
     * Mana Confluence, Channel) nor pay a Phyrexian pip, so X comes down until the rest is enough.
     */
    fun maxXAlsoPaidInLife(
        state: GameState, playerId: EntityId, maxX: Int, cost: ManaCost, lifeOwed: Int, spellContext: SpellPaymentContext? = null,
    ): Int {
        if (state.isLifePaymentBlocked(playerId, LifePaymentPurpose.CAST_SPELL)) return 0
        val life = state.lifeTotal(playerId) - lifeOwed - reservedLife
        val most = minOf(maxX, life)
        if (most <= 0) return 0
        val manaWithAllLife = getAvailableManaCount(state, playerId, spellContext = spellContext) - leastManaOwed(state, playerId, cost)
        fun manaLostTo(x: Int): Int {
            var left = life - x
            val sources = findAvailableManaSources(state.withLifeTotal(playerId, left), playerId, spellContext)
                .sortedBy { it.painAmount }
                .filter { source -> (source.painAmount <= left).also { if (it) left -= source.painAmount } }
            val after = state.withLifeTotal(playerId, left)
            return manaWithAllLife - (getAvailableManaCount(after, playerId, sources, spellContext) - leastManaOwed(after, playerId, cost))
        }
        val perX = cost.xCount.coerceAtLeast(1)
        return (most downTo 1).firstOrNull { x -> manaLostTo(x) <= perX * (maxX - x) } ?: 0
    }

    /**
     * The largest X up to [maxX] whose `{X}` the mana of [xManaRestriction] can pay ("spend only
     * black mana on X", Consume Spirit) beside the coloured pips of [cost]. [maxX] already settles
     * how much mana there is in total, and any mana pays generic, so only the pips compete with X
     * for the right colours and the generic part is left out. [otherPayment] is what convoke, delve
     * and the like can put toward X instead of mana, which the restriction says nothing about.
     */
    fun maxXUnderRestriction(
        state: GameState, playerId: EntityId, cost: ManaCost, maxX: Int, xManaRestriction: Set<Color>,
        spellContext: SpellPaymentContext? = null, precomputedSources: List<ManaSource>? = null, otherPayment: Int = 0,
    ): Int {
        if (xManaRestriction.isEmpty() || !cost.hasX) return maxX
        val pips = cost.reduceGeneric(cost.genericAmount)
        val perX = cost.xCount
        fun payable(x: Int): Boolean {
            val owed = ((x * perX - otherPayment).coerceAtLeast(0) + perX - 1) / perX
            return canPay(state, playerId, pips, owed, spellContext = spellContext,
                precomputedSources = precomputedSources, xManaRestriction = xManaRestriction)
        }
        // Whatever pays for an X pays for every smaller one.
        var low = 0
        var high = maxX
        while (low < high) {
            val x = low + (high - low + 1) / 2
            if (payable(x)) low = x else high = x - 1
        }
        return low
    }

    /** A mana ability or action paid for with life alone: each use costs [life] and adds [mana]; at most [uses] of them. */
    private data class LifeFundedMana(val life: Int, val mana: TapPermanentsBonusMana, val uses: Int)

    /** The life [playerId] can turn into mana, with [committedLife] of it already promised to the cost being paid. */
    private fun lifeForMana(state: GameState, playerId: EntityId, committedLife: Int = 0): Int =
        (state.lifeTotal(playerId) - committedLife - reservedLife).coerceAtLeast(0)

    /** Whether [playerId] has mana that only paying life makes, which auto-pay leaves to them. */
    fun hasLifeFundedMana(state: GameState, playerId: EntityId, spellContext: SpellPaymentContext? = null): Boolean =
        lifeFundedMana(state, playerId, spellContext).isNotEmpty()

    /**
     * Everything [playerId] can use now that turns life alone into mana: a permanent's "Pay 3 life:
     * Add {R}" (Treasonous Ogre), whether that permanent is tapped or not, and a life-funded player
     * action (Channel). They share one life budget ([lifeForMana]), and one that several permanents
     * offer alike is listed once. An ability with an activation restriction ("only once each turn")
     * counts as one more use. Affordability only: auto-pay never spends this life by itself.
     */
    private fun lifeFundedMana(state: GameState, playerId: EntityId, spellContext: SpellPaymentContext?): List<LifeFundedMana> {
        val found = mutableListOf<LifeFundedMana>()
        if (!state.isLifeLossLocked(playerId)) for (permission in state.playerActionPermissions) {
            if (permission.playerId != playerId || permission.action.timing != com.wingedsheep.sdk.scripting.effects.PlayerActionTiming.ManaAbility) continue
            // A payment scoped to certain sources' mana (ManaAbilitySourcesContinuation) only
            // admits this mana when what grants the action is such a source.
            if (!state.manaAbilitySourceAllowed(playerId, permission.context.sourceId ?: playerId, predicateEvaluator)) continue
            val cost = (permission.action.cost as? com.wingedsheep.sdk.scripting.costs.PayCost.Atom)?.atom as? CostAtom.PayLife ?: continue
            val effect = permission.action.effect as? AddColorlessManaEffect ?: continue
            if (effect.restriction != null || effect.riders.isNotEmpty()) continue
            val amount = (effect.amount as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount ?: continue
            val lifeCost = CostAtomAmounts.life(state, cost, playerId, predicateEvaluator)
            if (lifeCost <= 0 || amount <= 0) continue
            found += LifeFundedMana(lifeCost, TapPermanentsBonusMana(colorlessMana = amount), Int.MAX_VALUE)
        }

        // The statics and grants are looked up only once a permanent turns out to have abilities at all.
        val projected = state.projectedState
        val manaStatics by lazy(LazyThreadSafetyMode.NONE) { ManaStaticsIndex.build(state, cardRegistry, conditionEvaluator) }
        val runtimeGrants = runtimeGrantedManaAbilities(state)
        val gate = manaActivationGate(state, playerId)
        val shared = abilitiesSharedByOthers(state, playerId, cardRegistry)
        for (entityId in projected.getBattlefieldControlledBy(playerId) + shared.keys) {
            val container = state.getEntity(entityId) ?: continue
            if (container.hasHiddenText) continue
            val card = container.get<CardComponent>() ?: continue
            val sharedAbilities = shared[entityId]
            val own = if (projected.hasLostManaAbilities(entityId)) emptyList()
                else sharedAbilities ?: cardRegistry.getCard(card.cardDefinitionId)?.script?.activatedAbilities.orEmpty()
                    .withTextChangesOf(state, entityId)
            val abilities = if (sharedAbilities != null) own
                else own + getStaticGrantedManaAbilities(entityId, state, manaStatics) + runtimeGrants[entityId].orEmpty()
            for (ability in abilities) {
                if (!ability.isManaAbility || ability.activateFromZone != Zone.BATTLEFIELD || !isLifeOnly(ability.cost)) continue
                if (!gate.allows(entityId, false) || !usableDuringPayment(state, playerId, entityId, ability)) continue
                // An extra sacrifice must be selected by an explicit activation.
                if (ManaSymbolCosts.activation(state, ability.cost) !== ability.cost) continue
                val life = ManaAbilityLifeCost.total(state, entityId, ability, playerId, predicateEvaluator)
                if (life <= 0 || !state.canPayLife(playerId, life, LifePaymentPurpose.ACTIVATE_ABILITY)) continue
                val mana = manaProducedByEffect(ability.effect, spellContext)
                if (mana.totalMana <= 0) continue
                found += LifeFundedMana(life, mana, if (ability.restrictions.isEmpty()) Int.MAX_VALUE else 1)
            }
        }
        return found.groupBy { it.life to it.mana }.values.map { alike ->
            alike.first().copy(uses = alike.sumOf { it.uses.toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        }
    }

    /** Whether [cost] is paid with life and nothing else. */
    private fun isLifeOnly(cost: AbilityCost): Boolean = when (cost) {
        is AbilityCost.Atom -> cost.atom is CostAtom.PayLife
        is AbilityCost.Composite -> cost.costs.isNotEmpty() && cost.costs.all(::isLifeOnly)
        else -> false
    }

    /** The mana [life] buys from [sources], the best rate first. Never more than it can make. */
    private fun mostLifeFundedMana(sources: List<LifeFundedMana>, life: Int): Int {
        var left = life
        var total = 0L
        for (source in sources.sortedByDescending { it.mana.totalMana.toDouble() / it.life }) {
            val uses = minOf(source.uses, left / source.life)
            left -= uses * source.life
            total += uses.toLong() * source.mana.totalMana
        }
        return total.coerceAtMost(Int.MAX_VALUE / 2L).toInt()
    }

    /**
     * The ways to use [sources] that [life] allows and that add at least [atLeast] mana, without a use
     * past the one that reaches [atMost]: more mana than is owed can't help.
     */
    private fun lifeFundedPlans(sources: List<LifeFundedMana>, life: Int, atLeast: Int, atMost: Int): Sequence<LifeFundedMana> {
        fun extend(index: Int, plan: LifeFundedMana): Sequence<LifeFundedMana> = sequence {
            if (index == sources.size) {
                if (plan.life > 0 && plan.mana.totalMana >= atLeast) yield(plan)
                return@sequence
            }
            val source = sources[index]
            var next = plan
            var used = 0
            while (true) {
                yieldAll(extend(index + 1, next))
                if (used == source.uses || next.mana.totalMana >= atMost || next.life + source.life > life) break
                next = LifeFundedMana(next.life + source.life, next.mana + source.mana, 1)
                used++
            }
        }
        return extend(0, LifeFundedMana(0, TapPermanentsBonusMana(), 1))
    }

    /** Bonus mana, by what it can pay for, that the player makes by activating something themselves. */
    internal data class TapPermanentsBonusMana(
        val anyColorMana: Int = 0,
        val specificMana: Map<Color, Int> = emptyMap(),
        val colorlessMana: Int = 0
    ) {
        val totalMana: Int get() = anyColorMana + specificMana.values.sum() + colorlessMana

        operator fun plus(other: TapPermanentsBonusMana): TapPermanentsBonusMana {
            val mergedSpecific = buildMap {
                putAll(specificMana)
                for ((color, amount) in other.specificMana) {
                    merge(color, amount, Int::plus)
                }
            }
            return TapPermanentsBonusMana(
                anyColorMana = anyColorMana + other.anyColorMana,
                specificMana = mergedSpecific,
                colorlessMana = colorlessMana + other.colorlessMana
            )
        }
    }

    /**
     * Calculates extra mana available from TapPermanents mana abilities (e.g., Birchlore Rangers).
     *
     * These abilities tap other permanents (not the source itself) to produce mana.
     * Only counts activations using permanents that are NOT already regular mana sources,
     * so this represents genuinely "extra" mana that the solver doesn't know about.
     */
    internal fun calculateTapPermanentsBonusMana(
        state: GameState,
        playerId: EntityId
    ): TapPermanentsBonusMana {
        val projected = state.projectedState
        val battlefieldCards = projected.getBattlefieldControlledBy(playerId)
        val regularSourceIds = findAvailableManaSources(state, playerId).map { it.entityId }.toSet()

        var anyColorTotal = 0
        val specificColorTotal = mutableMapOf<Color, Int>()
        var colorlessTotal = 0

        // Track which non-source permanents have already been "consumed" by a TapPermanents activation
        val consumedIds = mutableSetOf<EntityId>()

        val gate = manaActivationGate(state, playerId)
        for (entityId in battlefieldCards) {
            val container = state.getEntity(entityId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            if (!gate.allows(entityId)) continue

            // Skip own abilities that have been stripped by a continuous effect (Humility, Noggle the Mind, etc.)
            if (projected.hasLostManaAbilities(entityId)) continue

            for (ability in cardDef.script.activatedAbilities.withTextChangesOf(state, entityId)) {
                if (!ability.isManaAbility || ability.activateFromZone != Zone.BATTLEFIELD) continue
                val tapCost = (ability.cost as? AbilityCost.Atom)?.atom as? CostAtom.TapPermanents ?: continue
                // An untap cost produces no tapped-permanent mana; it stays an explicit activation.
                if (tapCost.untaps) continue

                // Find untapped permanents matching the filter that are NOT regular mana sources
                // and haven't been consumed by another TapPermanents activation.
                // Note: TapPermanents doesn't use the {T} symbol, so summoning sickness doesn't apply.
                val context = PredicateContext(controllerId = playerId)
                val matchingNonSources = battlefieldCards.filter { targetId ->
                    targetId !in regularSourceIds &&
                    targetId !in consumedIds &&
                    state.canTapForCost(targetId) &&
                    predicateEvaluator.matches(state, projected, targetId, tapCost.filter, context)
                }

                val activationCount = matchingNonSources.size / tapCost.count
                if (activationCount == 0) continue

                // Mark consumed permanents
                val toConsume = matchingNonSources.take(activationCount * tapCost.count)
                consumedIds.addAll(toConsume)

                // Accumulate mana production
                when (val effect = ability.effect) {
                    is AddManaOfChoiceEffect -> if (effect.colorSet is ManaColorSet.AnyColor) {
                        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
                        anyColorTotal += activationCount * amount
                    }
                    is AddManaEffect -> {
                        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
                        specificColorTotal[effect.color] =
                            (specificColorTotal[effect.color] ?: 0) + activationCount * amount
                    }
                    is AddColorlessManaEffect -> {
                        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
                        colorlessTotal += activationCount * amount
                    }
                    else -> {}
                }
            }
        }

        return TapPermanentsBonusMana(anyColorTotal, specificColorTotal, colorlessTotal)
    }

    /**
     * Whether [ability] of [entityId] can be activated while a cost is being paid. Its own
     * activation restrictions must hold, and it must not be limited to sorcery timing: mana is paid
     * with the spell or ability already on the stack (CR 601.2a, 601.2g; CR 602.2b for abilities),
     * so "Activate only as a sorcery" (CR 602.5d — Grinning Ignus) can never be met mid-payment.
     * Such a mana ability is activated at priority beforehand, through `ManaAbilityEnumerator`.
     */
    private fun usableDuringPayment(state: GameState, playerId: EntityId, entityId: EntityId, ability: ActivatedAbility): Boolean =
        !ability.requiresPriority && ability.timing != TimingRule.SorcerySpeed &&
            legality.activationRestrictionsMet(state, playerId, entityId, ability)

    /**
     * Calculates extra mana available from mana abilities that can only be produced by activating
     * them explicitly, because [findAvailableManaSources] does not model their cost shape at all.
     *
     * That function accepts exactly two shapes — a bare `{T}`, and a composite containing `{T}`
     * whose other parts are all pay-life/mana — and drops everything else on the floor
     * (`else -> false // Skip non-tap mana abilities`); life alone is [lifeFundedMana]'s. So Ashnod's Altar ("Sacrifice a
     * creature: Add {C}{C}"), a `{T}`-plus-discard ability, or anything with a Forage sub-cost is
     * invisible to the solver, and therefore to `canPay`. That mattered because ward, "counter
     * unless you pay", and "you may pay {N}" all gate the *prompt itself* on `canPay`: a player
     * whose only mana source was one of these had their spell countered without ever being asked.
     *
     * Like the other three extras helpers, this only feeds affordability. `solve()` still won't
     * auto-tap these sources — paying a sacrifice or discard sub-cost silently is not something
     * auto-pay may do — so the player activates the ability themselves, either at priority or
     * inside the payment window that
     * [com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow] opens (CR 605.3a).
     *
     * Deliberately conservative: an ability is counted only when every non-mana part of its cost is
     * verifiably payable right now. Anything whose payability can't be established here (a Craft or
     * Blight cost, an `{X}`-shaped one) is skipped rather than assumed affordable.
     */
    internal fun calculateExplicitActivationBonusMana(
        state: GameState,
        playerId: EntityId,
        spellContext: SpellPaymentContext? = null,
        includeHand: Boolean = true,
    ): TapPermanentsBonusMana {
        val projected = state.projectedState
        val manaStatics = ManaStaticsIndex.build(state, cardRegistry, conditionEvaluator)
        val runtimeGrants = runtimeGrantedManaAbilities(state)
        var total = TapPermanentsBonusMana()
        val landsCounted = mutableSetOf<EntityId>()

        val gate = manaActivationGate(state, playerId)
        // "Any player may activate this ability" on another player's permanent (Mana Cache) pays too.
        val shared = abilitiesSharedByOthers(state, playerId, cardRegistry)
        for (entityId in projected.getBattlefieldControlledBy(playerId) + shared.keys) {
            val container = state.getEntity(entityId) ?: continue
            // Face-down permanents have no abilities (CR 708.2).
            if (container.hasHiddenText) continue
            val card = container.get<CardComponent>() ?: continue

            val sharedAbilities = shared[entityId]
            val ownAbilities = if (projected.hasLostManaAbilities(entityId)) emptyList()
                else sharedAbilities ?: cardRegistry.getCard(card.cardDefinitionId)?.script?.activatedAbilities.orEmpty()
                    .withTextChangesOf(state, entityId)
            val abilities = if (sharedAbilities != null) ownAbilities
                else ownAbilities + getStaticGrantedManaAbilities(entityId, state, manaStatics) +
                    runtimeGrants[entityId].orEmpty()

            for (ability in abilities) {
                if (!ability.isManaAbility || ability.activateFromZone != Zone.BATTLEFIELD) continue
                val cost = ability.cost
                if (!gate.allows(entityId, cost.hasTapCost())) continue
                if (manaAbilityIsAlreadyCounted(cost)) continue
                // A mana sub-cost would recurse straight back into canPay, and its net production
                // is ambiguous anyway — the same call the tap+SacrificeSelf helper makes.
                if (costHasManaSubCost(cost)) continue
                if (!usableDuringPayment(state, playerId, entityId, ability)) continue
                if (!nonManaAbilityCostIsPayable(state, playerId, entityId, cost)) continue

                total += manaProducedByEffect(ability.effect, spellContext)
                total += manaFromSacrificedLands(state, playerId, ability, landsCounted)
            }
        }

        // Mana abilities that function from the hand or graveyard (CR 113.6m; still mana abilities,
        // CR 605.1a — Simian Spirit Guide's "Exile this card from your hand: Add {R}"). Never
        // auto-paid: the cost spends a card, so the player activates it themselves, at priority or
        // inside the payment window.
        for (zone in ManaPaymentWindow.OFF_BATTLEFIELD_MANA_ZONES) for (entityId in state.getZone(ZoneKey(playerId, zone))) {
            if (!includeHand && zone == Zone.HAND) continue
            if (state.projectedState.hasLostAbilitiesInGraveyard(entityId)) continue
            val card = state.getEntity(entityId)?.get<CardComponent>() ?: continue
            val abilities = cardRegistry.getCard(card.cardDefinitionId)?.script?.activatedAbilities ?: continue
            for (ability in abilities) {
                if (!ability.isManaAbility || ability.activateFromZone != zone) continue
                val cost = ability.cost
                if (!gate.allows(entityId, cost.hasTapCost())) continue
                if (costHasManaSubCost(cost)) continue
                if (!usableDuringPayment(state, playerId, entityId, ability)) continue
                if (!nonManaAbilityCostIsPayable(state, playerId, entityId, cost)) continue
                total += manaProducedByEffect(ability.effect, spellContext)
            }
        }

        return total
    }

    /**
     * What "Sacrifice a land: Add one mana of any type the sacrificed land could produce" (Squandered
     * Resources) adds when used on every land [playerId] may still sacrifice: a tapped land pays for
     * it as well as an untapped one. [counted] keeps a second such permanent from spending the same
     * land twice. A land with several colors counts as the first of them, so the total is never
     * overstated.
     */
    private fun manaFromSacrificedLands(
        state: GameState,
        playerId: EntityId,
        ability: ActivatedAbility,
        counted: MutableSet<EntityId>
    ): TapPermanentsBonusMana {
        val none = TapPermanentsBonusMana()
        val effect = ability.effect as? AddManaOfChoiceEffect ?: return none
        val colorSet = effect.colorSet as? ManaColorSet.SacrificedLand ?: return none
        val sacrifice = (ability.cost as? AbilityCost.Atom)?.atom as? CostAtom.Sacrifice ?: return none
        if (sacrifice.count != 1) return none
        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        return projected.getBattlefieldControlledBy(playerId).fold(none) { total, land ->
            if (land in counted || !predicateEvaluator.matches(state, projected, land, sacrifice.filter, context) ||
                !com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, land)
            ) return@fold total
            val color = LandManaColorInspector
                .colorsLandCouldProduce(state, projected, land, cardRegistry, predicateEvaluator).firstOrNull()
            val produced = when {
                color != null -> TapPermanentsBonusMana(specificMana = mapOf(color to amount))
                colorSet.includeColorless && LandManaColorInspector
                    .landCouldProduceColorless(state, projected, land, cardRegistry, predicateEvaluator) ->
                    TapPermanentsBonusMana(colorlessMana = amount)
                else -> return@fold total
            }
            counted += land
            total + produced
        }
    }

    /**
     * Whether a mana ability with this cost is already reflected in the mana the affordability
     * path counts — either modelled by [findAvailableManaSources] or picked up by one of the other
     * extras helpers. Counting it again in [calculateExplicitActivationBonusMana] would inflate
     * `canPay` and `getAvailableManaCount`.
     *
     * Mirrors the accept conditions of `abilityCanBeUsed` inside [findAvailableManaSources] and the
     * cost shapes matched by [calculateTapPermanentsBonusMana], [sacrificeSelfManaBySource]
     * and [calculateCompositeTapPermanentsBonusMana]. `ManaSolverExtrasNoDoubleCountTest` pins the
     * two together: it asserts the available-mana count for a Treasure / Birchlore / Springleaf
     * board is unchanged by this helper.
     */
    private fun manaAbilityIsAlreadyCounted(cost: AbilityCost): Boolean = when (cost) {
        // Modelled by findAvailableManaSources.
        is AbilityCost.Tap -> true
        is AbilityCost.Atom -> when (cost.atom) {
            is CostAtom.PayLife -> true                 // lifeFundedMana
            is CostAtom.TapPermanents -> true           // calculateTapPermanentsBonusMana
            else -> false
        }
        is AbilityCost.Composite -> {
            if (cost.costs.none { it is AbilityCost.Tap }) isLifeOnly(cost)
            else if (cost.costs.any { it is AbilityCost.SacrificeSelf }) true               // sac-self helper
            else if (cost.costs.any { (it as? AbilityCost.Atom)?.atom is CostAtom.TapPermanents }) true // composite helper
            else cost.costs.all { sub ->
                sub is AbilityCost.Tap ||
                    ((sub as? AbilityCost.Atom)?.atom.let { it is CostAtom.PayLife || it is CostAtom.Mana })
            }
        }
        else -> false
    }

    /**
     * How many colored pips [playerId]'s hand and graveyard mana abilities can fix: each ability
     * whose cost is a generic `{N}` plus non-mana parts payable now, and whose effect adds exactly N
     * mana of any color (Jack-o'-Lantern's "{1}, Exile this card from your graveyard: Add one mana of
     * any color."), contributes N. Never auto-paid — the player activates it in the payment window.
     */
    private fun offBattlefieldColorFixers(state: GameState, playerId: EntityId, spellContext: SpellPaymentContext?): Int {
        var fixers = 0
        for (zone in ManaPaymentWindow.OFF_BATTLEFIELD_MANA_ZONES) for (entityId in state.getZone(ZoneKey(playerId, zone))) {
            if (state.projectedState.hasLostAbilitiesInGraveyard(entityId)) continue
            val card = state.getEntity(entityId)?.get<CardComponent>() ?: continue
            val abilities = cardRegistry.getCard(card.cardDefinitionId)?.script?.activatedAbilities ?: continue
            for (ability in abilities) {
                if (!ability.isManaAbility || ability.activateFromZone != zone) continue
                val parts = (ability.cost as? AbilityCost.Composite)?.costs ?: continue
                val manaParts = parts.mapNotNull { ((it as? AbilityCost.Atom)?.atom as? CostAtom.Mana)?.cost }
                val generic = manaParts.singleOrNull()?.takeIf { it.symbols.all { s -> s is ManaSymbol.Generic } }
                    ?.genericAmount ?: continue
                val produced = manaProducedByEffect(ability.effect, spellContext)
                if (generic == 0 || produced.anyColorMana != generic || produced.totalMana != generic) continue
                if (!usableDuringPayment(state, playerId, entityId, ability)) continue
                val nonMana = parts.filterNot { (it as? AbilityCost.Atom)?.atom is CostAtom.Mana }
                if (!nonMana.all { nonManaAbilityCostIsPayable(state, playerId, entityId, it) }) continue
                fixers += generic
            }
        }
        return fixers
    }

    /** Whether any part of [cost] is a mana payment. */
    private fun costHasManaSubCost(cost: AbilityCost): Boolean = when (cost) {
        is AbilityCost.Atom -> cost.atom is CostAtom.Mana
        is AbilityCost.Composite -> cost.costs.any { costHasManaSubCost(it) }
        else -> false
    }

    /**
     * Whether every non-mana part of [cost] can be paid right now by [playerId] activating the
     * ability on [sourceId]. Unrecognised cost shapes report false — see the conservatism note on
     * [calculateExplicitActivationBonusMana].
     */
    private fun nonManaAbilityCostIsPayable(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId,
        cost: AbilityCost
    ): Boolean = when (cost) {
        is AbilityCost.Free -> true
        is AbilityCost.Tap -> canTapForCost(state, sourceId)
        // The source itself pays these, and it is on the battlefield by construction — a sacrifice
        // only while no cost-scoped prohibition protects it.
        is AbilityCost.SacrificeSelf -> com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, sourceId)
        is AbilityCost.ExileSelf,
        is AbilityCost.ReturnSelfToHand, is AbilityCost.PutSelfIntoLibrary, is AbilityCost.DiscardSelf,
        is AbilityCost.RevealSelf -> true
        // Discarding an empty hand is a legal payment of "discard your hand".
        is AbilityCost.DiscardHand -> true
        is AbilityCost.SacrificeChosenCreatureType -> {
            val chosenType = state.getEntity(sourceId)?.chosenCreatureType()
            chosenType != null && controlsSacrificeable(
                state, playerId, GameObjectFilter.Creature.withSubtype(chosenType), null, 1
            )
        }
        is AbilityCost.TapAttachedCreature -> {
            val attachedTo = state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId
            attachedTo != null && state.canTapForCost(attachedTo)
        }
        // CR 701.59a — forage: exile three cards from your graveyard, or sacrifice a Food. The one
        // forage resolver also drops a Food no cost may sacrifice.
        is AbilityCost.Forage -> com.wingedsheep.engine.handlers.costs.ForageCostResolver.canPay(state, playerId)
        is AbilityCost.Atom -> CostPaymentService.canAfford(
            state = state,
            payerId = playerId,
            cost = PayCost.Atom(cost.atom),
            sourceId = sourceId,
            // The source pays its own cost unless the atom's own `excludeSelf` says otherwise
            // (CR 601.2h); canAfford reads that flag itself.
            manaSolver = this,
            predicateEvaluator = predicateEvaluator,
            purpose = LifePaymentPurpose.ACTIVATE_MANA_ABILITY
        )
        is AbilityCost.Composite -> cost.costs.all {
            nonManaAbilityCostIsPayable(state, playerId, sourceId, it)
        }
        else -> false
    }

    /** Whether [entityId] can pay a `{T}` cost: untapped, and not a summoning-sick creature. */
    private fun canTapForCost(state: GameState, entityId: EntityId): Boolean {
        val container = state.getEntity(entityId) ?: return false
        if (!state.canTapForCost(entityId, container)) return false
        val projected = state.projectedState
        // Summoning sickness bites any creature (CR 302.6) — including a land that is also a
        // creature (Dryad Arbor). A land that isn't also a creature never satisfies isCreature,
        // so this is a no-op for every ordinary land's mana ability.
        if (projected.isCreature(entityId)) {
            if (SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)) return false
        }
        return true
    }

    /** Whether [playerId] controls at least [count] permanents matching [filter] that a cost may sacrifice. */
    private fun controlsSacrificeable(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        excludeId: EntityId?,
        count: Int
    ): Boolean {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        return projected.getBattlefieldControlledBy(playerId).count { id ->
            id != excludeId && com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, id) &&
                predicateEvaluator.matches(state, projected, id, filter, context)
        } >= count
    }

    /**
     * Calculates extra mana available from tap+SacrificeSelf mana abilities (e.g. Treasure tokens,
     * "{T}, Sacrifice this artifact: Add one mana of any color").
     *
     * The auto-tap solver refuses to pick these sources because the SacrificeSelf sub-cost can't
     * be silently paid by the auto-pay flow — the player has to activate the ability directly so
     * the sacrifice is explicit. But the spell is still *affordable* when the player has these
     * permanents available, so `canPay` and `getAvailableManaCount` must count their production.
     *
     * Reported per permanent because both callers also count a permanent's *sacrifice-free* mana
     * ability, and the two share one {T}: a mixed source (Ancient Spring — "{T}: Add {U}" plus
     * "{T}, Sacrifice this land: Add {W}{B}") produces one or the other, never the sum.
     */
    internal fun sacrificeSelfManaBySource(
        state: GameState,
        playerId: EntityId,
        spellContext: SpellPaymentContext? = null
    ): Map<EntityId, TapPermanentsBonusMana> {
        val projected = state.projectedState
        val battlefieldCards = projected.getBattlefieldControlledBy(playerId)

        val bySource = mutableMapOf<EntityId, TapPermanentsBonusMana>()
        val runtimeGrants = runtimeGrantedManaAbilities(state)

        val gate = manaActivationGate(state, playerId)
        for (entityId in battlefieldCards) {
            val container = state.getEntity(entityId) ?: continue

            // Already tapped → can't pay the {T} sub-cost.
            if (!state.canTapForCost(entityId, container)) continue
            if (!gate.allows(entityId, hasTapSymbol = true)) continue

            val card = container.get<CardComponent>() ?: continue
            // Own abilities stripped by Humility / similar — skip the printed mana ability; an
            // ability a resolved effect granted still counts.
            val printed = if (projected.hasLostManaAbilities(entityId)) emptyList()
                else cardRegistry.getCard(card.cardDefinitionId)?.script?.activatedAbilities.orEmpty()
                    .withTextChangesOf(state, entityId)
            val abilities = printed + runtimeGrants[entityId].orEmpty()
            if (abilities.isEmpty()) continue

            // Summoning sickness applies to non-land creatures (CR 302.6) — they can't tap unless
            // they have haste or an "activate as though hasty" grant.
            val isCreature = projected.isCreature(entityId)
            if (isCreature &&
                SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
            ) continue

            for (ability in abilities) {
                if (!ability.isManaAbility || ability.activateFromZone != Zone.BATTLEFIELD) continue
                val composite = ability.cost as? AbilityCost.Composite ?: continue
                val hasTap = composite.costs.any { it is AbilityCost.Tap }
                val hasSacSelf = composite.costs.any { it is AbilityCost.SacrificeSelf }
                if (!hasTap || !hasSacSelf) continue
                if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, entityId)) continue

                // Skip abilities that bundle a mana sub-cost — the player can still afford them
                // when the pool has mana, but counting their net production here would
                // double-count and complicate color resolution. Treasure / Food (mana) / etc.
                // have a flat tap+sac shape; we cover the canonical case.
                if (composite.costs.any { it.manaCostOrNull != null }) continue

                // Honor activation restrictions (e.g. "only during your turn").
                if (!usableDuringPayment(state, playerId, entityId, ability)) continue

                // Recurse into the effect so multi-mana sacrifice abilities expressed as a
                // CompositeEffect (e.g. Irrigation Ditch's "{T}, Sacrifice: Add {G}{U}",
                // `AddMana(GREEN) then AddMana(BLUE)`) are counted in full
                // rather than dropping to the unhandled `else` branch and contributing zero.
                val x = ability.xDefinedAs?.let {
                    predicateEvaluator.amounts.evaluate(state, it, EffectContext(sourceId = entityId, controllerId = playerId))
                }?.coerceAtLeast(0)
                val produced = manaProducedByEffect(ability.effect, spellContext, x)
                bySource[entityId] = (bySource[entityId] ?: TapPermanentsBonusMana()) + produced
            }
        }

        return bySource
    }

    /**
     * Mana produced by a single mana-ability effect, recursing into [CompositeEffect].
     *
     * Used by the "bonus mana" affordability helpers (e.g. [sacrificeSelfManaBySource])
     * so an ability that adds several mana via `AddMana(...) then AddMana(...)`
     * is counted in full. Without the recursion such an effect falls into the `else` branch and
     * contributes nothing, so a spell payable only by that ability is wrongly reported
     * unaffordable (Irrigation Ditch's {G}{U} → casting Nomadic Elf, {1}{G}).
     *
     * Mana that can't be spent on [spellContext]'s payment counts for nothing: Food Chain's
     * creature-only mana doesn't make a sorcery affordable.
     */
    private fun manaProducedByEffect(
        effect: Effect,
        spellContext: SpellPaymentContext?,
        definedX: Int? = null
    ): TapPermanentsBonusMana {
        fun amount(produced: DynamicAmount, restriction: ManaRestriction?): Int =
            if (restriction?.isEligibleForPayment(spellContext) == false) 0 else producedAmount(produced, definedX)
        return when (effect) {
            is AddManaOfChoiceEffect ->
                if (effect.colorSet is ManaColorSet.AnyColor) {
                    TapPermanentsBonusMana(anyColorMana = amount(effect.amount, effect.restriction))
                } else {
                    TapPermanentsBonusMana()
                }
            is AddManaEffect ->
                TapPermanentsBonusMana(specificMana = mapOf(effect.color to amount(effect.amount, effect.restriction)))
            is AddColorlessManaEffect ->
                TapPermanentsBonusMana(colorlessMana = amount(effect.amount, effect.restriction))
            is CompositeEffect ->
                effect.effects.fold(TapPermanentsBonusMana()) { acc, sub -> acc + manaProducedByEffect(sub, spellContext, definedX) }
            else -> TapPermanentsBonusMana()
        }
    }

    /** [definedX] is what the ability's own text defines X as (Lotus Blossom's petal counters). */
    private fun producedAmount(amount: DynamicAmount, definedX: Int?): Int = when (amount) {
        is DynamicAmount.Fixed -> amount.amount
        is DynamicAmount.XValue -> definedX ?: 1
        else -> 1
    }

    /**
     * Whether enough untapped permanents matching [subCost] exist on the battlefield to
     * pay the secondary tap of a composite Tap+TapPermanents mana ability (Springleaf Drum).
     *
     * The source's own entity is always excluded — even when [TapPermanentsSubCost.excludeSelf]
     * is false, the source is tapped by the {T} sub-cost and so can't also satisfy the
     * "tap another permanent" half. The filter is matched via the projected state so
     * type-changing effects (Mistform Elemental, etc.) are honored.
     */
    private fun hasEnoughTapTargets(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId,
        subCost: TapPermanentsSubCost
    ): Boolean {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        val matches = projected.getBattlefieldControlledBy(playerId).count { targetId ->
            targetId != sourceId &&
                state.canTapForCost(targetId) &&
                predicateEvaluator.matches(state, projected, targetId, subCost.filter, context)
        }
        return matches >= subCost.count
    }

    /**
     * Bonus mana available from composite Tap+TapPermanents mana abilities (Springleaf Drum:
     * "{T}, Tap an untapped creature you control: Add one mana of any color").
     *
     * `solve()` refuses to auto-tap these sources because the secondary tap requires player
     * input, but `canPay` and `getAvailableManaCount` must still count their production so
     * a ward (or other "counter unless pays") doesn't short-circuit to countered when the
     * player would actually be able to pay manually.
     *
     * Each Springleaf-like source contributes one activation, sharing a single pool of
     * untapped non-source creatures across all such activations to avoid double-counting.
     */
    internal fun calculateCompositeTapPermanentsBonusMana(
        state: GameState,
        playerId: EntityId
    ): TapPermanentsBonusMana {
        val projected = state.projectedState
        val battlefieldCards = projected.getBattlefieldControlledBy(playerId)

        var anyColorTotal = 0
        val specificColorTotal = mutableMapOf<Color, Int>()
        var colorlessTotal = 0

        val consumedIds = mutableSetOf<EntityId>()

        val gate = manaActivationGate(state, playerId)
        for (entityId in battlefieldCards) {
            val container = state.getEntity(entityId) ?: continue
            if (!state.canTapForCost(entityId, container)) continue
            if (!gate.allows(entityId, hasTapSymbol = true)) continue
            val card = container.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            if (projected.hasLostManaAbilities(entityId)) continue

            val isCreature = projected.isCreature(entityId)
            if (isCreature &&
                SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
            ) continue

            for (ability in cardDef.script.activatedAbilities.withTextChangesOf(state, entityId)) {
                if (!ability.isManaAbility || ability.activateFromZone != Zone.BATTLEFIELD) continue
                val composite = ability.cost as? AbilityCost.Composite ?: continue
                val hasTap = composite.costs.any { it is AbilityCost.Tap }
                val tapPermanentsCost = composite.costs
                    .firstNotNullOfOrNull { (it as? AbilityCost.Atom)?.atom as? CostAtom.TapPermanents }
                if (!hasTap || tapPermanentsCost == null || tapPermanentsCost.untaps) continue
                // Skip composites that also bundle SacrificeSelf or a mana sub-cost — those are
                // handled by other helpers (sacrificeSelfManaBySource) and would
                // double-count or complicate color resolution here.
                if (composite.costs.any { it is AbilityCost.SacrificeSelf || it.manaCostOrNull != null }) continue

                if (!usableDuringPayment(state, playerId, entityId, ability)) continue

                val context = PredicateContext(controllerId = playerId)
                val matchingTapTargets = battlefieldCards.filter { targetId ->
                    targetId != entityId &&
                        targetId !in consumedIds &&
                        state.canTapForCost(targetId) &&
                        predicateEvaluator.matches(state, projected, targetId, tapPermanentsCost.filter, context)
                }
                if (matchingTapTargets.size < tapPermanentsCost.count) continue

                consumedIds.addAll(matchingTapTargets.take(tapPermanentsCost.count))

                when (val effect = ability.effect) {
                    is AddManaOfChoiceEffect -> if (effect.colorSet is ManaColorSet.AnyColor) {
                        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
                        anyColorTotal += amount
                    }
                    is AddManaEffect -> {
                        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
                        specificColorTotal[effect.color] =
                            (specificColorTotal[effect.color] ?: 0) + amount
                    }
                    is AddColorlessManaEffect -> {
                        val amount = (effect.amount as? DynamicAmount.Fixed)?.amount ?: 1
                        colorlessTotal += amount
                    }
                    else -> {}
                }
                // Each source contributes one activation per canPay query — multiple
                // mana abilities on the same Springleaf-like permanent are uncommon and
                // would share the {T} cost anyway.
                break
            }
        }

        return TapPermanentsBonusMana(anyColorTotal, specificColorTotal, colorlessTotal)
    }

    /**
     * Allocates any-color bonus mana to the pool based on what the cost needs.
     * Adds mana to colors where there's a deficit relative to the cost's colored requirements,
     * then adds the rest as colorless (usable for generic costs).
     */
    private fun allocateAnyColorManaToPool(pool: ManaPool, anyColorCount: Int, cost: ManaCost): ManaPool {
        if (anyColorCount == 0) return pool

        // Determine colored mana needed from the cost
        val colorNeeds = mutableMapOf<Color, Int>()
        for (symbol in cost.symbols) {
            when (symbol) {
                is ManaSymbol.Colored -> colorNeeds[symbol.color] = (colorNeeds[symbol.color] ?: 0) + 1
                is ManaSymbol.Phyrexian -> colorNeeds[symbol.color] = (colorNeeds[symbol.color] ?: 0) + 1
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> {
                    // For hybrid, add to both colors (overestimates but correct for affordability)
                    colorNeeds[symbol.color1] = (colorNeeds[symbol.color1] ?: 0) + 1
                    colorNeeds[symbol.color2] = (colorNeeds[symbol.color2] ?: 0) + 1
                }
                is ManaSymbol.MonocolorHybrid ->
                    colorNeeds[symbol.color] = (colorNeeds[symbol.color] ?: 0) + 1
                else -> {}
            }
        }

        var result = pool
        var remaining = anyColorCount

        // Allocate to colors where pool is deficient, starting with the biggest deficit
        for ((color, needed) in colorNeeds.entries.sortedByDescending { it.value }) {
            val poolHas = result.get(color)
            val deficit = needed - poolHas
            if (deficit > 0) {
                val toAdd = minOf(remaining, deficit)
                result = result.add(color, toAdd)
                remaining -= toAdd
                if (remaining == 0) break
            }
        }

        // Remaining any-color mana goes to colorless (usable for generic costs)
        if (remaining > 0) {
            result = result.addColorless(remaining)
        }

        return result
    }
}

/**
 * [amount] units of [source]'s tap bonus as bonus-pool entries, the snow share
 * ([ManaSource.bonusManaSnowPerTap]) first and flagged [BonusManaEntry.snow]. Fertile Ground's
 * any-color bonus has no fixed color; white is only the fallback for a portion left unspent.
 */
private fun auraBonusEntries(source: ManaSource, amount: Int): List<BonusManaEntry> {
    val snow = minOf(amount, source.bonusManaSnowPerTap)
    fun entry(units: Int, isSnow: Boolean) = BonusManaEntry(
        color = source.bonusManaColor ?: Color.WHITE,
        amount = units,
        restriction = null,
        anyColor = source.bonusManaIsAnyColor,
        // Genuinely-extra mana, not in `manaProduced` — count it when spent.
        countsTowardSpent = true,
        sourceId = source.entityId,
        snow = isSnow,
        ofSource = false,
    )
    return listOfNotNull(entry(snow, true).takeIf { snow > 0 }, entry(amount - snow, false).takeIf { amount > snow })
}

/** The mana a snow source taps for when it pays a colored pip "as though it were mana of any color". */
private data class PlannedSnowMana(val color: Color?)
