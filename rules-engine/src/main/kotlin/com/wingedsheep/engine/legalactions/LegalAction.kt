package com.wingedsheep.engine.legalactions

import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId

/**
 * Engine-level representation of a legal action a player can take.
 *
 * This is the rules engine's output — it carries structured data about the action,
 * NOT presentation/DTO concerns. The game-server enriches this into LegalActionInfo
 * for the client.
 */
data class LegalAction(
    val action: GameAction,
    override val actionType: String,
    val description: String,
    val affordable: Boolean = true,

    // Targeting
    override val validTargets: List<EntityId>? = null,
    override val requiresTargets: Boolean = false,
    /**
     * Maximum number of targets the player may pick for the *first* requirement. Always the
     * resolved cap — i.e. [TargetInfo.maxTargets] of that requirement — never the
     * requirement's static `count`. `count` is only a placeholder for "any number of
     * target ..." (`unlimited`, where the real cap is how many legal targets exist) and for a
     * board-state `dynamicMaxCount`; reading it here silently clamped such spells to a single
     * target, because [targetRequirements] is populated only for multi-requirement actions, so
     * neither the client nor the AI could recover the real maximum.
     *
     * The one exception is an X-driven cap ([xConstrainsTargetCount]): X is unbound at
     * enumeration time, so this stays a placeholder the client replaces with the chosen X.
     */
    val targetCount: Int = 1,
    override val minTargets: Int = targetCount,
    val targetDescription: String? = null,
    val targetRequirements: List<TargetInfo>? = null,
    /**
     * True when the (single) target requirement filters by "mana value X or less"
     * (i.e. the requirement's filter contains `manaValueAtMostX()`).
     *
     * The enumerator builds [validTargets] permissively because X is unbound at
     * enumeration time. The client must re-filter [validTargets] by the chosen X
     * once the player picks it, so it cannot click an over-MV target that the
     * server would later reject. For multi-requirement spells, see
     * [TargetInfo.xConstrainsManaValue] on each requirement instead.
     */
    val xConstrainsTargetManaValue: Boolean = false,
    /**
     * True when the (single) target requirement filters by "mana value X" *exactly* (i.e. the
     * requirement's filter contains `manaValueEqualsX()` — Likeness Looter, Rydia,
     * Summoner of Mist). The equality sibling of [xConstrainsTargetManaValue]: the enumerator is
     * likewise permissive at X-unbound, and the client narrows [validTargets] to cards whose mana
     * value *equals* the chosen X. For multi-requirement abilities, see
     * [TargetInfo.xConstrainsManaValueExactly].
     */
    val xConstrainsTargetManaValueExactly: Boolean = false,
    /**
     * True when the (single) target requirement filters by "power X" (i.e. the requirement's
     * filter contains a `POWER EQ XValue` [CardPredicate.CompareNumericProperty] — Ent-Draught Basin). The enumerator builds
     * [validTargets] permissively because X is unbound at enumeration time; the client must
     * re-filter [validTargets] to creatures whose power equals the chosen X once the player
     * picks it. For multi-requirement abilities, see [TargetInfo.xConstrainsPower].
     */
    val xConstrainsTargetPower: Boolean = false,
    /** Keep only creatures with projected power at most the announced X. */
    val xConstrainsTargetPowerAtMost: Boolean = false,
    /**
     * True when the (single) target requirement's max-count is dynamically driven by the
     * chosen X (i.e. [TargetRequirement.dynamicMaxCount] is [DynamicAmount.XValue]).
     *
     * At enumeration time X is unbound, so [targetCount] is a placeholder (the static
     * `count` field, typically 1 or 20 from the legacy workaround). After the player
     * picks X via the cast-time `xSelection` phase, the client must clamp selectable
     * targets to that X. For multi-requirement spells, see [TargetInfo.xConstrainsCount]
     * on each requirement.
     */
    val xConstrainsTargetCount: Boolean = false,
    /**
     * True when that X-driven count is also the *minimum* — "X target creatures", exactly X
     * (`TargetRequirement.dynamicMinCount == DynamicAmount.XValue`), as opposed to "up to X target
     * creatures". Set only alongside [xConstrainsTargetCount]. Once the player picks X the client
     * requires exactly X selections, not merely at most X; and [maxAffordableX] is already capped
     * at the number of legal targets, so no X the client offers leaves the spell short of targets
     * (CR 601.2c). For multi-requirement spells, see [TargetInfo.xConstrainsCountExactly].
     */
    val xConstrainsTargetCountExactly: Boolean = false,

    // Combat
    override val validAttackers: List<EntityId>? = null,
    val mandatoryAttackers: List<EntityId>? = null,
    /**
     * The [validAttackers] that can only attack alone (CR 506.5 — Master of Cruelties): a
     * declaration with one of them and any other attacker is rejected. Null when there are none.
     */
    val loneAttackers: List<EntityId>? = null,
    val validAttackTargets: List<EntityId>? = null,
    /**
     * Per-attacker narrowing of [validAttackTargets] (CR 508.1b–c): each attacker chooses its own
     * defender, and a restriction such as "can't attack unless defending player controls a
     * Mountain" (Goblin Rock Sled) or "creatures can't attack you" (Blazing Archon) rules out one
     * defender, not the whole attack. Sparse: only attackers whose legal targets are a strict
     * subset of [validAttackTargets] appear, listing exactly those targets in the same order; an
     * absent attacker may attack any of [validAttackTargets]. Read it through [attackTargetsFor].
     * Null when no attacker is narrowed — always so in a two-player game, where a creature with
     * no legal defender is simply left out of [validAttackers].
     */
    val attackTargetsByAttacker: Map<EntityId, List<EntityId>>? = null,
    override val validBlockers: List<EntityId>? = null,
    val blockableAttackers: List<EntityId>? = null,
    /** Previously submitted teammate choices, displayed but not part of this player's input. */
    val proposedBlockerAssignments: Map<EntityId, List<EntityId>>? = null,
    val blockerMaxBlockCounts: Map<EntityId, Int>? = null,
    val mandatoryBlockerAssignments: Map<EntityId, List<EntityId>>? = null,

    // Costs
    val manaCostString: String? = null,
    /**
     * What this spell costs for each number of different targets it can be cast with — keyed by
     * that count, present only when a cost modifier is priced per target: "This spell costs {W}{U}
     * more to cast for each target beyond the first" (Officious Interrogation), "Spells you cast
     * cost {1} less to cast for each target" (Hinata, Dawn-Crowned). Null for every other spell.
     *
     * When set, [manaCostString] is only the cheapest reachable count, not the final price: the
     * real cost is settled by targeting. The client must therefore run its targeting phase
     * **before** any manual mana-source phase (the same way an X cost forces `xSelection` first)
     * and charge the entry for the number of different targets picked. Under auto-tap none of
     * this shows — the server prices the submitted targets itself and solves.
     */
    val manaCostByTargetCount: Map<Int, String>? = null,
    /**
     * The caster announces an X for this action. Usually that X is generic mana in the cost, but it
     * can be announced without being paid as mana (casualty X), so mana-side consumers must check
     * [manaCostString] for `{X}` rather than reading this flag as "X is mana".
     */
    val hasXCost: Boolean = false,
    val maxAffordableX: Int? = null,
    val minX: Int = 0,
    /**
     * The caster also pays the announced X in life: the spell's mana cost has an `{X}` and it says
     * "as an additional cost to cast this spell, pay X life" (Bond of Agony). There is one X to
     * choose, and [maxAffordableX] is already capped at the life they can pay.
     */
    val xAlsoPaidInLife: Boolean = false,
    /**
     * The colors that may pay the `{X}` ("spend only black mana on X", Consume Spirit); empty = any
     * mana. [maxAffordableX] is already capped by it. This is what tells the player why.
     */
    val xManaColors: Set<Color> = emptySet(),
    /**
     * Non-null when the caster may pay "any amount of mana" as an additional cost to cast this
     * spell (an `AdditionalManaForEntryCounters` static — Chorus of the Conclave). The value is an
     * upper bound on what the caster could pay on top of the spell's cost right now; the client
     * asks for an amount in `0..max` and sends it as `CastSpell.additionalManaForCounters`. The
     * server re-validates the payment, so the bound only shapes the picker.
     */
    val maxAdditionalManaForCounters: Int? = null,
    val additionalCostInfo: AdditionalCostData? = null,

    // Convoke / Delve
    val hasConvoke: Boolean = false,
    val convokeCreatures: List<ConvokeCreatureData>? = null,
    val hasDelve: Boolean = false,
    val delveCards: List<DelveCardData>? = null,
    val minDelveNeeded: Int? = null,

    // Tap-for-generic payment — tap untapped permanents you control, each paying {1} of the
    // generic mana in the cost. Shared by Improvise (CR 702.126, artifacts only) and Waterbend
    // (Avatar: The Last Airbender, artifacts or creatures); [tapForGenericLabel] names which.
    val hasTapForGeneric: Boolean = false,
    val tapForGenericPermanents: List<TapForGenericPermanentData>? = null,
    /**
     * For a spell-level waterbend cost, the tap cap N — the number of permanents that may be
     * tapped (one per generic in the waterbend {N}). Null when the cap is simply the generic mana
     * in the cost: an activated-ability waterbend (whose whole cost is the waterbend cost),
     * improvise (CR 702.126a, "for each generic mana in this spell's total cost"), and the
     * "waterbend {X}" shape (the client caps at the chosen xValue).
     */
    val tapForGenericAmount: Int? = null,
    /**
     * The player-facing verb for this tap payment — [com.wingedsheep.engine.mechanics.mana.TapForGeneric.label],
     * e.g. `"improvise"` or `"waterbend"`. Null when [hasTapForGeneric] is false. The client shows
     * it in the tap HUD so the two mechanics don't read as each other.
     */
    val tapForGenericLabel: String? = null,
    /**
     * Whether the tap payment is what makes this cast affordable: `true` when the cost is **not**
     * payable with mana alone, `false` when it is and the taps are purely optional. Null when the
     * enumerator didn't compute it (the waterbend paths, whose taps pay a cost that is mandatory
     * in its own right, so an automatic payer should always fill them).
     *
     * Engine-side only — deliberately not mapped onto `LegalActionInfo`, because the client never
     * fills this payment on its own: a human picks the taps in the HUD. Its one consumer is the
     * built-in AI (`Strategist.withAutomaticTapForGeneric`), which reads `LegalAction` directly.
     *
     * Exists for automatic payers. Filling an *optional* improvise payment can cost you the cast:
     * a tapped artifact stops being a mana source but only credits {1}, so tapping Arc Reactor
     * ({T}: Add {C}{C}{C}) for improvise trades three mana for one and can leave the rest of the
     * cost unpayable — the case the Whir of Invention rulings warn about ("if an artifact you
     * control has a mana ability with {T} … you won't be able to tap it again for improvise").
     * When this is `true`, `CostEnumerationUtils.canAffordWithTapForGeneric` has already validated
     * the configuration where *every* offered permanent is tapped, so filling is safe.
     */
    val tapForGenericRequired: Boolean? = null,

    // Harmonize (cast from graveyard; optionally tap one creature to reduce the generic
    // cost by its power). The client may pick at most one of [harmonizeCreatures].
    val hasHarmonize: Boolean = false,
    val harmonizeCreatures: List<HarmonizeCreatureData>? = null,

    // Mana abilities
    override val isManaAbility: Boolean = false,
    val requiresManaColorChoice: Boolean = false,
    /**
     * Constrained set of colors the ability can produce, when known.
     *
     * Null means the ability accepts all five colors (e.g. plain "Add one mana of any color"
     * — Gilded Lotus, Birds of Paradise). When non-null, the UI must restrict the color
     * picker to these colors (Mox Amber, Fellwar Stone, Reflecting Pool). An empty list
     * means no color is producible right now and the action effectively no-ops if activated.
     */
    val availableManaColors: List<Color>? = null,

    // Auto-tap (engine computes the solution; server enriches with full mana source info)
    val autoTapPreview: List<EntityId>? = null,

    // Damage distribution
    val requiresDamageDistribution: Boolean = false,
    val totalDamageToDistribute: Int? = null,
    /**
     * The division's total for each X the caster may announce, keyed by X — present only when the
     * total reads the announced X: a spell's mana-paid `{X}` (Shatterskull Smashing: "X damage
     * divided … If X is 6 or more, … twice X damage divided … instead") or an activation's X cost
     * (Huatli, Warrior Poet's −X). X is announced before targets and the division
     * (CR 601.2b, 601.2d), so the client looks the total up for the X it chose; the prices are the
     * server's. When set, [totalDamageToDistribute] is the X-less reading and is not used.
     */
    val totalDamageByX: Map<Int, Int>? = null,
    val minDamagePerTarget: Int? = null,
    /** What the division divides when it isn't damage — "+1/+1 counter" for a counter division, "damage prevention" for a divided shield. Null means damage. */
    val distributionUnit: String? = null,
    /**
     * Which target requirement (index into the spell's requirements) the division is among, when it
     * is scoped to one (Magma Opus divides its damage among its "any number of targets", not the two
     * permanents it taps). Null means among every chosen target.
     */
    val distributionTargetGroup: Int? = null,

    // Source zone
    val sourceZone: String? = null,

    /**
     * True when taking this action puts the card on the stack **back face up** (CR 712.8c) — i.e.
     * the spell the player is being offered is the card's *back* face, not the face the zone it
     * sits in is showing. Disturb (CR 702.146a) is the only enumerated offer that does this today.
     *
     * Sent to the client because a face-down-in-its-zone offer is otherwise invisible: a disturb
     * card sits in the graveyard printed front face up, so an offer rendered from the card's own
     * characteristics shows the wrong name, art and text for the spell it would actually cast.
     * The client must never re-derive this from the disturb keyword — which face a cast uses is a
     * rules question, and [description] / [manaCostString] are already read off that face here.
     */
    val castsTransformed: Boolean = false,

    // Tap-creatures-for-total-power selection (shared by Crew N and Saddle N: the player taps
    // any number of eligible creatures whose combined power meets [tapForPowerRequired]).
    val tapForPower: Boolean = false,
    val tapForPowerRequired: Int? = null,
    val tapForPowerCreatures: List<TapForPowerCreatureData>? = null,

    // Repetition
    val maxRepeatableActivations: Int? = null,

    // Forage (graveyard casting with forage cost, applies finality counter)
    val requiresForage: Boolean = false,

    // Additional life cost (e.g., Festival of Embers graveyard casting)
    val additionalLifeCost: Int = 0,

    // Modal cast-time enumeration payload (rules 700.2). Only populated when
    // [actionType] is "CastSpellModal" and the spell has [ModalEffect.chooseCount] > 1.
    // The client uses this to drive the cast-time mode/target decision loop.
    val modalEnumeration: ModalLegalEnumeration? = null,

    // When true, prevents auto-pass whenever this action is available
    override val holdPriority: Boolean = false,

    // Why this action would currently do nothing (see [PriorityAction.inertReason])
    override val inertReason: String? = null,

    // An activated ability that can be activated in no other step (see [PriorityAction.onlyThisStep])
    override val onlyThisStep: Boolean = false
) : PriorityAction {
    /** [PriorityAction]'s name for [affordable]. The DTO calls the same thing `isAffordable`. */
    override val isAffordableAction: Boolean get() = affordable

    override val additionalCostType: String? get() = additionalCostInfo?.costType

    override val hasUnfillableTargetRequirement: Boolean
        get() = targetRequirements?.any { it.minTargets > 0 && it.validTargets.isEmpty() } ?: false

    /**
     * What [attackerId] may legally attack in this DeclareAttackers action: its entry in
     * [attackTargetsByAttacker] when narrowed, otherwise every one of [validAttackTargets].
     */
    fun attackTargetsFor(attackerId: EntityId): List<EntityId> =
        attackTargetsByAttacker?.get(attackerId) ?: validAttackTargets.orEmpty()
}

