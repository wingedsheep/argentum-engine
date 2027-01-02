package com.wingedsheep.engine.view

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.core.GameAction
import kotlinx.serialization.Serializable

/** "C" is actual colorless mana, including when spent as though it were a color. */
internal fun Map<Color?, Set<Color?>>.paymentColorSymbols(): Map<String, List<String>> =
    mapKeys { it.key?.symbol?.toString() ?: "C" }
        .mapValues { (_, colors) -> colors.map { it?.symbol?.toString() ?: "C" } }

@Serializable
data class ManaSourceInfo(
    val entityId: EntityId,
    val name: String,
    val imageUri: String? = null,
    val producesColors: List<String> = emptyList(),
    val producesColorless: Boolean = false,
    val manaAmount: Int = 1,
    /** Mana the tap adds on top of [manaAmount] (Wild Growth) — for judging what the sources can pay in total. */
    val bonusMana: Int = 0
)

@Serializable
data class LegalActionTargetInfo(
    val index: Int,
    val description: String,
    val minTargets: Int,
    val maxTargets: Int,
    val validTargets: List<EntityId>,
    /** Server-computed choices keyed by the comma-joined earlier target IDs, in slot order. */
    val selectionGroups: List<List<EntityId>>? = null,
    val exclusiveGroups: List<List<EntityId>>? = null,
    /** Each valid target's claimable categories; picks must each claim a different one ("of each color"). */
    val distinctCategories: Map<EntityId, List<String>>? = null,
    /** At least one of these across all filled slots with a requirement, if any are filled. */
    val requiredTargets: List<EntityId>? = null,
    val validTargetsByPrefix: Map<String, List<EntityId>>? = null,
    val targetZone: String? = null,
    /**
     * True when this target requirement filters by "mana value X or less"
     * (`manaValueAtMostX()`). The client must re-filter [validTargets]
     * by the chosen X after X selection — the engine builds [validTargets]
     * permissively because X is unbound at legal-action enumeration time.
     */
    val xConstrainsManaValue: Boolean = false,
    /**
     * True when this target requirement filters by "mana value X" *exactly*
     * (`manaValueEqualsX()`). The equality sibling of [xConstrainsManaValue]: the client
     * narrows [validTargets] to cards whose mana value equals the chosen X after X selection
     * (Likeness Looter, Rydia, Summoner of Mist).
     */
    val xConstrainsManaValueExactly: Boolean = false,
    /**
     * True when this target requirement filters by "power X" (`CompareNumericProperty(POWER, EQ, XValue)`).
     * The client must re-filter [validTargets] to creatures whose power equals the chosen X
     * after X selection (Ent-Draught Basin) — the engine builds [validTargets] permissively
     * because X is unbound at legal-action enumeration time.
     */
    val xConstrainsPower: Boolean = false,
    /** Keep only creatures with projected power at most the announced X. */
    val xConstrainsPowerAtMost: Boolean = false,
    /**
     * True when this requirement's max-count is dynamically driven by the chosen X
     * (`TargetRequirement.dynamicMaxCount == DynamicAmount.XValue`). The client must
     * cap selectable targets at the chosen X after the cast-time `xSelection` phase.
     */
    val xConstrainsCount: Boolean = false,
    /**
     * True when that X-driven count is exact — "X target creatures" (`TargetRequirement.dynamicMinCount`
     * is XValue too). The client must require exactly the chosen X selections, not merely cap them.
     */
    val xConstrainsCountExactly: Boolean = false,
    /**
     * True when a target for this requirement must differ from every target chosen for an
     * earlier requirement ("another target"). False lets separate "target" instances pick the
     * same object (Seeds of Strength) — the client only strips earlier picks when this is set.
     */
    val mustDifferFromEarlier: Boolean = false
)

