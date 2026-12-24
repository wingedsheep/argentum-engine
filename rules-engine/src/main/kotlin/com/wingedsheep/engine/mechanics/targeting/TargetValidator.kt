package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.mechanics.targeting.UntargetableByRules
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId

import com.wingedsheep.engine.handlers.SourceTypeTargeting
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.*

/**
 * The card-type names (CR 205.2a). `ProjectedState.getTypes` folds supertypes (LEGENDARY, BASIC,
 * SNOW, …) in beside them, so a "share a card type" comparison has to sieve through this — else two
 * legendary permanents would qualify by both being legendary.
 */
private val CARD_TYPE_NAMES: Set<String> = CardType.entries.mapTo(mutableSetOf()) { it.name }

/**
 * Validates that chosen targets match their target requirements.
 *
 * This class checks if a target:
 * - Is the correct type (creature, permanent, player, etc.)
 * - Matches any filters (attacking, nonblack, you control, etc.)
 *
 * Uses PredicateEvaluator to match unified filters against game state.
 */
class TargetValidator(
    private val predicateEvaluator: PredicateEvaluator
) {
    private val amountEvaluator: DynamicAmountEvaluator = predicateEvaluator.amounts

    /**
     * Validate all targets for a spell/ability against their requirements.
     *
     * @param state The current game state
     * @param targets The chosen targets
     * @param requirements The target requirements from the card definition
     * @param casterId The player casting the spell
     * @param sourceColors Colors of the source spell/ability (for protection checks)
     * @return Error message if any target is invalid, null if all targets are valid
     */
    fun validateTargets(
        state: GameState,
        targets: List<ChosenTarget>,
        requirements: List<TargetRequirement>,
        casterId: EntityId,
        sourceColors: Set<Color> = emptySet(),
        sourceSubtypes: Set<String> = emptySet(),
        sourceId: EntityId? = null,
        xValue: Int? = null,
        /**
         * Whether the thing doing the targeting is a spell or an ability (CR 115.6). Deliberately
         * has **no default**: a permissive default would silently under-apply a spells-only
         * restriction (Lurker), and a strict one would wrongly block abilities, so every call site
         * is made to say which it is.
         */
        targetingSourceType: TargetingSourceType,
        retainedTargetIndices: Set<Int>? = null,
        /** How many of [targets] each requirement owns, when the announcer said so; see [bindTargetGroups]. */
        groupCounts: List<Int>? = null
    ): String? = bindTargetGroups(
        state, targets, requirements, casterId, sourceColors, sourceSubtypes, sourceId, xValue,
        targetingSourceType, retainedTargetIndices, groupCounts
    ).error

    /**
     * How many of a flat target list each requirement owns, and whether that binding is legal.
     *
     * Each requirement is one instance of the word "target" (CR 601.2c), and the announced targets
     * arrive as one list, requirement after requirement. A group that may hold fewer than its
     * maximum ("up to two target creatures") makes that list ambiguous: one creature and an opponent
     * is a short creature group followed by the opponent, not two creature slots. [explicitCounts]
     * is the announcer's own split and is taken as given when it has one count per requirement. Without it the groups fill greedily —
     * every group as full as it can be, the historical reading — and only when that reading is
     * illegal are the other splits tried, earlier groups fullest first, the first legal one winning.
     *
     * The returned counts are what the stack object records: narrowing each requirement to its
     * count (`withCount`) is what keeps every later `req.count` walk over the flat list — named
     * targets, the 608.2b re-check, splice slices, copies — on the right slots.
     */
    fun bindTargetGroups(
        state: GameState,
        targets: List<ChosenTarget>,
        requirements: List<TargetRequirement>,
        casterId: EntityId,
        sourceColors: Set<Color> = emptySet(),
        sourceSubtypes: Set<String> = emptySet(),
        sourceId: EntityId? = null,
        xValue: Int? = null,
        targetingSourceType: TargetingSourceType,
        retainedTargetIndices: Set<Int>? = null,
        explicitCounts: List<Int>? = null,
        /**
         * The optional cost a cast declared and how many times (CR 601.2b) — announced before
         * targets, so a count reading `CastChoice(slot)` ("another target for each time this spell
         * was kicked") is bound by it while the spell doesn't exist yet.
         */
        declaredCostSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
        declaredCostTimes: Int = 1,
    ): TargetGroupBinding {
        if (requirements.isEmpty()) return TargetGroupBinding(emptyList(), null)
        val bounds = requirements.map {
            countBounds(state, it, casterId, sourceId, xValue, retainedTargetIndices, declaredCostSlot, declaredCostTimes)
        }
        val maxCounts = bounds.map { it.max }
        val minCounts = bounds.map { it.min }
        fun check(counts: List<Int>) = validateGroups(
            state, targets, requirements, counts, minCounts, casterId, sourceColors, sourceSubtypes, sourceId, xValue,
            targetingSourceType, retainedTargetIndices
        )
        // Counts for a different requirement list (a client that saw the targets grouped another
        // way) say nothing about this one; the split is inferred instead, and still fully validated.
        if (explicitCounts != null && explicitCounts.size == requirements.size) {
            val shapeError = when {
                // Each count is bounded before summing so client-supplied values can't wrap the sum.
                explicitCounts.any { it < 0 || it > targets.size } || explicitCounts.sum() != targets.size ->
                    "Target groups don't match the chosen targets"
                else -> requirements.indices.firstNotNullOfOrNull { i ->
                    when {
                        explicitCounts[i] < 0 || explicitCounts[i] > maxCounts[i] -> "Too many targets for ${requirements[i].description}"
                        explicitCounts[i] < minCounts[i] -> "Not enough targets for ${requirements[i].description}"
                        else -> null
                    }
                }
            }
            return TargetGroupBinding(explicitCounts, shapeError ?: check(explicitCounts))
        }
        var left = targets.size
        val greedy = maxCounts.map { max -> minOf(max, left).also { left -= it } }
        if (left > 0) return TargetGroupBinding(greedy, "Too many targets for ${requirements.first().description}")
        val greedyError = check(greedy) ?: return TargetGroupBinding(greedy, null)
        val alternative = splits(minCounts, maxCounts, targets.size)
            .take(MAX_TARGET_GROUP_SPLITS)
            .firstOrNull { it != greedy && check(it) == null }
        return alternative?.let { TargetGroupBinding(it, null) } ?: TargetGroupBinding(greedy, greedyError)
    }

    /** Every split of [total] targets into groups within [mins]..[maxes], earlier groups fullest first. */
    private fun splits(mins: List<Int>, maxes: List<Int>, total: Int, index: Int = 0): Sequence<List<Int>> = sequence {
        if (index == mins.size) {
            if (total == 0) yield(emptyList())
            return@sequence
        }
        val restMin = mins.drop(index + 1).sum()
        for (count in minOf(maxes[index], total - restMin) downTo mins[index]) {
            for (rest in splits(mins, maxes, total - count, index + 1)) yield(listOf(count) + rest)
        }
    }

    /** One requirement's resolved minimum and maximum target count. */
    private data class CountBounds(val min: Int, val max: Int)

    // For a requirement with a dynamicMaxCount (TargetObject, AnyTarget), the resolved dynamic value clamps the
    // per-req max count (the static `count` field is just a placeholder). XValue is
    // threaded via the chosen [xValue]; every other DynamicAmount is evaluated against
    // board state here, mirroring TriggerProcessor.snapshotDynamicCount — so a cast-time
    // spell with e.g. `dynamicMaxCount = Count(...)` caps correctly instead of falling
    // back to the static placeholder. A dynamicMinCount is resolved the same way: "X target
    // creatures" requires exactly the announced X (CR 601.2c), so fewer is "Not enough targets".
    // An explicit `dynamicMaxCount` outranks the `unlimited` flag. `unlimited` means "no
    // *static* upper bound" — it is the count the author didn't write down — whereas a
    // dynamic cap is a bound the author did write down and is simply not knowable until
    // cast time. Grove's Bounty needs both: "any number of target creatures you control"
    // with X counters to hand out, where CR 601.2d still forbids declaring more targets
    // than there are counters. Checking `unlimited` first would drop that cap on the floor.
    // A re-check of already-chosen targets (copy, change of targets) keeps the bound counts:
    // once determined, the number of targets doesn't change (CR 601.2c).
    private fun countBounds(
        state: GameState,
        req: TargetRequirement,
        casterId: EntityId,
        sourceId: EntityId?,
        xValue: Int?,
        retainedTargetIndices: Set<Int>?,
        declaredCostSlot: com.wingedsheep.sdk.scripting.ChoiceSlot?,
        declaredCostTimes: Int,
    ): CountBounds {
        if (retainedTargetIndices != null) return CountBounds(req.effectiveMinCount, req.count)
        if (DynamicTargetCount.objectOf(req)?.ownerDistribution != null) {
            val candidates = com.wingedsheep.engine.handlers.TargetFinder(predicateEvaluator).findLegalTargets(
                state, req, casterId, sourceId)
            val distributed = OwnerTargetDistribution.bounds(state, req, candidates)!!
            return CountBounds(distributed.min, distributed.max ?: 0)
        }
        val unboundedFallback = if (req.unlimited) Int.MAX_VALUE else req.count
        val bounds = DynamicTargetCount.bounds(req, xValue) { amount ->
            amountEvaluator.evaluate(state, amount, EffectContext(sourceId = sourceId, controllerId = casterId, xValue = xValue,
                declaredCostSlot = declaredCostSlot, declaredCostTimes = declaredCostTimes))
        }
        return CountBounds(bounds.min, bounds.max ?: unboundedFallback)
    }

    /** Validate one binding of [targets] to [requirements], [counts] targets per requirement. */
    private fun validateGroups(
        state: GameState,
        targets: List<ChosenTarget>,
        requirements: List<TargetRequirement>,
        counts: List<Int>,
        minCounts: List<Int>,
        casterId: EntityId,
        sourceColors: Set<Color>,
        sourceSubtypes: Set<String>,
        sourceId: EntityId?,
        xValue: Int?,
        targetingSourceType: TargetingSourceType,
        retainedTargetIndices: Set<Int>?
    ): String? {
        val starts = counts.runningFold(0, Int::plus)
        val namedTargets = EffectContext.buildNamedTargets(
            requirements.mapIndexed { i, req -> req.withCount(counts[i]) }, targets,
        )
        for ((index, requirement) in requirements.withIndex()) {
            val startIdx = starts[index]
            val endIdx = starts[index + 1]
            val targetsForReq = targets.subList(startIdx, endIdx)

            // Check minimum targets
            if (targetsForReq.size < minCounts[index]) {
                return "Not enough targets for ${requirement.description}"
            }

            // Validate each target against the requirement
            for ((offset, target) in targetsForReq.withIndex()) {
                if (retainedTargetIndices?.contains(startIdx + offset) == true) continue
                val error = validateSingleTarget(state, target, requirement, casterId, sourceColors, sourceSubtypes, sourceId, xValue, targets, targetingSourceType, namedTargets)
                if (error != null) return error
            }

            // "Two/X target ..." — the same object or player can't be chosen more than once for a
            // single instance of the word "target" (CR 601.2c; applies to abilities via 602.2b).
            // Cross-requirement duplicates are a different "target" instance and stay legal by
            // default — that distinctness is opt-in via TargetOther below.
            if (targetsForReq.size > 1 && targetsForReq.distinct().size != targetsForReq.size) {
                return "The same target can't be chosen more than once for ${requirement.description}"
            }

            // "Another target" — must differ from any earlier target chosen for this same cast
            if (requirement is TargetOther) {
                val priorTargets = targets.subList(0, startIdx.coerceAtMost(targets.size))
                for (target in targetsForReq) {
                    if (priorTargets.any { it == target }) {
                        return "Target must be different from the other chosen targets"
                    }
                }
            }

            // Unchanged groups may already be illegal; choosing new targets does not repair them.
            if (retainedTargetIndices != null && (startIdx until endIdx).all { it in retainedTargetIndices }) continue

            // "... controlled by the same player" — every chosen target for this requirement
            // must share a controller (Rule uses current control; projected state respects
            // control-changing effects). No-op for single-target requirements.
            if (requirement is TargetObject && requirement.sameController && targetsForReq.size > 1) {
                val projected = state.projectedState
                val controllers = targetsForReq.mapNotNull { target ->
                    (target as? ChosenTarget.Permanent)?.let { perm ->
                        projected.getController(perm.entityId)
                            ?: state.getEntity(perm.entityId)?.get<ControllerComponent>()?.playerId
                    }
                }
                if (controllers.toSet().size > 1) {
                    return "Targets must be controlled by the same player"
                }
            }

            if (DynamicTargetCount.objectOf(requirement)?.ownerDistribution != null &&
                !OwnerTargetDistribution.isSatisfied(state, requirement, targetsForReq.map { it.toEntityId() })) {
                return "Targets must come from different owner groups"
            }
            val numericProperty = (requirement as? TargetObject)?.sameNumericProperty
            if (numericProperty != null) {
                val ids = targetsForReq.map { it.toEntityId() }
                if (!NumericTargetEquality.isSatisfied(state, ids, numericProperty)) {
                    return "Targets must have equal ${numericProperty.description}"
                }
            }

            // "... from a single graveyard" — every chosen card target for this requirement
            // must share an owner (CR uses the graveyard's owner). No-op for single-target
            // requirements and for non-card targets.
            if (requirement is TargetObject && requirement.sameOwner && targetsForReq.size > 1) {
                val owners = targetsForReq.mapNotNull { target ->
                    (target as? ChosenTarget.Card)?.ownerId
                }
                if (owners.toSet().size > 1) {
                    return "Targets must be from a single graveyard"
                }
            }

            // "... that share a creature type" — every chosen target must hold at least one
            // creature type in common with all the others. A permanent (Secret Tunnel) reads its
            // projected subtypes, so granted/changed types count; a card in another zone (Unbury's
            // "two target creature cards that share a creature type", Aphetto Dredging) reads its
            // printed creature types, and a changeling card has every one of them (CR 702.73a).
            // No-op for single-target requirements; a target with no creature types can never
            // share, so the set is rejected.
            if (requirement is TargetObject && requirement.sameCreatureType && targetsForReq.size > 1) {
                val subtypeSets = targetsForReq.map { target ->
                    when (target) {
                        is ChosenTarget.Permanent -> CreatureTypeTargets.typesOf(state, target.entityId)
                        is ChosenTarget.Card -> CreatureTypeTargets.typesOf(state, target.cardId)
                        else -> emptySet()
                    }
                }
                val shared = subtypeSets.reduce { acc, next -> acc intersect next }
                if (shared.isEmpty()) {
                    return "Targets must share a creature type"
                }
            }

            // "... that share no creature types" (Rivals' Duel) — the pairwise inverse: no two
            // chosen targets may hold a creature type in common, read the same way. CR 601.2c.
            if (requirement is TargetObject && requirement.noSharedCreatureType && targetsForReq.size > 1) {
                val ids = targetsForReq.mapNotNull { target ->
                    (target as? ChosenTarget.Permanent)?.entityId ?: (target as? ChosenTarget.Card)?.cardId
                }
                if (!CreatureTypeTargets.shareNone(state, ids)) {
                    return "Targets must share no creature types"
                }
            }

            // "... that share a card type" — every chosen permanent target must hold at least one
            // *card type* (CR 205.2a) in common with all the others (Burglar's Plot). Projected
            // types, so an animated land counts as a creature; supertypes are sieved out, so two
            // legendary permanents don't qualify by both being legendary. No-op for single-target
            // requirements; a target off the battlefield contributes nothing and rejects the set.
            if (requirement is TargetObject && requirement.sameCardType && targetsForReq.size > 1) {
                val projected = state.projectedState
                val typeSets = targetsForReq.map { target ->
                    (target as? ChosenTarget.Permanent)
                        ?.takeIf { it.entityId in state.getBattlefield() }
                        ?.let { perm -> projected.getTypes(perm.entityId).filterTo(mutableSetOf()) { it in CARD_TYPE_NAMES } }
                        ?: emptySet()
                }
                val shared = typeSets.reduce { acc, next -> acc intersect next }
                if (shared.isEmpty()) {
                    return "Targets must share a card type"
                }
            }

            // "... with total mana value / power N or less" — the summed value of the chosen targets
            // may not exceed the resolved cap (Fire Lord Sozin's "total mana value X or less", XValue
            // resolving against the paid [xValue]; Nethroi's "total power 10 or less"). CR 601.2c.
            // Cards and permanents count their current value; players add 0.
            val totalCap = (requirement as? TargetObject)?.totalAtMost
            if (totalCap != null && targetsForReq.isNotEmpty()) {
                val cap = TotalCaps.resolve(
                    state, totalCap, amountEvaluator,
                    EffectContext(sourceId = sourceId, controllerId = casterId, xValue = xValue)
                ) ?: Int.MAX_VALUE
                val total = targetsForReq.sumOf { target ->
                    when (target) {
                        is ChosenTarget.Card -> TotalCaps.valueOf(state, target.cardId, totalCap.property)
                        is ChosenTarget.Permanent -> TotalCaps.valueOf(state, target.entityId, totalCap.property)
                        else -> 0
                    }
                }
                if (total > cap) {
                    return "Targets must have total ${totalCap.property.description} $cap or less"
                }
            }

            // "... with different names" — no two chosen targets for this requirement may share a
            // name (Behold the Sinister Six!: "up to six target creature cards with different
            // names"). CR 601.2c. Grouped by projected name on the battlefield, base card name in
            // other zones (graveyard cards aren't projected).
            if (requirement is TargetObject && requirement.differentNames && targetsForReq.size > 1) {
                val names = targetsForReq.map { target ->
                    val id = (target as? ChosenTarget.Permanent)?.entityId
                        ?: (target as? ChosenTarget.Card)?.cardId
                    id?.let {
                        state.projectedState.getName(it) ?: state.getEntity(it)?.get<CardComponent>()?.name
                    }
                }
                if (names.size != names.toSet().size) {
                    return "Targets must have different names"
                }
            }

            // "... with different mana values" — no two chosen targets for this requirement may
            // share a value of the property (Long Rest). CR 601.2c.
            val differentProperty = (requirement as? TargetObject)?.differentNumericProperty
            if (differentProperty != null && targetsForReq.size > 1) {
                val ids = targetsForReq.map { it.toEntityId() }
                if (!NumericTargetEquality.isDistinct(state, ids, differentProperty)) {
                    return "Targets must have different ${differentProperty.pluralDescription}"
                }
            }

            // "For each other player, ... up to one target creature that player controls" — no two
            // chosen targets for this requirement may share a controller (Kaya, Spirits' Justice).
            // CR 601.2c. Read from projected state so a control-change effect is respected.
            if (requirement is TargetObject && requirement.differentControllers && targetsForReq.size > 1) {
                val controllers = targetsForReq.map { target ->
                    (target as? ChosenTarget.Permanent)?.entityId?.let { id ->
                        state.projectedState.getController(id)
                            ?: state.getEntity(id)?.get<ControllerComponent>()?.playerId
                    }
                }
                if (controllers.size != controllers.toSet().size) {
                    return "Targets must be controlled by different players"
                }
            }

            // "Up to one target ... of each card type / color" — each chosen object must fill a
            // different slot it qualifies for (Uldaros Theorix, Rogues' Gallery). CR 115.3. Checked
            // for a single target too: a colourless card has no colour slot to fill.
            if (OnePerCategoryTargets.applies(requirement) && targetsForReq.isNotEmpty()) {
                val ids = targetsForReq.mapNotNull { target ->
                    (target as? ChosenTarget.Permanent)?.entityId ?: (target as? ChosenTarget.Card)?.cardId
                }
                if (!OnePerCategoryTargets.isSatisfied(state, requirement, ids)) {
                    val category = if ((requirement as TargetObject).onePerColor) "color" else "card type"
                    return "Targets must be at most one of each $category"
                }
            }
        }

        return null
    }

    /** One [TargetValidator.bindTargetGroups] answer: the per-requirement counts, and why they're illegal if they are. */
    data class TargetGroupBinding(val counts: List<Int>, val error: String?)

    companion object {
        /** A bound on the splits tried for one announcement; real spells have a handful of target words. */
        private const val MAX_TARGET_GROUP_SPLITS = 512

        /**
         * Whether every group has one possible size, so a flat list binds only one way and
         * [bindTargetGroups] would hand back the printed counts unchanged.
         */
        fun hasFixedGroups(requirements: List<TargetRequirement>): Boolean = requirements.all {
            !it.unlimited && it.effectiveMinCount == it.count && it.dynamicMaxCount == null &&
                DynamicTargetCount.objectOf(it)?.ownerDistribution == null
        }
    }

    /**
     * Validate a single target against a requirement.
     */
    internal fun validateSingleTarget(
        state: GameState,
        target: ChosenTarget,
        requirement: TargetRequirement,
        casterId: EntityId,
        sourceColors: Set<Color> = emptySet(),
        sourceSubtypes: Set<String> = emptySet(),
        sourceId: EntityId? = null,
        xValue: Int? = null,
        allTargets: List<ChosenTarget> = emptyList(),
        targetingSourceType: TargetingSourceType = TargetingSourceType.ANY,
        namedTargets: Map<String, ChosenTarget> = emptyMap()
    ): String? {
        if ((target is ChosenTarget.Player || target is ChosenTarget.Permanent) &&
            UntargetableByRules.targetingProhibited(state, targetingSourceType, sourceId)) {
            return "This action can't target players or permanents this turn"
        }
        // A separately-chosen player target (target index 0 for "target player's graveyard"
        // spells) — lets a later requirement's filter resolve `OwnedByTargetPlayer` /
        // `ControlledByTargetPlayer` against the player already chosen for this same cast
        // (Drafna's Restoration, Hurkyl's-Recall-family relational predicates).
        val chosenPlayerTarget = allTargets.firstNotNullOfOrNull { (it as? ChosenTarget.Player)?.playerId }
        val error = when (requirement) {
            is TargetPlayer -> validatePlayerTarget(state, target, requirement, casterId, sourceId)
            is TargetOpponent -> validateOpponentTarget(state, target, requirement, casterId, sourceId)
            is AnyTarget -> {
                val baseError = validateAnyTarget(state, target, casterId)
                val entityId = when (target) {
                    is ChosenTarget.Player -> target.playerId
                    is ChosenTarget.Permanent -> target.entityId
                    else -> null
                }
                if (baseError != null) baseError
                else if (entityId == null || !predicateEvaluator.matches(
                        state, state.projectedState, entityId, requirement.filter,
                        PredicateContext(controllerId = casterId, sourceId = sourceId, xValue = xValue)
                    )) "Target does not match ${requirement.description}"
                else null
            }
            is TargetCreatureOrPlayer -> validateCreatureOrPlayerTarget(state, target, casterId)
            is TargetPermanentOrPlayer ->
                validatePermanentOrPlayerTarget(state, target, requirement, casterId, sourceId, xValue, chosenPlayerTarget)
            is TargetOpponentOrPlaneswalker -> validateOpponentOrPlaneswalkerTarget(state, target, casterId)
            is TargetPlayerOrPlaneswalker -> validatePlayerOrPlaneswalkerTarget(state, target, casterId)
            is TargetCreatureOrPlaneswalker -> validateCreatureOrPlaneswalkerTarget(state, target)
            is TargetSpellOrPermanent -> validateSpellOrPermanentTarget(state, target, requirement, casterId, sourceId, xValue)
            is TargetObject -> validateObjectTarget(state, target, requirement.filter, casterId, sourceId, xValue, chosenPlayerTarget,
                PredicateContext(controllerId = casterId, sourceId = sourceId, xValue = xValue,
                    targets = allTargets, namedTargets = namedTargets, targetPlayerId = chosenPlayerTarget))
            is TargetOther -> validateSingleTarget(state, target, requirement.baseRequirement, casterId, sourceColors, sourceSubtypes, sourceId, xValue, allTargets, targetingSourceType, namedTargets)
        }
        if (error != null) return error

        // Check player-level protection, e.g. The One Ring's "protection from everything" (Rule 702.16),
        // and "hexproof from [quality]" (Veil of Summer, Rule 702.11d): both depend on the source.
        if (target is ChosenTarget.Player) {
            if (PlayerProtectionRules.isProtectedFromSource(state, target.playerId, sourceId, casterId, predicateEvaluator = predicateEvaluator)) {
                return "Target player has protection from this source"
            }
            if (PlayerProtectionRules.hasHexproofFromSource(state, target.playerId, sourceId, casterId, predicateEvaluator = predicateEvaluator)) {
                return "Target player has hexproof from this source"
            }
        }

        // Check hexproof and shroud on permanent targets (Rule 702.11, 702.18)
        val hexproofShroudError = checkHexproofAndShroud(state, target, casterId)
        if (hexproofShroudError != null) return hexproofShroudError

        // "Can't be the target of spells unless ..." (Lurker) — spells only, so an ability may
        // still target it either way.
        val spellTargetingError = checkCantBeTargetedBySpells(state, target, targetingSourceType)
        if (spellTargetingError != null) return spellTargetingError

        // CantBeTargetedBy (Tetsuo Umezawa) — read against the face being cast.
        if (target is ChosenTarget.Permanent) {
            UntargetableByRules.targetingError(
                state, target.entityId, sourceId, targetingSourceType, requirement, sourceSubtypes.ifEmpty { null },
                sourceColors.mapTo(mutableSetOf()) { it.name }
            )?.let { return it }
        }

        // "Can't be the target of abilities from <card type> sources [your opponents control]"
        // (Artifact Ward; Species 8472) — abilities only, keyed on the source's card type.
        if (target is ChosenTarget.Permanent &&
            SourceTypeTargeting.cantBeTargetedBySourceTypeAbility(
                state, target.entityId, sourceId, casterId, targetingSourceType
            )
        ) {
            val cardName = state.getEntity(target.entityId)?.get<CardComponent>()?.name ?: "That permanent"
            return "$cardName can't be the target of abilities from this source"
        }

        // "Can't be the target of abilities your opponents control" (Shanna, Sisay's Legacy)
        if (target is ChosenTarget.Permanent &&
            SourceTypeTargeting.cantBeTargetedByOpponentAbility(
                state, target.entityId, sourceId, casterId, targetingSourceType, predicateEvaluator
            )
        ) {
            val cardName = state.getEntity(target.entityId)?.get<CardComponent>()?.name ?: "That permanent"
            return "$cardName can't be the target of abilities your opponents control"
        }

        // CardsInZonesCantBeTargeted (Ground Seal; Tomik) — an object in a locked zone.
        val lockableId = when (target) {
            is ChosenTarget.Card -> target.cardId
            is ChosenTarget.Permanent -> target.entityId
            else -> null
        }
        if (lockableId != null) {
            UntargetableByRules.zoneLockError(
                state, lockableId, casterId, predicateEvaluator, sourceId, targetingSourceType
            )?.let { return it }
        }

        // Check hexproof from a quality — color, non-color, card type (Rule 702.11d)
        val hexproofError = checkHexproofFrom(state, target, casterId, sourceColors, sourceId)
        if (hexproofError != null) return hexproofError

        // Protection / hexproof from a kind of source — spells, permanents cast this turn,
        // activated or triggered abilities, a mana-value parity (Emrakul, the World Anew; Volatile
        // Stormdrake; Lavabrink Venturer). A spell's announced X counts toward its mana value.
        if (target is ChosenTarget.Permanent) {
            SourceKindProtection.targetingError(
                state, target.entityId, sourceId, casterId, targetingSourceType, predicateEvaluator, xValue
            )?.let { return it }
        }

        // Check protection from each opponent (Rule 702.16e)
        val protectionFromOpponentError = checkProtectionFromEachOpponent(state, target, casterId)
        if (protectionFromOpponentError != null) return protectionFromOpponentError

        // Protection from a card type your opponents control (Crypsis)
        if (target is ChosenTarget.Permanent) {
            OpponentCardTypeProtection.targetingError(state, target.entityId, sourceId, casterId)?.let { return it }
        }

        // Check protection from a subtype or supertype, e.g. "protection from Goblins",
        // "protection from God creatures" (Rule 702.16)
        val protectionFromTypeError = checkProtectionFromTypeQuality(state, target, sourceId, sourceSubtypes)
        if (protectionFromTypeError != null) return protectionFromTypeError

        // Check protection from card type, e.g. "protection from instants and from sorceries"
        // (Rule 702.16). Sword of Wealth and Power.
        val protectionFromCardTypeError = checkProtectionFromCardType(state, target, sourceId)
        if (protectionFromCardTypeError != null) return protectionFromCardTypeError

        // "Can't be enchanted" (CR 303.4): an Aura can't legally target a permanent with the
        // CANT_BE_ENCHANTED restriction (Guardian Beast). Only applies when the source is an Aura.
        val cantBeEnchantedError = checkCantBeEnchanted(state, target, sourceId, targetingSourceType)
        if (cantBeEnchantedError != null) return cantBeEnchantedError

        // Check protection from color and creature subtype (Rule 702.16)
        return checkProtection(state, target, sourceColors, sourceSubtypes, sourceKnown = sourceId != null && state.getEntity(sourceId) != null)
    }

    /** Host-side enchantment prohibitions restrict Aura spells, rather than abilities of Auras. */
    private fun checkCantBeEnchanted(
        state: GameState,
        target: ChosenTarget,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType
    ): String? {
        if (targetingSourceType != TargetingSourceType.SPELL) return null
        val sourceIsAura = sourceId
            ?.let { state.getEntity(it)?.get<CardComponent>()?.typeLine?.isAura }
            ?: false
        if (!sourceIsAura || sourceId in state.getBattlefield()) return null
        val targetId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        return if (!com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostAllowsAura(
                state, state.projectedState, predicateEvaluator, sourceId, targetId)) {
            "That permanent can't be enchanted"
        } else null
    }

    /**
     * Check if a target has protection from one of the source's subtypes or supertypes, optionally
     * narrowed to a card type ("protection from God creatures"). Subtypes are the caller's (the
     * face being cast); supertypes and card types are projected on the battlefield, the card's
     * elsewhere.
     */
    private fun checkProtectionFromTypeQuality(
        state: GameState,
        target: ChosenTarget,
        sourceId: EntityId?,
        sourceSubtypes: Set<String>
    ): String? {
        val entityId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        if (entityId !in state.getBattlefield()) return null
        val projected = state.projectedState
        val onBattlefield = sourceId != null && sourceId in state.getBattlefield()
        val typeLine = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.typeLine }
        val supertypes = if (onBattlefield) projected.getSupertypes(sourceId)
            else typeLine?.supertypes?.map { it.name }.orEmpty()
        val cardTypes = if (onBattlefield) projected.getTypes(sourceId)
            else typeLine?.cardTypes?.map { it.name }.orEmpty()
        val quality = TypeQualityProtection.matchedQuality(projected, entityId, sourceSubtypes, supertypes, cardTypes)
            ?: return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
        return "$cardName has protection from $quality"
    }

    /**
     * Check if a target has protection from one of the source's card types
     * (e.g. "protection from instants and from sorceries"). Format:
     * PROTECTION_FROM_CARDTYPE_<CARDTYPE>.
     *
     * The source's card types are read from its [CardComponent.typeLine] directly (not the
     * projected state), because the source is typically an instant/sorcery spell on the stack —
     * which the layer projector does not project. Card types of a spell aren't changed by
     * continuous effects in the cases this guards, so the printed type line is authoritative here.
     */
    private fun checkProtectionFromCardType(
        state: GameState,
        target: ChosenTarget,
        sourceId: EntityId?
    ): String? {
        if (sourceId == null) return null
        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            else -> return null
        }
        if (entityId !in state.getBattlefield()) return null

        val sourceCardTypes = state.getEntity(sourceId)
            ?.get<CardComponent>()?.typeLine?.cardTypes ?: return null
        val projected = state.projectedState
        for (cardType in sourceCardTypes) {
            if (projected.hasKeyword(entityId, "PROTECTION_FROM_CARDTYPE_${cardType.name}")) {
                val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
                return "$cardName has protection from ${cardType.displayName.lowercase()}s"
            }
        }
        return null
    }

    /**
     * Check if a permanent target has hexproof or shroud.
     * Hexproof prevents opponents from targeting; shroud prevents all targeting.
     */
    private fun checkHexproofAndShroud(
        state: GameState,
        target: ChosenTarget,
        casterId: EntityId
    ): String? {
        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            else -> return null
        }

        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState

        if (HexproofSuppression.shroudStops(state, projected, entityId, casterId, predicateEvaluator)) {
            val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
            return "$cardName has shroud"
        }
        if (projected.hasKeyword(entityId, Keyword.HEXPROOF) &&
            HexproofSuppression.hexproofStops(state, projected, entityId, casterId, predicateEvaluator)
        ) {
            val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
            return "$cardName has hexproof"
        }
        return null
    }

    /**
     * [AbilityFlag.CANT_BE_TARGETED_BY_SPELLS]: the target can't be the target of *spells* (Lurker).
     *
     * Only spells are restricted, which is why [TargetingSourceType] has to reach this far —
     * `Keyword.SHROUD` would also lock out abilities. An ANY-typed caller (a path that hasn't said
     * what it is) is treated as not-a-spell, so the restriction is never applied on a guess.
     *
     * The *conditional* wording ("unless it attacked or blocked this turn") is not handled here:
     * the card grants this flag through a `ConditionalStaticAbility`, so the projector has already
     * decided whether the creature has it right now. Reading projected state keeps this check a
     * single lookup with no registry and no condition evaluation.
     */
    private fun checkCantBeTargetedBySpells(
        state: GameState,
        target: ChosenTarget,
        targetingSourceType: TargetingSourceType
    ): String? {
        if (targetingSourceType != TargetingSourceType.SPELL) return null
        val entityId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        if (entityId !in state.getBattlefield()) return null
        if (!state.projectedState.hasKeyword(entityId, AbilityFlag.CANT_BE_TARGETED_BY_SPELLS)) return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "That permanent"
        return "$cardName can't be the target of spells"
    }

    /**
     * Check if a target has "hexproof from [quality]" matching the source — a color ("hexproof
     * from white"), monocolored/multicolored, a non-color ("nongreen", colorless sources included)
     * or a card type ("hexproof from instants"). CR 702.11d: it only blocks *opponents*, and
     * hexproof-suppressing effects turn it off for the caster. The quality match itself is the
     * shared [HexproofFromRules]; the source's card types resolve as for protection-from-card-type.
     */
    private fun checkHexproofFrom(
        state: GameState,
        target: ChosenTarget,
        casterId: EntityId,
        sourceColors: Set<Color>,
        sourceId: EntityId?
    ): String? {
        val entityId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState
        if (!HexproofSuppression.hexproofStops(state, projected, entityId, casterId, predicateEvaluator)) return null

        val quality = HexproofFromRules.blockingQuality(
            projected,
            entityId,
            sourceColors = sourceColors.mapTo(mutableSetOf()) { it.name },
            sourceCardTypes = sourceId?.let { SourceTypeTargeting.sourceCardTypes(state, it) }.orEmpty(),
            sourceKnown = sourceId != null && state.getEntity(sourceId) != null
        ) ?: return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
        return "$cardName has hexproof from $quality"
    }

    /**
     * Check if a target has protection from each of the controller's opponents (Rule 702.16e).
     * Prevents being targeted by any spell or ability controlled by an opponent of the target's controller.
     */
    private fun checkProtectionFromEachOpponent(
        state: GameState,
        target: ChosenTarget,
        casterId: EntityId
    ): String? {
        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            else -> return null
        }
        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState
        if (!projected.hasKeyword(entityId, "PROTECTION_FROM_EACH_OPPONENT")) return null

        val entityController = projected.getController(entityId)
            ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId
        if (entityController == null || !state.isOpponentOf(casterId, entityController)) return null

        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
        return "$cardName has protection from each of your opponents"
    }

    /**
     * Check if a target has protection from any of the source's colors or creature subtypes.
     * Returns an error message if the target is protected, null otherwise.
     */
    private fun checkProtection(
        state: GameState,
        target: ChosenTarget,
        sourceColors: Set<Color>,
        sourceSubtypes: Set<String> = emptySet(),
        sourceKnown: Boolean = false
    ): String? {
        // A known source with no colors is colorless (CR 105.2c) and still meets protection from colorless.
        if (sourceColors.isEmpty() && sourceSubtypes.isEmpty() && !sourceKnown) return null

        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            is ChosenTarget.Player -> return null  // Protection on players is handled separately
            else -> return null
        }

        // Only check permanents on the battlefield
        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState
        if (sourceKnown || sourceColors.isNotEmpty()) {
            ColorProtection.matchedQuality(projected, entityId, sourceColors.map { it.name })?.let { quality ->
                val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
                return "$cardName has protection from ${ColorProtection.describe(quality)}"
            }
        }
        return null
    }

    private fun validatePermanentTarget(
        state: GameState,
        target: ChosenTarget,
        filter: TargetFilter,
        casterId: EntityId,
        sourceId: EntityId? = null,
        xValue: Int? = null,
        targetContext: PredicateContext? = null
    ): String? {
        if (target !is ChosenTarget.Permanent) {
            return "Target must be a permanent"
        }

        state.getEntity(target.entityId)
            ?: return "Target not found"

        // Check if target is on the battlefield
        if (target.entityId !in state.getBattlefield()) {
            return "Target must be on the battlefield"
        }

        // "Another target …" — the source itself is not a legal target. Mirrors the same guard
        // in validateGraveyardTarget; enumeration also honors excludeSelf, but direct submission
        // must be rejected here too (Braided Net's "another target nonland permanent").
        if (filter.excludeSelf && sourceId != null && target.entityId == sourceId) {
            return "Target must be another permanent"
        }

        // Use unified filter with projection (face-down creatures have CMC 0 per Rule 708.2)
        val projected = state.projectedState
        val predicateContext = targetContext ?: PredicateContext(controllerId = casterId, sourceId = sourceId, xValue = xValue)
        val matches = predicateEvaluator.matches(state, projected, target.entityId, filter.baseFilter, predicateContext)
        if (!matches) {
            return "Target does not match filter: ${filter.description}"
        }
        return null
    }

    private fun validatePlayerTarget(
        state: GameState,
        target: ChosenTarget,
        requirement: TargetPlayer,
        casterId: EntityId,
        sourceId: EntityId?
    ): String? {
        if (target !is ChosenTarget.Player) {
            return "Target must be a player"
        }
        if (!state.hasEntity(target.playerId)) {
            return "Target player not found"
        }
        if (playerHasShroud(state, target.playerId)) {
            return "Target player has shroud"
        }
        if (playerHasHexproofAgainst(state, target.playerId, casterId)) {
            return "Target player has hexproof"
        }
        // CR 608.2b: a target illegal at resolution is removed. Re-checking the restriction
        // here covers both cast-time validation and the resolution-time re-validation.
        if (!PlayerTargetRestriction.isSatisfied(state, requirement.restriction, target.playerId, casterId, sourceId, predicateEvaluator = predicateEvaluator)) {
            return "Target player does not match: ${requirement.description}"
        }
        return null
    }

    private fun validateOpponentTarget(
        state: GameState,
        target: ChosenTarget,
        requirement: TargetOpponent,
        casterId: EntityId,
        sourceId: EntityId?
    ): String? {
        if (target !is ChosenTarget.Player) {
            return "Target must be a player"
        }
        if (!state.hasEntity(target.playerId)) {
            return "Target player not found"
        }
        if (!state.isOpponentOf(target.playerId, casterId)) {
            return "Target must be an opponent"
        }
        if (playerHasShroud(state, target.playerId)) {
            return "Target player has shroud"
        }
        if (playerHasHexproofAgainst(state, target.playerId, casterId)) {
            return "Target player has hexproof"
        }
        if (!PlayerTargetRestriction.isSatisfied(state, requirement.restriction, target.playerId, casterId, sourceId, predicateEvaluator = predicateEvaluator)) {
            return "Target player does not match: ${requirement.description}"
        }
        return null
    }

    private fun validateAnyTarget(state: GameState, target: ChosenTarget, casterId: EntityId): String? {
        return when (target) {
            is ChosenTarget.Player -> {
                if (!state.hasEntity(target.playerId)) "Target player not found"
                else if (playerHasShroud(state, target.playerId)) "Target player has shroud"
                else if (playerHasHexproofAgainst(state, target.playerId, casterId)) "Target player has hexproof"
                else null
            }
            is ChosenTarget.Permanent -> {
                val projected = state.projectedState
                if (target.entityId !in state.getBattlefield()) "Target not on battlefield"
                else if (!projected.isCreature(target.entityId) && !projected.isPlaneswalker(target.entityId) &&
                    !projected.isBattle(target.entityId)) "Target must be a creature, player, planeswalker, or battle"
                else null
            }
            else -> "Invalid target type"
        }
    }

    private fun validateCreatureOrPlayerTarget(state: GameState, target: ChosenTarget, casterId: EntityId): String? {
        return when (target) {
            is ChosenTarget.Player -> {
                if (!state.hasEntity(target.playerId)) "Target player not found"
                else if (playerHasShroud(state, target.playerId)) "Target player has shroud"
                else if (playerHasHexproofAgainst(state, target.playerId, casterId)) "Target player has hexproof"
                else null
            }
            is ChosenTarget.Permanent -> {
                val container = state.getEntity(target.entityId)
                    ?: return "Target not found"
                val cardComponent = container.get<CardComponent>()
                    ?: return "Target is not a card"
                // Face-down permanents are always creatures (Rule 708.2)
                if (!state.projectedState.isCreature(target.entityId) && !container.has<FaceDownComponent>()) {
                    return "Target must be a creature or player"
                }
                if (target.entityId !in state.getBattlefield()) {
                    return "Target must be on the battlefield"
                }
                null
            }
            else -> "Target must be a creature or player"
        }
    }

    /**
     * "Target permanent or player": a player target is validated exactly like [TargetPlayer], a
     * permanent target exactly like a [TargetObject] over the requirement's `permanentFilter`, so
     * neither half can drift from its single-kind counterpart.
     */
    private fun validatePermanentOrPlayerTarget(
        state: GameState,
        target: ChosenTarget,
        requirement: TargetPermanentOrPlayer,
        casterId: EntityId,
        sourceId: EntityId?,
        xValue: Int?,
        chosenPlayerTarget: EntityId?
    ): String? {
        return when (target) {
            is ChosenTarget.Player -> {
                if (!state.hasEntity(target.playerId)) "Target player not found"
                else if (requirement.opponentsOnly && !state.isOpponentOf(target.playerId, casterId))
                    "Target must be an opponent"
                else if (playerHasShroud(state, target.playerId)) "Target player has shroud"
                else if (playerHasHexproofAgainst(state, target.playerId, casterId)) "Target player has hexproof"
                else null
            }
            is ChosenTarget.Permanent ->
                validateObjectTarget(
                    state, target, requirement.permanentFilter, casterId, sourceId, xValue, chosenPlayerTarget
                )
            else -> "Target must be a ${requirement.permanentFilter.description} or " +
                if (requirement.opponentsOnly) "opponent" else "player"
        }
    }

    private fun validateOpponentOrPlaneswalkerTarget(state: GameState, target: ChosenTarget, casterId: EntityId): String? {
        return when (target) {
            is ChosenTarget.Player -> {
                if (!state.hasEntity(target.playerId)) "Target player not found"
                else if (!state.isOpponentOf(target.playerId, casterId)) "Target must be an opponent"
                else if (playerHasShroud(state, target.playerId)) "Target player has shroud"
                else if (playerHasHexproofAgainst(state, target.playerId, casterId)) "Target player has hexproof"
                else null
            }
            is ChosenTarget.Permanent -> {
                val container = state.getEntity(target.entityId)
                    ?: return "Target not found"
                val cardComponent = container.get<CardComponent>()
                    ?: return "Target is not a card"
                if (CardType.PLANESWALKER !in cardComponent.typeLine.cardTypes) {
                    return "Target must be an opponent or planeswalker"
                }
                if (target.entityId !in state.getBattlefield()) {
                    return "Target must be on the battlefield"
                }
                null
            }
            else -> "Target must be an opponent or planeswalker"
        }
    }

    private fun validatePlayerOrPlaneswalkerTarget(state: GameState, target: ChosenTarget, casterId: EntityId): String? {
        return when (target) {
            is ChosenTarget.Player -> {
                if (!state.hasEntity(target.playerId)) "Target player not found"
                else if (playerHasShroud(state, target.playerId)) "Target player has shroud"
                else if (playerHasHexproofAgainst(state, target.playerId, casterId)) "Target player has hexproof"
                else null
            }
            is ChosenTarget.Permanent -> {
                val container = state.getEntity(target.entityId)
                    ?: return "Target not found"
                val cardComponent = container.get<CardComponent>()
                    ?: return "Target is not a card"
                if (CardType.PLANESWALKER !in cardComponent.typeLine.cardTypes) {
                    return "Target must be a player or planeswalker"
                }
                if (target.entityId !in state.getBattlefield()) {
                    return "Target must be on the battlefield"
                }
                null
            }
            else -> "Target must be a player or planeswalker"
        }
    }

    private fun validateCreatureOrPlaneswalkerTarget(state: GameState, target: ChosenTarget): String? {
        if (target !is ChosenTarget.Permanent) {
            return "Target must be a creature or planeswalker"
        }
        val container = state.getEntity(target.entityId)
            ?: return "Target not found"
        val cardComponent = container.get<CardComponent>()
            ?: return "Target is not a card"
        val projected = state.projectedState
        val isPlaneswalker = projected.isPlaneswalker(target.entityId) ||
            CardType.PLANESWALKER in cardComponent.typeLine.cardTypes
        // Face-down permanents are always creatures (Rule 708.2)
        val isFaceDown = container.has<FaceDownComponent>()
        if (!projected.isCreature(target.entityId) && !isPlaneswalker && !isFaceDown) {
            return "Target must be a creature or planeswalker"
        }
        if (target.entityId !in state.getBattlefield()) {
            return "Target must be on the battlefield"
        }
        return null
    }

    private fun validateGraveyardTarget(
        state: GameState,
        target: ChosenTarget,
        filter: TargetFilter,
        casterId: EntityId,
        sourceId: EntityId? = null,
        xValue: Int? = null,
        targetPlayerId: EntityId? = null,
        targetContext: PredicateContext? = null
    ): String? {
        if (target !is ChosenTarget.Card) {
            return "Target must be a card in a graveyard"
        }
        if (target.zone != Zone.GRAVEYARD) {
            return "Target must be in a graveyard"
        }

        val zoneKey = ZoneKey(target.ownerId, Zone.GRAVEYARD)
        if (target.cardId !in state.getZone(zoneKey)) {
            return "Target not found in graveyard"
        }

        if (filter.excludeSelf && sourceId != null && target.cardId == sourceId) {
            return "Target must be another card"
        }

        // Use unified filter - OwnedByYou predicate handles "your graveyard" restriction; a
        // separately-chosen player target (Drafna's Restoration) flows in via targetPlayerId so
        // OwnedByTargetPlayer matches "cards in target player's graveyard".
        // The cast's earlier targets ride in [targetContext], so `.ownedBy(player)` over a target
        // handle resolves as it did when the card was offered.
        val predicateContext = targetContext?.copy(ownerId = target.ownerId)
            ?: PredicateContext(controllerId = casterId, ownerId = target.ownerId, sourceId = sourceId, xValue = xValue, targetPlayerId = targetPlayerId)
        val matches = predicateEvaluator.matches(state, state.projectedState, target.cardId, filter.baseFilter, predicateContext)
        if (!matches) {
            return "Target does not match filter: ${filter.description}"
        }
        return null
    }

    private fun validateSpellTarget(
        state: GameState,
        target: ChosenTarget,
        filter: TargetFilter,
        casterId: EntityId,
        xValue: Int? = null,
        sourceId: EntityId? = null
    ): String? {
        if (target !is ChosenTarget.Spell) {
            return "Target must be a spell on the stack"
        }
        if (target.spellEntityId !in state.stack) {
            return "Target spell not on the stack"
        }

        // Use unified filter with projected state (face-down spells need projection to be seen as
        // creatures); sourceId lets source-relative predicates evaluate (Goblin Artisans'
        // NotTargetedByAbilityFromSameNamedSource).
        val predicateContext = PredicateContext(controllerId = casterId, sourceId = sourceId, xValue = xValue)
        val matches = predicateEvaluator.matches(state, state.projectedState, target.spellEntityId, filter.baseFilter, predicateContext)
        if (!matches) {
            return "Target does not match filter: ${filter.description}"
        }
        return null
    }

    /**
     * Validate a target for TargetObject, dispatching based on the filter's zone.
     */
    private fun validateObjectTarget(
        state: GameState,
        target: ChosenTarget,
        filter: TargetFilter,
        casterId: EntityId,
        sourceId: EntityId? = null,
        xValue: Int? = null,
        targetPlayerId: EntityId? = null,
        targetContext: PredicateContext? = null
    ): String? {
        // Cross-zone union: the target is legal if it satisfies *any* clause. Validate against each
        // single-zone clause; succeed on the first that accepts, otherwise report that clause's
        // error (the most informative — the target type matched a clause's zone but failed its
        // filter). Each clause has no alternatives, so this recursion terminates.
        if (filter.isUnion) {
            val clauseErrors = filter.clauses().map { clause ->
                validateObjectTarget(state, target, clause, casterId, sourceId, xValue, targetPlayerId, targetContext)
            }
            if (clauseErrors.any { it == null }) return null
            return clauseErrors.firstOrNull { it != null }
                ?: "Target does not match filter: ${filter.description}"
        }
        return when (filter.zone) {
            Zone.GRAVEYARD -> validateGraveyardTarget(state, target, filter, casterId, sourceId, xValue, targetPlayerId, targetContext)
            Zone.BATTLEFIELD -> validatePermanentTarget(state, target, filter, casterId, sourceId, xValue, targetContext)
            Zone.STACK -> validateSpellTarget(state, target, filter, casterId, xValue, sourceId)
            else -> validateCardInZoneTarget(state, target, filter, casterId, xValue, sourceId)
        }
    }

    /**
     * Validate a target for TargetSpellOrPermanent.
     * Accepts either a spell on the stack or a permanent on the battlefield.
     * Each half carries its own optional filter, and a target must match the one for its
     * side: [requirement.permanentFilter] for battlefield targets (e.g. "target spell or
     * creature" restricts the permanent side to creatures) and [requirement.spellFilter]
     * for stack targets (Divide by Zero's "with mana value 1 or greater" restricts both,
     * so it passes the same filter to each).
     */
    private fun validateSpellOrPermanentTarget(
        state: GameState,
        target: ChosenTarget,
        requirement: TargetSpellOrPermanent,
        casterId: EntityId,
        sourceId: EntityId?,
        xValue: Int? = null
    ): String? {
        return when (target) {
            is ChosenTarget.Permanent -> {
                state.getEntity(target.entityId)
                    ?: return "Target not found"
                if (target.entityId !in state.getBattlefield()) {
                    return "Target must be on the battlefield or on the stack"
                }
                val filter = requirement.permanentFilter
                if (filter != null) {
                    val projected = state.projectedState
                    val context = PredicateContext(controllerId = casterId, sourceId = sourceId, xValue = xValue)
                    if (!predicateEvaluator.matches(state, projected, target.entityId, filter, context)) {
                        return "Target does not match ${filter.description}"
                    }
                }
                null
            }
            is ChosenTarget.Spell -> {
                if (target.spellEntityId !in state.stack) {
                    return "Target spell not on the stack"
                }
                val spellFilter = requirement.spellFilter
                if (spellFilter != null) {
                    val projected = state.projectedState
                    val context = PredicateContext(controllerId = casterId, sourceId = sourceId, xValue = xValue)
                    if (!predicateEvaluator.matches(state, projected, target.spellEntityId, spellFilter, context)) {
                        return "Target does not match ${spellFilter.description}"
                    }
                }
                null
            }
            else -> "Target must be a spell or permanent"
        }
    }

    /**
     * Validate a card target in a non-battlefield, non-stack zone (hand, library, exile).
     */
    private fun validateCardInZoneTarget(
        state: GameState,
        target: ChosenTarget,
        filter: TargetFilter,
        casterId: EntityId,
        xValue: Int? = null,
        sourceId: EntityId? = null
    ): String? {
        if (target !is ChosenTarget.Card) {
            return "Target must be a card"
        }

        val expectedZone = filter.zone

        if (target.zone != expectedZone) {
            return "Target must be in ${filter.zone.displayName}"
        }

        val zoneKey = ZoneKey(target.ownerId, expectedZone)
        if (target.cardId !in state.getZone(zoneKey)) {
            return "Target not found in ${filter.zone.displayName}"
        }

        // sourceId lets source-relative predicates evaluate (e.g. ExiledWithSource — "target card
        // exiled with ~"). Mirrors the graveyard/spell validation paths.
        val predicateContext = PredicateContext(controllerId = casterId, ownerId = target.ownerId, xValue = xValue, sourceId = sourceId)
        val matches = predicateEvaluator.matches(state, state.projectedState, target.cardId, filter.baseFilter, predicateContext)
        if (!matches) {
            return "Target does not match filter: ${filter.description}"
        }
        return null
    }

    /**
     * Check if a player has shroud (e.g., from True Believer's "You have shroud"
     * or Gilded Light's "You gain shroud until end of turn").
     */
    private fun playerHasShroud(state: GameState, playerId: EntityId): Boolean =
        ControllerShroud.appliesTo(state, playerId, predicateEvaluator = predicateEvaluator)

    private fun playerHasHexproofAgainst(state: GameState, playerId: EntityId, casterId: EntityId): Boolean {
        return ControllerHexproof.appliesAgainst(state, playerId, casterId, predicateEvaluator = predicateEvaluator)
    }
}