/**
 * Per-mode enumeration data for a choose-N modal spell.
 *
 * Carries everything the client needs to offer mode selection at cast time:
 * which modes exist, which are unavailable (700.2a — can't target, can't pay
 * additional cost), and the per-mode cost deltas and target requirements.
 *
 * Modes marked `available = false` must not be pickable.
 *
 * @property chooseCount Maximum number of modes the player may pick.
 * @property minChooseCount Minimum number of modes required (< chooseCount for
 *           "choose one or both" / "choose one or more").
 * @property allowRepeat When true, the same mode index may be chosen more than
 *           once (rules 700.2d — Escalate / Spree).
 * @property additionalCostPerExtraMode Non-mana escalate (CR 702.120a — Collective Brutality's
 *           "discard a card"): the cost of **one** extra mode. The client scales it by the number
 *           of modes chosen beyond the first and drives the matching picker. [chooseCount] is
 *           already capped by what the caster can pay, so the picker can never run dry.
 * @property modes One entry per declared mode, in printed order.
 * @property unavailableIndices Convenience list of mode indices flagged
 *           unavailable. Equal to `modes.filterNot { it.available }.map { it.index }`.
 */
data class ModalLegalEnumeration(
    val chooseCount: Int,
    val minChooseCount: Int,
    val allowRepeat: Boolean,
    val additionalManaCostPerExtraMode: String? = null,
    val additionalCostPerExtraMode: AdditionalCostData? = null,
    val modes: List<ModalEnumerationMode>,
    val unavailableIndices: List<Int>
)