@Serializable
data class LegalActionInfo(
    val actionType: String,
    val description: String,
    val action: GameAction,
    val isAffordable: Boolean = true,
    val validTargets: List<EntityId>? = null,
    val requiresTargets: Boolean = false,
    val targetCount: Int = 1,
    val minTargets: Int = targetCount,
    val targetDescription: String? = null,
    val targetRequirements: List<LegalActionTargetInfo>? = null,
    /**
     * True when the (single) target requirement filters by "mana value X or less".
     * For multi-requirement spells the per-requirement flag on
     * [LegalActionTargetInfo.xConstrainsManaValue] is used instead. The client
     * must re-filter [validTargets] by the chosen X after X selection.
     */
    val xConstrainsTargetManaValue: Boolean = false,
    /**
     * True when the (single) target requirement filters by "mana value X" *exactly*
     * (`manaValueEqualsX()` — Likeness Looter). For multi-requirement abilities the
     * per-requirement flag on [LegalActionTargetInfo.xConstrainsManaValueExactly] is used instead.
     * The client narrows [validTargets] to cards whose mana value equals the chosen X.
     */
    val xConstrainsTargetManaValueExactly: Boolean = false,
    /**
     * True when the (single) target requirement filters by "power X" (`CompareNumericProperty(POWER, EQ, XValue)`).
     * The client must re-filter [validTargets] to creatures whose power equals the chosen X
     * after X selection (Ent-Draught Basin). For multi-requirement abilities the per-requirement
     * flag on [LegalActionTargetInfo.xConstrainsPower] is used instead.
     */
    val xConstrainsTargetPower: Boolean = false,
    /** Keep only creatures with projected power at most the announced X. */
    val xConstrainsTargetPowerAtMost: Boolean = false,
    /**
     * True when the (single) target requirement's max-count is dynamically driven by the
     * chosen X. The client must cap selectable targets at the chosen X after the cast-time
     * `xSelection` phase. For multi-requirement spells the per-requirement flag on
     * [LegalActionTargetInfo.xConstrainsCount] is used instead.
     */
    val xConstrainsTargetCount: Boolean = false,
    /**
     * True when that X-driven count is exact — "X target creatures". The client requires exactly
     * the chosen X selections; [maxAffordableX] is already capped at the legal-target count. For
     * multi-requirement spells see [LegalActionTargetInfo.xConstrainsCountExactly].
     */
    val xConstrainsTargetCountExactly: Boolean = false,
    val validAttackers: List<EntityId>? = null,
    val mandatoryAttackers: List<EntityId>? = null,
    /** Valid attackers that can only attack alone (Master of Cruelties); null when none. */
    val loneAttackers: List<EntityId>? = null,
    val validAttackTargets: List<EntityId>? = null,
    /**
     * Sparse per-attacker narrowing of [validAttackTargets]: an attacker listed here may attack
     * only the targets given (a per-defender restriction rules the others out — Goblin Rock Sled,
     * Blazing Archon); an absent attacker may attack any of [validAttackTargets]. Null when no
     * attacker is narrowed.
     */
    val attackTargetsByAttacker: Map<EntityId, List<EntityId>>? = null,
    val validBlockers: List<EntityId>? = null,
    val blockableAttackers: List<EntityId>? = null,
    val hasXCost: Boolean = false,
    val maxAffordableX: Int? = null,
    /** The announced X is also paid in life (Bond of Agony); [maxAffordableX] is already capped by it. */
    val xAlsoPaidInLife: Boolean = false,
    /** The colors, as symbols ("B"), that may pay the `{X}` ("spend only black mana on X"); null = any mana. [maxAffordableX] is already capped by it. */
    val xManaColors: List<String>? = null,
    /**
     * Set when the caster may pay "any amount of mana" as an additional cost for this cast
     * (Chorus of the Conclave): the upper bound for the amount picker. The chosen amount goes out
     * as `CastSpell.additionalManaForCounters`; null means no such payment is offered.
     */
    val maxAdditionalManaForCounters: Int? = null,
    val minX: Int = 0,
    val isManaAbility: Boolean = false,
    val additionalCostInfo: AdditionalCostInfo? = null,
    val hasConvoke: Boolean = false,
    val validConvokeCreatures: List<ConvokeCreatureInfo>? = null,
    /**
     * Tap-for-generic payment (improvise CR 702.126, waterbend): tap untapped permanents you
     * control, each paying {1} of the generic mana in the cost.
     */
    val hasTapForGeneric: Boolean = false,
    val validTapForGenericPermanents: List<TapForGenericPermanentInfo>? = null,
    /**
     * Tap cap for a spell-level waterbend cost; null when the cap is just the generic in the cost
     * (improvise, ability waterbend, the "waterbend {X}" shape).
     */
    val tapForGenericAmount: Int? = null,
    /** Player-facing verb for the tap payment — `"improvise"` / `"waterbend"`. */
    val tapForGenericLabel: String? = null,
    val hasDelve: Boolean = false,
    val validDelveCards: List<DelveCardInfo>? = null,
    val minDelveNeeded: Int? = null,
    val hasHarmonize: Boolean = false,
    val validHarmonizeCreatures: List<HarmonizeCreatureInfo>? = null,
    val manaCostString: String? = null,
    /**
     * This spell's cost for each number of different targets, when a modifier prices it per
     * target, so [manaCostString] above is only the cheapest reachable count and the real price
     * is settled by targeting. Mirrors
     * [com.wingedsheep.engine.legalactions.LegalAction.manaCostByTargetCount]; the client uses it
     * to run targeting before a manual mana-source pick, and to price that pick.
     */
    val manaCostByTargetCount: Map<Int, String>? = null,
    /**
     * When set, a per-target modifier in play counts only targets matching a filter ("for each
     * creature it targets" — Battlefield Thaumaturge), and these are the objects that match:
     * [manaCostByTargetCount] is then keyed by
     * `CostCalculator.targetPriceKey(different targets, chosen targets among these)`. Null keys
     * the table by different targets alone.
     */
    val targetPriceCountedIds: List<EntityId>? = null,
    /**
     * The cheapest [manaCostString] can end up being once the alternative payments this action
     * already offers are used to the maximum — convoke taps (CR 702.51a), delve exiles (CR 702.66a),
     * waterbend taps, a harmonize tap. Null when nothing can move the cost.
     *
     * For those keywords [manaCostString] is the *pre-reduction* price: the enumerator folds the
     * reduction into affordability but never into the cost it advertises, so a convoke spell shows
     * the one number the player never actually pays. Carrying both lets the client render the real
     * span ("{5}{G} → as low as {G}") instead of just its top end. [AdditionalCostInfo.costAfterSacrifice]
     * does the same job for emerge, per candidate, where the reduction depends on *which* creature
     * is sacrificed rather than on how many resources are spent.
     *
     * A display floor, not a promise: spending every resource is the player's choice, and whatever
     * is left still has to be paid with mana.
     */
    val minimumManaCostString: String? = null,
    val requiresDamageDistribution: Boolean = false,
    val totalDamageToDistribute: Int? = null,
    /** The division's total per announced X, when it reads a mana-paid {X} (see `LegalAction.totalDamageByX`). */
    val totalDamageByX: Map<Int, Int>? = null,
    val minDamagePerTarget: Int? = null,
    /** What the division divides when it isn't damage — "+1/+1 counter". Null means damage. */
    val distributionUnit: String? = null,
    /**
     * Which target requirement (index into the spell's requirements) the division is among, when it
     * is scoped to one (Magma Opus divides its damage among its "any number of targets", not the two
     * permanents it taps). Null means among every chosen target.
     */
    val distributionTargetGroup: Int? = null,
    val autoTapPreview: List<EntityId>? = null,
    val availableManaSources: List<ManaSourceInfo>? = null,
    /**
     * The player's floating *restricted* ("spend this mana only to …") mana that is eligible to
     * pay for **this** action, one entry per mana unit. Populated alongside
     * [availableManaSources] — i.e. for the surfaces where the client does its own cost math
     * (convoke / waterbend / harmonize / delve selectors, X-cost picker).
     *
     * The client can't judge eligibility itself: the pool payload only carries a human-readable
     * restriction string. Without this, a convoke bar (say) would ignore Ashling, Rimebound's
     * MV4+ mana and grey out a cast the server would happily accept.
     */
    val eligibleRestrictedMana: List<ClientRestrictedManaEntry>? = null,
    /** Overrides the player's general color permissions for this payment only. */
    val manaPaymentColors: Map<String, List<String>>? = null,
    val requiresManaColorChoice: Boolean = false,
    /**
     * Restricted color names ("WHITE", "BLUE", ...) when the ability can only produce a
     * subset (Mox Amber, Fellwar Stone, Reflecting Pool). Null = all five colors are valid
     * (Gilded Lotus, Birds of Paradise). The client must hide unproducible colors from the
     * picker. See [LegalAction.availableManaColors].
     */
    val availableManaColors: List<String>? = null,
    val sourceZone: String? = null,
    /**
     * True when this cast is of the card's **back** face — disturb (CR 702.146a), or a modal DFC's
     * back (CR 712.11b), permanent or spell. The card sits in its zone printed *front* face up, so a client that
     * renders the offer from the card's own name/art/text shows the wrong spell; it must swap in
     * the `backFace*` fields of [ClientCard] instead. Covers
     * [com.wingedsheep.engine.legalactions.LegalAction.castsTransformed] plus the modal backs.
     */
    val castsTransformed: Boolean = false,
    /** Previously submitted teammate choices, displayed but not part of this player's input. */
    val proposedBlockerAssignments: Map<EntityId, List<EntityId>>? = null,
    val blockerMaxBlockCounts: Map<EntityId, Int>? = null,
    val mandatoryBlockerAssignments: Map<EntityId, List<EntityId>>? = null,
    val maxRepeatableActivations: Int? = null,
    val tapForPower: Boolean = false,
    val tapForPowerRequired: Int? = null,
    val tapForPowerCreatures: List<TapForPowerCreatureInfo>? = null,
    val modalEnumeration: ModalLegalEnumerationInfo? = null,
    val holdPriority: Boolean = false,
    /** Why activating this right now would do nothing; the client marks the option with it. */
    val inertReason: String? = null,
    /** An activated ability this step is the only one for ("Activate only during your upkeep"). */
    val onlyThisStep: Boolean = false
)