/**
 * A single mode offered for cast-time selection on a choose-N modal spell.
 *
 * @property index Printed mode index (0-based).
 * @property description Rendered mode text, e.g. "Target creature gets +3/+3 until end of turn".
 * @property available False when the mode has no legal targets (700.2a) or when
 *           the caster cannot pay this mode's [additionalManaCost] / additional costs.
 * @property additionalManaCost Extra mana this mode adds to the spell's cost, if any
 *           (rendered string form — pure-add deltas such as "{B}").
 * @property additionalCostInfo Per-mode non-mana additional cost info when the mode
 *           overrides the card-level [AdditionalCost]s (rules 700.2h). Null otherwise.
 * @property targetRequirements Target slots for this mode; empty if the mode has none.
 */
data class ModalEnumerationMode(
    val index: Int,
    val description: String,
    val available: Boolean,
    val additionalManaCost: String? = null,
    val additionalCostInfo: AdditionalCostData? = null,
    val targetRequirements: List<TargetInfo> = emptyList()
)

/**
 * Target requirement info for a single target slot.
 */
data class TargetInfo(
    val index: Int,
    val description: String,
    val minTargets: Int,
    val maxTargets: Int,
    val validTargets: List<EntityId>,
    /** Server-computed choices keyed by the comma-joined earlier target IDs, in slot order. */
    val selectionGroups: List<List<EntityId>>? = null,
    /** Server-computed disjoint groups; at most one target may be picked from each. */
    val exclusiveGroups: List<List<EntityId>>? = null,
    val validTargetsByPrefix: Map<String, List<EntityId>>? = null,
    val targetZone: String? = null,
    /** A target in this slot must differ from every target chosen for an earlier slot. */
    val mustDifferFromEarlier: Boolean = false,
    /**
     * True when this requirement's filter contains `manaValueAtMostX()`.
     * The client re-filters [validTargets] by the chosen X after X selection.
     */
    val xConstrainsManaValue: Boolean = false,
    /**
     * True when this requirement's filter contains `manaValueEqualsX()`.
     * The client narrows [validTargets] to cards whose mana value *equals* the chosen X
     * after X selection (Likeness Looter, Rydia, Summoner of Mist).
     */
    val xConstrainsManaValueExactly: Boolean = false,
    /**
     * True when this requirement's filter contains a `POWER EQ XValue`
     * [CardPredicate.CompareNumericProperty].
     * The client re-filters [validTargets] to creatures whose power equals the chosen X
     * after X selection (Ent-Draught Basin).
     */
    val xConstrainsPower: Boolean = false,
    /** Keep only creatures with projected power at most the announced X. */
    val xConstrainsPowerAtMost: Boolean = false,
    /**
     * True when this requirement's max-count is dynamically driven by the chosen X
     * (`TargetRequirement.dynamicMaxCount == DynamicAmount.XValue`). The client should
     * clamp selectable targets to the chosen X after X selection.
     */
    val xConstrainsCount: Boolean = false,
    /**
     * True when the X-driven count is exact — "X target creatures" (`TargetRequirement.dynamicMinCount`
     * is also [DynamicAmount.XValue]). Set only alongside [xConstrainsCount]: the client requires
     * exactly the chosen X selections for this requirement.
     */
    val xConstrainsCountExactly: Boolean = false,
    /**
     * True when the targets chosen for this requirement must each have a different controller
     * (`TargetObject.differentControllers` — Run Away Together's "two target creatures controlled
     * by different players"). Lets a chooser that fills the slot itself (the AI) spread its picks.
     */
    val differentControllers: Boolean = false,
    /**
     * "Up to one target … of each card type / color": each valid target mapped to the categories
     * it may claim; the picks must each claim a different one
     * ([com.wingedsheep.engine.mechanics.targeting.OnePerCategoryTargets]).
     */
    val distinctCategories: Map<EntityId, List<String>>? = null,
    /** At least one of these across all filled slots with a requirement, if any are filled. */
    val requiredTargets: List<EntityId>? = null,
) {
    /**
     * How many of [candidates] can be chosen together: one per [exclusiveGroups] pool that still
     * holds a candidate ("… with different mana values", one per owner), else every candidate.
     */
    fun distinctPickCount(candidates: List<EntityId> = validTargets): Int {
        // For "X target cards from a single graveyard" the largest legal pool caps X.
        val pools = selectionGroups ?: return countDistinctPicks(candidates)
        val eligible = candidates.toSet()
        return pools.maxOfOrNull { countDistinctPicks(it.filter(eligible::contains)) } ?: 0
    }

    private fun countDistinctPicks(candidates: List<EntityId>): Int {
        val groups = exclusiveGroups ?: return candidates.size
        // Greedy over the candidates, so exact for disjoint pools (one per owner / value) and a lower
        // bound when they overlap ("… that share no creature types", never an X count today). A
        // candidate in no pool always counts.
        val taken = mutableListOf<EntityId>()
        candidates.forEach { id -> if (groups.none { pool -> id in pool && taken.any { it in pool } }) taken += id }
        return taken.size
    }

    /**
     * The most targets this requirement can take under any one choice of the earlier slots: a
     * dependent slot ([validTargetsByPrefix], "X target cards from target player's graveyard")
     * offers only one prefix's list at a time, so its union of [validTargets] over-counts.
     */
    fun mostPicksUnderAnyPrefix(): Int =
        validTargetsByPrefix?.values?.maxOfOrNull { distinctPickCount(it) } ?: distinctPickCount()
}