/**
 * DTO for a choose-N modal spell's cast-time enumeration payload (rules 700.2).
 *
 * Mirrors [com.wingedsheep.engine.legalactions.ModalLegalEnumeration]; the client
 * uses this to drive the mode/target decision loop.
 */
@Serializable
data class ModalLegalEnumerationInfo(
    val chooseCount: Int,
    val minChooseCount: Int,
    val allowRepeat: Boolean,
    val additionalManaCostPerExtraMode: String? = null,
    /** Non-mana escalate (CR 702.120a): the cost of one extra mode — see
     *  [com.wingedsheep.engine.legalactions.ModalLegalEnumeration.additionalCostPerExtraMode]. */
    val additionalCostPerExtraMode: AdditionalCostInfo? = null,
    val modes: List<ModalEnumerationModeInfo>,
    val unavailableIndices: List<Int>
)

@Serializable
data class ModalEnumerationModeInfo(
    val index: Int,
    val description: String,
    val available: Boolean,
    val additionalManaCost: String? = null,
    val additionalCostInfo: AdditionalCostInfo? = null,
    val targetRequirements: List<LegalActionTargetInfo> = emptyList()
)

@Serializable
data class ConvokeCreatureInfo(
    val entityId: EntityId,
    val name: String,
    val colors: Set<Color>
)