/**
 * The per-requirement list a [LegalAction] carries in `targetRequirements`. A single requirement
 * normally travels flattened onto the action's own `validTargets` / `minTargets` fields, so the list
 * is only surfaced for several requirements — or for one whose cross-target constraint
 * ([TargetInfo.differentControllers]) the flattened fields can't express.
 */
fun List<TargetInfo>.surfacedRequirements(): List<TargetInfo>? =
    takeIf { size > 1 || any { it.differentControllers || it.selectionGroups != null || it.exclusiveGroups != null ||
        it.distinctCategories != null || it.requiredTargets != null } }

/**
 * Information about a creature that can be tapped for Convoke.
 */
data class ConvokeCreatureData(
    val entityId: EntityId,
    val name: String,
    val colors: Set<Color>
)

/**
 * Information about a permanent that can be tapped for a **tap-for-generic** payment (Improvise
 * CR 702.126, Waterbend). Generic-only, so no color is carried (each tapped permanent always pays
 * {1} generic). [isCreature] lets the client distinguish creatures from artifacts for
 * highlight/labelling only.
 */
data class TapForGenericPermanentData(
    val entityId: EntityId,
    val name: String,
    val isCreature: Boolean
)

/**
 * Information about a creature that can be tapped for Harmonize. [power] is the
 * projected power — the amount of generic mana the cost is reduced by if tapped.
 */
data class HarmonizeCreatureData(
    val entityId: EntityId,
    val name: String,
    val power: Int
)

/**
 * Information about a card in graveyard that can be exiled for Delve.
 */
data class DelveCardData(
    val entityId: EntityId,
    val name: String,
    val imageUri: String? = null
)

/**
 * Information about a creature that can be tapped to pay a "tap creatures with total power N"
 * cost — shared by Crew N (crewing a Vehicle) and Saddle N (saddling a Mount).
 */
data class TapForPowerCreatureData(
    val entityId: EntityId,
    val name: String,
    /**
     * What this creature contributes toward the cost. For Crew and Saddle that is its
     * `CrewSaddleContributionEvaluator` value — the same measure the handlers charge against, which
     * a "crews as though its power were 2 greater" static can raise above its printed power. For
     * Teamwork N it is plain projected power, which is what that cost counts.
     */
    val power: Int,
    /**
     * Whether this creature has a legal defender it could attack in the current state, under
     * the individual attack restrictions of CR 508.1 evaluated by
     * [com.wingedsheep.engine.mechanics.combat.rules.AttackAvailability]. Tapping a creature to pay
     * a Crew / Saddle / Teamwork cost takes it out of combat (CR 508.1a: an attacker must be
     * untapped), so the client sorts its auto-pick to spend the creatures that weren't going to
     * attack anyway, and marks the ones that were.
     */
    val canAttack: Boolean = true
)