@Serializable
data class TapForGenericPermanentInfo(
    val entityId: EntityId,
    val name: String,
    val isCreature: Boolean
)

@Serializable
data class DelveCardInfo(
    val entityId: EntityId,
    val name: String,
    val imageUri: String? = null
)

@Serializable
data class HarmonizeCreatureInfo(
    val entityId: EntityId,
    val name: String,
    val power: Int
)

@Serializable
data class TapForPowerCreatureInfo(
    val entityId: EntityId,
    val name: String,
    /** What this creature contributes toward the cost — for Crew and Saddle that can exceed its
     * printed power (a "crews as though its power were 2 greater" static), and it is the number the
     * handler charges against, so the client's progress bar must sum this and not power. */
    val power: Int,
    /**
     * Whether this creature could legally attack right now (CR 508.1a per-creature restrictions).
     * Paying with it taps it, which takes it out of combat — the client spends the creatures that
     * couldn't attack anyway first, and flags the ones that could.
     */
    val canAttack: Boolean = true
)

@Serializable
data class AdditionalCostInfo(
    val description: String,
    val costType: String,
    val validSacrificeTargets: List<EntityId> = emptyList(),
    val sacrificeCount: Int = 1,
    /** Casualty X: the sacrifice needs power at least the chosen X — see
     *  [com.wingedsheep.engine.legalactions.AdditionalCostData.sacrificeMinPowerIsX]. */
    val sacrificeMinPowerIsX: Boolean = false,
    /** "Sacrifice X creatures": pick exactly the announced X — see
     *  [com.wingedsheep.engine.legalactions.AdditionalCostData.countIsX]. */
    val countIsX: Boolean = false,
    /** Emerge (CR 702.119): the mana cost left after sacrificing each candidate — see
     *  [com.wingedsheep.engine.legalactions.AdditionalCostData.costAfterSacrifice]. Empty otherwise. */
    val costAfterSacrifice: Map<EntityId, String> = emptyMap(),
    val validTapTargets: List<EntityId> = emptyList(),
    val tapCount: Int = 0,
    /** Station-style shortcut: when > 1, up to this many single-creature tap activations may be
     *  queued in one gesture (select 1..N distinct creatures, one activation each). 1 = no batch. */
    val tapBatchMaxActivations: Int = 1,
    val validDiscardTargets: List<EntityId> = emptyList(),
    val discardCount: Int = 0,
    /** Upper bound of a variable discard ("discard X cards"); null means exactly [discardCount]. */
    val discardMaxCount: Int? = null,
    /** Pick once per name group for different names, or stay within one group for a matching pair. */
    val discardDistinctNames: Boolean = false,
    val discardSelectionGroups: List<List<EntityId>>? = null,
    val validBounceTargets: List<EntityId> = emptyList(),
    val bounceCount: Int = 0,
    val validExileTargets: List<EntityId> = emptyList(),
    val exileMinCount: Int = 0,
    val exileMaxCount: Int = 0,
    /**
     * Sum gate for a graveyard exile cost measured by a total rather than a count — collect
     * evidence N (CR 701.59a) and `ExileForTotal` alike; see
     * [com.wingedsheep.engine.legalactions.AdditionalCostData.exileMinTotalWeight]. The client sums
     * [exileCardWeights] over its selection, labels the tally with [exileWeightUnit] and enables
     * Confirm at [exileMinTotalWeight]; the server re-validates the submitted selection either way.
     * All three are 0 / empty for every other cost type.
     */
    val exileMinTotalWeight: Int = 0,
    val exileCardWeights: Map<EntityId, Int> = emptyMap(),
    val exileWeightUnit: String = "",
    /**
     * Per-card card types for a union-measured exile cost — see
     * [com.wingedsheep.engine.legalactions.AdditionalCostData.exileCardTypes]. When non-empty the
     * client tallies distinct types across the selection instead of summing [exileCardWeights].
     */
    val exileCardTypes: Map<EntityId, List<String>> = emptyMap(),
    /**
     * What each legal target would add to [exileMinTotalWeight] — see
     * [com.wingedsheep.engine.legalactions.AdditionalCostData.exileWeightPerTarget]. Non-empty only
     * for a cost priced off the spell's targets, and its presence is what tells the client to run
     * this cost's picker *after* targeting and to price it on what was chosen.
     */
    val exileWeightPerTarget: Map<EntityId, Int> = emptyMap(),
    val validBeholdTargets: List<EntityId> = emptyList(),
    val beholdCount: Int = 0,
    /** Hand cards that could pay a reveal-from-hand additional cost, and how many to pick. */
    val validRevealTargets: List<EntityId> = emptyList(),
    val revealCount: Int = 0,
    val counterRemovalCreatures: List<CounterRemovalCreatureInfo> = emptyList(),
    val validBlightTargets: List<EntityId> = emptyList(),
    /** For PutCounters: permanents a "put N counters on a permanent you control" spell cost may pick. */
    val validCounterPlacementTargets: List<EntityId> = emptyList(),
    val blightAmount: Int = 0,
    /** For BlightVariable: cap on X (greatest toughness among creatures you control). */
    val blightVariableMaxX: Int = 0,
    /** For PayXLife: cap on X (your current life total). */
    val payXLifeMaxX: Int = 0,
    /** Total counters to remove across creatures for an any-type counter-removal cost. */
    val distributedCounterRemovalTotal: Int = 0,
    /** All counter kinds in this payment must come from the same object. */
    val counterRemovalSingleObject: Boolean = false,

    /**
     * Combined battlefield + graveyard candidate pool for an `AbilityCost.Craft` sub-cost
     * (CR 702.167a-b). The activator picks [craftMinCount]+ of these to exile alongside the
     * source. The client renders both zones side-by-side; chosen IDs are submitted as
     * `ActivateAbility.costPayment.exiledCards`.
     */
    val validCraftMaterials: List<EntityId> = emptyList(),
    val craftMinCount: Int = 1,
    /** Cap on material count for exact-count crafts ("Craft with artifact"); null = unbounded. */
    val craftMaxCount: Int? = null,
    /**
     * Candidate creatures for a `TapForTotalPower` additional cost (Teamwork N, CR 702.194a) —
     * "tap any number of creatures you control with total power N or more". The count is free;
     * [tapForPowerRequired] is the constraint. Same payload shape as the crew/saddle
     * [LegalActionInfo.tapForPowerCreatures]. Chosen ids go back as
     * `additionalCostPayment.variableCostPermanents`.
     */
    val tapForPowerCreatures: List<TapForPowerCreatureInfo> = emptyList(),
    /** Total projected power the [tapForPowerCreatures] selection must reach. 0 = no such cost. */
    val tapForPowerRequired: Int = 0,
    /**
     * Further selection costs the same cast demands ("discard a card and sacrifice a creature"),
     * prompted in order after this one. Each is a plain single-cost entry. See
     * [com.wingedsheep.engine.legalactions.AdditionalCostData.alsoRequired].
     */
    val alsoRequired: List<AdditionalCostInfo> = emptyList()
)

@Serializable
data class CounterRemovalCreatureInfo(
    val entityId: EntityId,
    val name: String,
    val availableCounters: Int,
    /**
     * Counter-type breakdown so the UI can render per-type +/- rows when a
     * creature carries more than one type. Keys are canonical counter-type
     * symbols (e.g. "+1/+1", "-1/-1", "stun"); sum equals [availableCounters].
     */
    val availableCountersByType: Map<String, Int> = emptyMap(),
    val imageUri: String? = null
)