/**
 * Information about additional costs for a spell or ability.
 */
data class AdditionalCostData(
    val description: String,
    val costType: String,
    val validSacrificeTargets: List<EntityId> = emptyList(),
    val sacrificeCount: Int = 1,
    /**
     * Casualty X (CR 702.153a): the sacrifice must have power at least the X announced with the
     * cast, so once X is chosen the picker offers only [validSacrificeTargets] whose power is X or
     * greater (the server re-validates).
     */
    val sacrificeMinPowerIsX: Boolean = false,
    /**
     * A cost whose count *is* the X announced with the cast (CR 601.2b): the picker must take
     * exactly that X — not its floor-or-more. "Sacrifice X creatures" (Eliminate the Competition,
     * `CostAtom.VariablePermanents.exactly`) on the `SacrificeVariable` picker, and "discard X
     * cards" (Channeled Force, Nahiri's Wrath, `AdditionalCost.VariableCards`) on the `DiscardCard`
     * picker, whose [discardCount]/[discardMaxCount] are then only the X range. The action carries `hasXCost` with `maxAffordableX` capped at the
     * candidates (and at the legal targets of an "X target …" requirement); the client asks X
     * first, then requires exactly that many picks, and skips the picker at X = 0.
     */
    val countIsX: Boolean = false,
    /**
     * The spell's remaining mana cost after sacrificing each candidate in [validSacrificeTargets],
     * keyed by that candidate — emerge (CR 702.119), where the emerge cost is reduced by generic
     * mana equal to the sacrificed creature's mana value.
     *
     * Emerge is the only cost whose *mana* half depends on which permanent pays its *non-mana*
     * half, so `LegalAction.manaCostString` alone can't tell the player what a given choice will
     * actually cost, and the client must not re-derive it (the generic-only clamp is a rule, and
     * rules live server-side). The client shows `manaCostString → costAfterSacrifice[candidate]`
     * live as the player picks, and prices manual mana-source selection off the chosen entry.
     *
     * Empty for every other sacrifice cost, where the mana is fixed regardless of the choice.
     */
    val costAfterSacrifice: Map<EntityId, String> = emptyMap(),
    val validTapTargets: List<EntityId> = emptyList(),
    val tapCount: Int = 0,
    /**
     * Station-style multi-select shortcut (CR 702.184a). When > 1, this single-creature
     * (`tapCount == 1`) tap cost belongs to a no-target, stacking activated ability that may be
     * activated several times in one gesture: the player selects 1..[tapBatchMaxActivations]
     * distinct creatures and the engine queues one activation per creature (each taps exactly its
     * creature). 1 means "no batch" — the cost is paid by tapping exactly [tapCount] creatures for
     * a single activation, the prior behaviour.
     */
    val tapBatchMaxActivations: Int = 1,
    val validDiscardTargets: List<EntityId> = emptyList(),
    val discardCount: Int = 0,
    /**
     * The [discardCount] cards must all share one name ([com.wingedsheep.sdk.scripting.costs.CostAtom.Discard.sameName],
     * Sphinx of the Chimes). [validDiscardTargets] already holds only cards whose name has enough
     * copies, grouped by name, largest group first; a mixed-name payment is rejected at payment.
     */
    val discardSameName: Boolean = false,
    /** Take at most one card from each name group. */
    val discardDistinctNames: Boolean = false,
    /** Name groups to stay within ([discardSameName]) or pick once from ([discardDistinctNames]). */
    val discardSelectionGroups: List<List<EntityId>>? = null,
    /**
     * Upper bound for a variable discard ("discard X cards", Channeled Force): the caster picks
     * [discardCount]..[discardMaxCount] cards. `null` means exactly [discardCount].
     */
    val discardMaxCount: Int? = null,
    val validBounceTargets: List<EntityId> = emptyList(),
    val bounceCount: Int = 0,
    val validExileTargets: List<EntityId> = emptyList(),
    val exileMinCount: Int = 0,
    val exileMaxCount: Int = 0,
    /**
     * Generic mana each pick takes off the spell's total cost — set only on the zero-floor picker of
     * "you may sacrifice / tap / exile any number of …; this spell costs {N} less for each"
     * (`AdditionalCost.AnyNumberForCostReduction`), 0 everywhere else. The offer's
     * `manaCostString` is priced at the largest effective discount (every candidate picked, a
     * candidate that is also a counted mana source netted at N − 1); with
     * [genericBeforeReduction] a payer prices any smaller pick exactly — the AI reads both to pick
     * only as many as the cast needs.
     */
    val reductionPerPick: Int = 0,
    /**
     * The generic mana in the total cost before that discount — what `manaCostString`'s generic
     * was before every candidate's [reductionPerPick] came off it, floored at zero (CR 601.2f).
     * Null when the offer has no such discount.
     */
    val genericBeforeReduction: Int? = null,
    /**
     * The **floor on the combined measure** of the exiled cards, and what each offered card is
     * worth toward it — the sum gate shared by every graveyard exile cost whose constraint is a
     * total rather than a count: collect evidence N (CR 701.59a, measured by mana value) and the
     * filtered `ExileFromGraveyardForTotal` (Baron Helmut Zemo, measured by coloured pips).
     *
     * Its own field because [exileMinCount] / [exileMaxCount] can only bound the selection at 1 and
     * the whole graveyard, which is all a counted picker can say about such a cost. The client sums
     * [exileCardWeights] over its selection, shows that running total and gates Confirm on it
     * reaching [exileMinTotalWeight]; the weights are shipped rather than recomputed because a pip
     * total is a server-side reading of the printed cost, and shipping them for mana value too
     * keeps one code path instead of a client-computed special case. The server re-validates the
     * submitted selection regardless
     * ([com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver.isLegalSelection]).
     *
     * Non-zero / non-empty only for `costType == "CollectEvidence"` or `"ExileForTotal"`.
     */
    val exileMinTotalWeight: Int = 0,
    /** Per-card weights for [exileMinTotalWeight], keyed by the ids in [validExileTargets]. */
    val exileCardWeights: Map<EntityId, Int> = emptyMap(),
    /**
     * What one unit of [exileMinTotalWeight] is called, for the client's running tally
     * ("3 / 6 mana value", "5 / 15 black mana symbols"). Straight from
     * [com.wingedsheep.sdk.scripting.costs.CardMeasure.unitLabel], so the measure names its own
     * unit and the client never has to know which cost it is looking at.
     */
    val exileWeightUnit: String = "",
    /**
     * Each offered card's card types (CR 205.2a), for a cost measured by a **union** rather than a
     * sum — `CardMeasure.DistinctCardTypes`, Nethergoyf's "four or more card types among them".
     * When non-empty the client's running total is the number of distinct entries across the
     * selected cards' lists, not the sum of [exileCardWeights] (an artifact creature plus a creature
     * shows two types, not three); [exileCardWeights] then only carries each card's own type count.
     */
    val exileCardTypes: Map<EntityId, List<String>> = emptyMap(),
    /**
     * What each of the spell's *legal targets* would add to [exileMinTotalWeight] if chosen —
     * non-empty only for a cost whose threshold is priced off the targets rather than printed:
     * Urgent Necropsy's "collect evidence X, where X is the total mana value of the permanents this
     * spell targets".
     *
     * Its presence is the whole contract, and it says two things at once. **The threshold is not
     * final**: [exileMinTotalWeight] is the part that is already known (0 for Urgent Necropsy,
     * whose four targets are each "up to one"), and the client adds these per-target weights for
     * whatever the caster actually chooses. And **the picker runs after targeting** — a cost
     * determined at CR 601.2f cannot be paid before the targets are announced at 601.2c, so the
     * client moves its cost-payment step behind the targeting step for exactly these costs, the
     * way `manaCostByTargetCount` already defers mana-source selection.
     *
     * A map rather than a boolean because the client must be able to *price* a selection, not just
     * know that it is deferred, and shipping the weights keeps the one sum-gated picker: the same
     * running total, drawn from the same server-side reading of the cards.
     */
    val exileWeightPerTarget: Map<EntityId, Int> = emptyMap(),
    val validBeholdTargets: List<EntityId> = emptyList(),
    val beholdCount: Int = 0,
    /**
     * Cards in the caster's hand that could pay a [com.wingedsheep.sdk.scripting.costs.CostAtom.RevealFromHand]
     * additional cost, and how many of them to pick. Its own pool rather than
     * [validBeholdTargets] because behold also offers battlefield permanents (CR 701.4a) and a
     * reveal never does; the client submits the picks as `additionalCostPayment.revealedCards`.
     */
    val validRevealTargets: List<EntityId> = emptyList(),
    val revealCount: Int = 0,
    val counterRemovalCreatures: List<CounterRemovalCreatureData> = emptyList(),
    /** Permanents a "put N counters on a permanent you control" spell cost may place on (Lethal Sting). */
    val validCounterPlacementTargets: List<EntityId> = emptyList(),
    val validBlightTargets: List<EntityId> = emptyList(),
    val blightAmount: Int = 0,
    /**
     * For [AdditionalCost.BlightVariable]: the cap on X — the greatest toughness
     * among creatures the caster controls at cast-enumeration time. The client
     * uses this to bound the X slider (0..blightVariableMaxX).
     */
    val blightVariableMaxX: Int = 0,
    /**
     * For [AdditionalCost.PayXLife]: the cap on X — the caster's current life total at
     * cast-enumeration time. The client uses this to bound the X slider (0..payXLifeMaxX).
     */
    val payXLifeMaxX: Int = 0,
    /**
     * For an any-type [CostAtom.RemoveCounters] additional cost: total counters to
     * remove across all matching permanents.
     */
    val distributedCounterRemovalTotal: Int = 0,
    /** All counter kinds in this payment must come from the same object. */
    val counterRemovalSingleObject: Boolean = false,

    /**
     * Combined battlefield + graveyard candidate pool for an [AbilityCost.Craft] sub-cost
     * (CR 702.167a-b). The activator selects [craftMinCount]+ of these to exile alongside
     * the source. Battlefield candidates are permanents the activator controls matching the
     * Craft filter; graveyard candidates are cards in their graveyard matching the same filter.
     * The client renders both side-by-side and submits chosen IDs as
     * `ActivateAbility.costPayment.exiledCards`.
     */
    val validCraftMaterials: List<EntityId> = emptyList(),
    val craftMinCount: Int = 1,
    /** Cap on material count for exact-count crafts ("Craft with artifact"); null = unbounded. */
    val craftMaxCount: Int? = null,

    /**
     * Candidate creatures for a `TapForTotalPower` cost — "tap any number of creatures you control
     * with total power N or more" (Teamwork N, CR 702.194a), where the count is free and the
     * *sum of projected power* is the constraint. The same payload crew and saddle advertise
     * through [LegalAction.tapForPowerCreatures], reused here so the client can price a selection
     * without re-deriving power (rules stay server-side).
     *
     * Chosen ids are submitted as `CastSpell.additionalCostPayment.variableCostPermanents`.
     */
    val tapForPowerCreatures: List<TapForPowerCreatureData> = emptyList(),
    /** Total projected power the [tapForPowerCreatures] selection must reach. 0 = no such cost. */
    val tapForPowerRequired: Int = 0,
    /**
     * The further selection costs the same cast demands — "discard a card **and** sacrifice a
     * creature" (Ruthless Disposal). CR 601.2h has the caster pay every additional cost, so a spell
     * with several pickers advertises the first here and the rest in this list, each a plain
     * one-cost entry (never itself chained). The client prompts them in order and merges each
     * pick into its own `additionalCostPayment` field. Empty for every single-cost spell.
     */
    val alsoRequired: List<AdditionalCostData> = emptyList()
)

/**
 * Information about a creature that has +1/+1 counters available for removal.
 */
data class CounterRemovalCreatureData(
    val entityId: EntityId,
    val name: String,
    val availableCounters: Int,
    /**
     * Counter-type breakdown so the UI can offer a per-type +/- when a creature
     * carries more than one type. Keyed by the canonical counter-type name
     * (e.g. "+1/+1", "-1/-1", "stun"). Sum of values equals [availableCounters].
     */
    val availableCountersByType: Map<String, Int> = emptyMap(),
    val imageUri: String? = null
)
