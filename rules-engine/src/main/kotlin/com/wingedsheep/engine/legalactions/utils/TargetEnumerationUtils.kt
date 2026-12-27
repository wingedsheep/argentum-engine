package com.wingedsheep.engine.legalactions.utils

import com.wingedsheep.engine.mechanics.targeting.CreatureTypeTargets
import com.wingedsheep.engine.mechanics.targeting.RequiredTargets
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.legalactions.TargetInfo
import com.wingedsheep.engine.mechanics.targeting.ControllerHexproof
import com.wingedsheep.engine.mechanics.targeting.ControllerShroud
import com.wingedsheep.engine.mechanics.targeting.DynamicTargetCount
import com.wingedsheep.engine.mechanics.targeting.PlayerTargetRestriction
import com.wingedsheep.engine.mechanics.targeting.StackObjectTargeting
import com.wingedsheep.engine.mechanics.targeting.TargetingRestrictions
import com.wingedsheep.engine.mechanics.targeting.UntargetableByRules
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * Extracted target-finding helpers from LegalActionsCalculator.
 * These methods find valid targets for spells, abilities, and effects.
 */
class TargetEnumerationUtils(
    private val predicateEvaluator: PredicateEvaluator
) {
    private val restrictions = TargetingRestrictions(predicateEvaluator)

    fun findValidTargets(
        state: GameState,
        playerId: EntityId,
        requirement: TargetRequirement,
        sourceId: EntityId? = null,
        targetingSourceType: TargetingSourceType = TargetingSourceType.ANY,
        /** The cast face's subtypes when it isn't the entity's own face (a disturb Aura back). */
        spellSubtypes: Set<String>? = null
    ): List<EntityId> {
        val all = findCandidateTargets(state, playerId, requirement, sourceId, targetingSourceType)
        val candidates = if (UntargetableByRules.targetingProhibited(state, targetingSourceType, sourceId)) {
            all.filterNot { it in state.turnOrder || it in state.getBattlefield() }
        } else all
        val unblocked = restrictions.targetable(state, candidates, requirement, playerId, sourceId, targetingSourceType, spellSubtypes)
        // CardsInZonesCantBeTargeted (Ground Seal; Tomik, Distinguished Advokist).
        val zoneLocks = UntargetableByRules.zoneLocks(state)
        return if (zoneLocks.isEmpty()) unblocked
        else unblocked.filterNot { UntargetableByRules.isZoneLocked(
            state, it, playerId, zoneLocks, predicateEvaluator, sourceId, targetingSourceType
        ) }
    }

    private fun findCandidateTargets(
        state: GameState,
        playerId: EntityId,
        requirement: TargetRequirement,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType
    ): List<EntityId> {
        return when (requirement) {
            is TargetPlayer -> state.turnOrder.filter { state.hasEntity(it) && !playerHasShroud(state, it) &&
                !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) &&
                PlayerTargetRestriction.isSatisfied(state, requirement.restriction, it, playerId, sourceId, predicateEvaluator = predicateEvaluator) }
            is TargetOpponent -> state.turnOrder.filter { state.isOpponentOf(it, playerId) && state.hasEntity(it) && !playerHasShroud(state, it) &&
                !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) &&
                PlayerTargetRestriction.isSatisfied(state, requirement.restriction, it, playerId, sourceId, predicateEvaluator = predicateEvaluator) }
            is AnyTarget -> {
                val projected = state.projectedState
                val permanents = findValidPermanentTargets(state, playerId, TargetFilter(GameObjectFilter.Any), sourceId, targetingSourceType)
                    .filter { projected.isCreature(it) || projected.isPlaneswalker(it) || projected.isBattle(it) }
                val players = state.turnOrder.filter { state.hasEntity(it) && !playerHasShroud(state, it) &&
                    !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) }
                val candidates = permanents + players
                if (requirement.filter == GameObjectFilter.Any) candidates else {
                    val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
                    candidates.filter { predicateEvaluator.matches(state, projected, it, requirement.filter, context) }
                }
            }
            is TargetCreatureOrPlayer -> {
                val creatures = findValidPermanentTargets(state, playerId, TargetFilter.Creature, sourceId, targetingSourceType)
                val players = state.turnOrder.filter { state.hasEntity(it) && !playerHasShroud(state, it) &&
                    !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) }
                creatures + players
            }
            is TargetPermanentOrPlayer -> {
                val permanents = findValidPermanentTargets(state, playerId, requirement.permanentFilter, sourceId, targetingSourceType)
                val players = state.turnOrder.filter { state.hasEntity(it) && !playerHasShroud(state, it) &&
                    !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) &&
                    (!requirement.opponentsOnly || state.isOpponentOf(it, playerId)) }
                permanents + players
            }
            is TargetPlayerOrPlaneswalker -> {
                val players = state.turnOrder.filter { state.hasEntity(it) && !playerHasShroud(state, it) &&
                    !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) }
                val planeswalkers = findValidPermanentTargets(state, playerId, TargetFilter.Planeswalker, sourceId, targetingSourceType)
                players + planeswalkers
            }
            is TargetOpponentOrPlaneswalker -> {
                val opponents = state.turnOrder.filter { state.isOpponentOf(it, playerId) && state.hasEntity(it) && !playerHasShroud(state, it) &&
                    !playerHasHexproofAgainst(state, it, playerId) && !playerHasProtectionFrom(state, it, sourceId, playerId) }
                val planeswalkers = findValidPermanentTargets(state, playerId, TargetFilter.Planeswalker, sourceId, targetingSourceType)
                opponents + planeswalkers
            }
            is TargetCreatureOrPlaneswalker -> {
                val creatures = findValidPermanentTargets(state, playerId, TargetFilter.Creature, sourceId, targetingSourceType)
                val planeswalkers = findValidPermanentTargets(state, playerId, TargetFilter.Planeswalker, sourceId, targetingSourceType)
                creatures + planeswalkers
            }
            is TargetObject -> findValidObjectTargets(state, playerId, requirement.filter, sourceId, targetingSourceType)
            is TargetOther -> {
                val baseTargets = findValidTargets(state, playerId, requirement.baseRequirement, sourceId, targetingSourceType)
                val excludeId = resolveOtherExclusion(state, requirement, sourceId)
                if (excludeId != null) baseTargets.filter { it != excludeId } else baseTargets
            }
            is TargetSpellOrPermanent -> {
                val permanentFilter = requirement.permanentFilter
                val permanents = if (permanentFilter == null) {
                    findValidPermanentTargets(state, playerId, TargetFilter.Permanent, sourceId, targetingSourceType)
                } else {
                    val projected = state.projectedState
                    val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
                    state.getBattlefield().filter { entityId ->
                        if (!state.hasEntity(entityId)) return@filter false
                        predicateEvaluator.matches(state, projected, entityId, permanentFilter, context)
                    }
                }
                val spellFilter = requirement.spellFilter
                val allSpells = findValidSpellTargets(state, playerId, TargetFilter.SpellOnStack)
                val spells = if (spellFilter == null) allSpells else {
                    val projected = state.projectedState
                    val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
                    allSpells.filter { predicateEvaluator.matches(state, projected, it, spellFilter, context) }
                }
                permanents + spells
            }
        }
    }

    /**
     * Which entity a [TargetOther] requirement excludes: an explicit [TargetOther.excludeSourceId],
     * else the source's attached creature when [TargetOther.excludeAttachedCreature] is set
     * ("enchanted creature deals damage … to any other target"), else the source itself — unless
     * [TargetOther.excludeSource] is off ("a second target permanent"), which excludes nothing.
     */
    private fun resolveOtherExclusion(
        state: GameState,
        requirement: TargetOther,
        sourceId: EntityId?
    ): EntityId? = requirement.excludeSourceId
        ?: if (!requirement.excludeSource) {
            null
        } else if (requirement.excludeAttachedCreature) {
            sourceId?.let { state.getEntity(it)?.get<AttachedToComponent>()?.targetId }
        } else {
            sourceId
        }

    fun findValidPermanentTargets(
        state: GameState,
        playerId: EntityId,
        filter: TargetFilter,
        sourceId: EntityId? = null,
        targetingSourceType: TargetingSourceType = TargetingSourceType.ANY
    ): List<EntityId> {
        val projected = state.projectedState
        val battlefield = state.getBattlefield()
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return battlefield.filter { entityId ->
            if (filter.excludeSelf && entityId == sourceId) return@filter false
            predicateEvaluator.matches(state, projected, entityId, filter.baseFilter, context)
        }
    }

    fun findValidGraveyardTargets(
        state: GameState,
        playerId: EntityId,
        filter: TargetFilter,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val playerIds = if (filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou) {
            listOf(playerId)
        } else {
            state.turnOrder.toList()
        }
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return playerIds.flatMap { pid ->
            state.getGraveyard(pid).filter { entityId ->
                if (filter.excludeSelf && entityId == sourceId) return@filter false
                predicateEvaluator.matches(state, state.projectedState, entityId, filter.baseFilter, context)
            }
        }
    }

    fun findValidObjectTargets(
        state: GameState,
        playerId: EntityId,
        filter: TargetFilter,
        sourceId: EntityId? = null,
        targetingSourceType: TargetingSourceType = TargetingSourceType.ANY
    ): List<EntityId> {
        // Cross-zone union: surface the union of legal targets across each single-zone clause
        // (Sorceress's Schemes offers both graveyard instants/sorceries and exiled flashback cards).
        if (filter.isUnion) {
            return filter.clauses().flatMap { clause ->
                findValidObjectTargets(state, playerId, clause, sourceId, targetingSourceType)
            }.distinct()
        }
        return when (filter.zone) {
            Zone.BATTLEFIELD -> findValidPermanentTargets(state, playerId, filter, sourceId, targetingSourceType)
            Zone.GRAVEYARD -> findValidGraveyardTargets(state, playerId, filter, sourceId)
            Zone.EXILE -> findValidExileTargets(state, playerId, filter, sourceId)
            Zone.ANTE -> findValidOwnerKeyedZoneTargets(state, playerId, filter, sourceId)
            Zone.STACK -> findValidSpellTargets(state, playerId, filter, sourceId)
            else -> emptyList()
        }
    }

    /**
     * Enumerate exile-zone targets. Mirrors [findValidGraveyardTargets]: when the filter
     * restricts to cards you own/control, only scan the targeting player's exile sub-zone;
     * otherwise scan every player's exile. Used for cards that target cards in exile
     * directly — e.g., Blade of the Swarm's "target exiled card with warp" mode.
     */
    fun findValidExileTargets(
        state: GameState,
        playerId: EntityId,
        filter: TargetFilter,
        sourceId: EntityId? = null
    ): List<EntityId> = findValidOwnerKeyedZoneTargets(state, playerId, filter, sourceId)

    /**
     * Targets among the cards in [filter]'s zone, for a public zone the engine keys by owner —
     * exile, and the ante ("target card in the ante", Darkpact). Scans only the targeting player's
     * copy when the filter restricts to cards they own or control.
     */
    fun findValidOwnerKeyedZoneTargets(
        state: GameState,
        playerId: EntityId,
        filter: TargetFilter,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val playerIds = when (filter.baseFilter.controllerPredicate) {
            ControllerPredicate.ControlledByYou, ControllerPredicate.OwnedByYou -> listOf(playerId)
            else -> state.turnOrder.toList()
        }
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return playerIds.flatMap { pid ->
            state.getZone(pid, filter.zone).filter { entityId ->
                if (filter.excludeSelf && entityId == sourceId) return@filter false
                predicateEvaluator.matches(state, state.projectedState, entityId, filter.baseFilter, context)
            }
        }
    }

    fun findValidSpellTargets(
        state: GameState,
        playerId: EntityId,
        filter: TargetFilter,
        sourceId: EntityId? = null
    ): List<EntityId> {
        // The source rides along so a source-relative filter sees it ("target spell with the chosen
        // name" — Declaration of Naught), as TargetFinder's authoritative spell-target scan does.
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        // "Target spell" only matches actual spells — never triggered/activated abilities on the
        // stack. A spell is a card on the stack (CR 112.1); an ability on the stack is an ability,
        // not a spell (CR 113.3b/c, 113.7a). The base filter is `Any` (zone = STACK) and would
        // otherwise pass ability entities, surfacing a castable counterspell whenever anything is on
        // the stack — which previously left the AI in an infinite re-pick loop.
        //
        // A filter that *does* name an ability ("counter target ability", "copy target activated or
        // triggered ability you control") must enumerate ability entities, or the card is executable
        // but never offered: the enumeration below is what the server sends to the client and the AI
        // as legal targets, so a blanket spells-only filter here makes every ability-targeting card
        // unplayable through the UI even though the engine would accept the action. Same seam, same
        // answer as the authoritative target set in `TargetFinder` — see [StackObjectTargeting].
        val abilitiesAllowed = StackObjectTargeting.permitsAbilities(filter.baseFilter)
        return state.stack.filter { stackId ->
            if (!abilitiesAllowed && !state.isSpellOnStack(stackId)) return@filter false
            predicateEvaluator.matches(state, state.projectedState, stackId, filter.baseFilter, context)
        }
    }

    fun getTargetZone(requirement: TargetRequirement): String? {
        return when (requirement) {
            // A cross-zone union spans several card zones, so no single zone label applies; the
            // client detects card-zone targets from the valid-target set itself and shows the
            // cross-zone card picker.
            is TargetObject -> if (requirement.filter.isUnion) null else
                requirement.filter.zone.takeIf { it != Zone.BATTLEFIELD }?.let {
                when (requirement.filter.zone) {
                    Zone.GRAVEYARD -> "Graveyard"
                    Zone.STACK -> "Stack"
                    Zone.EXILE -> "Exile"
                    Zone.HAND -> "Hand"
                    Zone.LIBRARY -> "Library"
                    Zone.COMMAND -> "Command"
                    Zone.ANTE -> "Ante"
                    else -> null
                }
            }
            else -> null
        }
    }

    /**
     * [buildTargetInfos] for a spell being cast: its target requirements are read through the
     * text-changing effects in force (CR 613.1c) — a spell exists from CR 601.2a, before its targets
     * are chosen in 601.2c, so "target nonblack creature" under Swirl the Mists naming blue offers
     * nonblue creatures.
     *
     * A cast variant that declares an optional cost passes it as [declaredCostSlot] /
     * [declaredCostTimes]: the count is announced before targets (CR 601.2b, then 601.2c), so a
     * target count reading `CastChoice(slot)` — "choose another target for each time this spell was
     * kicked" — is offered at the announced count.
     */
    fun buildSpellTargetInfos(
        state: GameState,
        playerId: EntityId,
        targetReqs: List<TargetRequirement>,
        cardId: EntityId,
        declaredCostSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
        declaredCostTimes: Int = 1,
        wholeAnnouncement: Boolean = true,
    ): List<TargetInfo> {
        val text = com.wingedsheep.engine.state.components.identity.TextChanges.forSpell(state, cardId)
        val effective = targetReqs.applyTextReplacement(text)
        return buildTargetInfos(state, playerId, effective, cardId, TargetingSourceType.SPELL,
            declaredCostSlot = declaredCostSlot, declaredCostTimes = declaredCostTimes,
            wholeAnnouncement = wholeAnnouncement)
    }

    fun buildTargetInfos(
        state: GameState,
        playerId: EntityId,
        targetReqs: List<TargetRequirement>,
        sourceId: EntityId? = null,
        targetingSourceType: TargetingSourceType = TargetingSourceType.ANY,
        spellSubtypes: Set<String>? = null,
        declaredCostSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
        declaredCostTimes: Int = 1,
        wholeAnnouncement: Boolean = true,
    ): List<TargetInfo> {
        if (com.wingedsheep.engine.handlers.DependentTargetSelection.isRequired(targetReqs)) {
            return withRequiredTargets(state, playerId, targetReqs, targetingSourceType,
                dependentTargetInfos(state, playerId, targetReqs, sourceId, targetingSourceType), wholeAnnouncement)
        }
        val infos = targetReqs.mapIndexed { index, req ->
            // A board-state count ("X target creatures, where X is …") is knowable now; an X from
            // the cost is not, and stays at the static bounds until the player announces it.
            val candidates = findValidTargets(state, playerId, req, sourceId, targetingSourceType, spellSubtypes)
            val bounds = com.wingedsheep.engine.mechanics.targeting.OwnerTargetDistribution.bounds(state, req, candidates)
                ?: DynamicTargetCount.bounds(req, xValue = null) { amount ->
                    val context = EffectContext(sourceId = sourceId, controllerId = playerId,
                        declaredCostSlot = declaredCostSlot, declaredCostTimes = declaredCostTimes)
                    // Before the opponent has been picked, offer the largest legal group. The
                    // validator evaluates the same expression against the actual choice.
                    val bound = (amount as? DynamicAmount.AggregateBattlefield)?.player as? Player.BoundVariable
                    if (bound != null && targetReqs.take(index).any { it.id == bound.name && it is TargetOpponent }) {
                        state.getOpponents(playerId).maxOfOrNull { opponent ->
                            val bindings = PipelineState(namedTargets = mapOf(bound.name to ChosenTarget.Player(opponent)))
                            predicateEvaluator.amounts.evaluate(state, amount, context.copy(pipeline = bindings))
                        } ?: 0
                    } else predicateEvaluator.amounts.evaluate(state, amount, context)
                }
            // "Up to one target … of each card type / color": a candidate with no category to claim
            // (a colourless card) can never be chosen, so it isn't offered.
            val distinctCategories = com.wingedsheep.engine.mechanics.targeting.OnePerCategoryTargets
                .forCandidates(state, req, candidates)
            val validTargets = candidates
                .let { all -> if (distinctCategories == null) all else all.filter { it in distinctCategories } }
                .takeIf { satisfiesControllerSpread(state, req, it) }
                // "… that share no creature types" (Rivals' Duel): no set of the required size
                // without a shared type leaves no legal choice (CR 601.2c).
                ?.takeIf { CreatureTypeTargets.noSharedOf(req) == null || CreatureTypeTargets.canChoose(state, it, bounds.min) }
                // Too few distinct legal objects for the required count leaves no legal choice
                // (CR 601.2c, 115.3), so the requirement reports none and the action isn't offered.
                ?.takeIf { it.size >= bounds.min }
                ?: emptyList()
            val equalityGroups = com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality
                .compatibleGroups(state, validTargets, req, bounds.min)
            // "… with different mana values": one exclusive pool per value, so the count can't
            // exceed the distinct values on offer (and too few of them leaves no legal choice).
            val differentValueGroups = (req as? TargetObject)?.differentNumericProperty?.let {
                com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.groups(state, validTargets, it)
            }?.takeIf { it.size >= bounds.min }
            val offered = if ((req as? TargetObject)?.differentNumericProperty != null && differentValueGroups == null)
                emptyList() else validTargets
            TargetInfo(
                exclusiveGroups = if ((req as? TargetObject)?.ownerDistribution != null)
                    com.wingedsheep.engine.mechanics.targeting.OwnerTargetDistribution.groups(state, req, validTargets)
                    else differentValueGroups
                        ?: CreatureTypeTargets.noSharedOf(req)?.let { CreatureTypeTargets.exclusiveGroups(state, offered) },
                selectionGroups = equalityGroups,
                index = index,
                description = req.description,
                minTargets = bounds.min,
                // "Any number of target ..." has no fixed cap; the real maximum is the
                // number of legal targets on the board, so the client offers all of them.
                // A board-state `dynamicMaxCount` (anything but XValue, which is unbound
                // until the X is chosen and so is surfaced via [xConstrainsCount]) is
                // resolved here so the UI caps at the right number immediately — including
                // *alongside* `unlimited`, where the wording is "any number of target …" but
                // the effect still bounds how many targets are usable (Chandra, Flameshaper's
                // "8 damage divided as you choose among any number of target creatures and/or
                // planeswalkers" — each target needs at least 1 damage, so at most 8). Without
                // the cap the player could pick a ninth target and then be unable to produce a
                // legal division.
                maxTargets = when {
                    (req as? TargetObject)?.ownerDistribution != null -> bounds.max ?: 0
                    distinctCategories != null -> minOf(bounds.max ?: Int.MAX_VALUE,
                        com.wingedsheep.engine.mechanics.targeting.OnePerCategoryTargets
                            .maxTargets(distinctCategories.filterKeys { it in validTargets }))
                    differentValueGroups != null -> minOf(differentValueGroups.size,
                        bounds.max ?: if (req.unlimited) differentValueGroups.size else req.count)
                    req.unlimited -> minOf(validTargets.size, bounds.max ?: validTargets.size)
                    else -> bounds.max ?: req.count
                },
                validTargets = equalityGroups?.flatten() ?: offered,
                targetZone = getTargetZone(req),
                mustDifferFromEarlier = req is TargetOther,
                xConstrainsManaValue = requirementComparesToX(req, CardNumericProperty.MANA_VALUE, ComparisonOperator.LTE),
                xConstrainsManaValueExactly = requirementComparesToX(req, CardNumericProperty.MANA_VALUE, ComparisonOperator.EQ),
                xConstrainsPower = requirementComparesToX(req, CardNumericProperty.POWER, ComparisonOperator.EQ),
                xConstrainsPowerAtMost = requirementComparesToX(req, CardNumericProperty.POWER, ComparisonOperator.LTE),
                xConstrainsCount = requirementXConstrainsCount(req),
                xConstrainsCountExactly = requirementXConstrainsCountExactly(req),
                differentControllers = (req as? TargetObject)?.differentControllers == true,
                distinctCategories = distinctCategories?.filterKeys { it in validTargets },
            )
        }
        return withRequiredTargets(state, playerId, targetReqs, targetingSourceType, infos, wholeAnnouncement)
    }

    /** Point an announcement's [infos] at the permanents a required-target rule asks for (CR 601.2c). */
    private fun withRequiredTargets(
        state: GameState,
        playerId: EntityId,
        targetReqs: List<TargetRequirement>,
        targetingSourceType: TargetingSourceType,
        infos: List<TargetInfo>,
        wholeAnnouncement: Boolean,
    ): List<TargetInfo> {
        if (infos.isEmpty() ||
            targetingSourceType != TargetingSourceType.SPELL && targetingSourceType != TargetingSourceType.ACTIVATED_ABILITY
        ) return infos
        val types = RequiredTargets.subtypes(state, playerId)
        if (types.isEmpty()) return infos
        val projected = state.projectedState
        // Single-target offers narrow outright. Multiple targets share one obligation, so
        // preserve every legal order and mark the eligible picks for the UI and AI.
        val ownSlots = targetReqs.indices.filter { targetReqs[it].chooser == TargetChooser.Controller }
        return infos.mapIndexed { i, info ->
            if (i !in ownSlots) return@mapIndexed info
            val required = info.validTargets.filter { id ->
                id in state.getBattlefield() && types.any { projected.hasSubtype(id, it) }
            }
            if (required.isEmpty()) return@mapIndexed info
            val single = wholeAnnouncement && ownSlots.size == 1 && info.maxTargets == 1 && !info.xConstrainsCount &&
                !info.xConstrainsManaValue && !info.xConstrainsManaValueExactly && !info.xConstrainsPower && !info.xConstrainsPowerAtMost
            if (single) {
                val best = RequiredTargets.best(state, types, required)
                info.copy(
                    validTargets = best,
                    requiredTargets = best,
                    description = (if (info.minTargets == 0) "up to one " else "one ") + types.distinct().joinToString(" or ")
                )
            } else {
                val objectReq = DynamicTargetCount.objectOf(targetReqs[i])
                // Same-controller groups need a whole pool, e.g. a lone Flagbearer cannot be
                // chosen as one of two creatures controlled by the same player.
                val groups = if (objectReq?.sameController == true && info.minTargets > 1) {
                    (info.selectionGroups ?: listOf(info.validTargets)).flatMap { pool ->
                        pool.groupBy(projected::getController).values
                    }.filter { it.size >= info.minTargets && it.any(required::contains) }
                } else null
                if (groups != null && groups.isEmpty()) return@mapIndexed info
                val restricted = if (groups != null && wholeAnnouncement && ownSlots.size == 1)
                    info.copy(validTargets = groups.flatten(), selectionGroups = groups) else info
                restricted.copy(requiredTargets = required.filter { it in restricted.validTargets },
                    description = info.description + RequiredTargets.acrossTargets(types))
            }
        }
    }

    private fun dependentTargetInfos(
        state: GameState,
        playerId: EntityId,
        requirements: List<TargetRequirement>,
        sourceId: EntityId?,
        sourceType: TargetingSourceType,
    ): List<TargetInfo> {
        val tables = com.wingedsheep.engine.handlers.DependentTargetSelection.prefixTables(
            state, requirements, PredicateContext(controllerId = playerId, sourceId = sourceId),
            com.wingedsheep.engine.handlers.TargetFinder(predicateEvaluator), sourceType,
        )
        return requirements.mapIndexed { index, req ->
            val legal = tables[index].values.flatten().distinct()
            val groups = com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality
                .compatibleGroups(state, legal, req)
            TargetInfo(
                index = index,
                description = req.description,
                minTargets = if (com.wingedsheep.engine.handlers.DependentTargetSelection.canStopAt(requirements, index)) 0
                    else maxOf(1, req.effectiveMinCount),
                maxTargets = if (req.unlimited) legal.size else req.count,
                validTargets = legal,
                targetZone = getTargetZone(req),
                selectionGroups = groups,
                validTargetsByPrefix = if (index == 0) null else tables[index],
                // "Exile X target cards from target player's graveyard" (Suffer the Past): the
                // last slot's count is the announced X, read by the client and the X cap like the
                // independent path's.
                xConstrainsCount = requirementXConstrainsCount(req),
                xConstrainsCountExactly = requirementXConstrainsCountExactly(req),
            )
        }
    }

    /**
     * "Two target creatures controlled by different players" (Run Away Together) needs its required
     * targets spread over at least that many controllers. When the candidates can't supply that, no
     * legal choice of targets exists (CR 601.2c), so the requirement reports no valid targets and the
     * spell isn't offered.
     */
    private fun satisfiesControllerSpread(state: GameState, req: TargetRequirement, candidates: List<EntityId>): Boolean {
        if (req !is TargetObject || !req.differentControllers || req.effectiveMinCount < 2) return true
        val controllers = candidates.mapNotNullTo(mutableSetOf()) { id ->
            state.projectedState.getController(id) ?: state.getEntity(id)?.get<ControllerComponent>()?.playerId
        }
        return controllers.size >= req.effectiveMinCount
    }

    /**
     * True when [requirement]'s `dynamicMaxCount` is the
     * [DynamicAmount.XValue] sentinel. Surfaced to the client so the targeting UI
     * caps selectable targets at the X chosen for the spell's cost.
     */
    fun requirementXConstrainsCount(requirement: TargetRequirement): Boolean {
        return requirement.dynamicMaxCount == DynamicAmount.XValue
    }

    /**
     * True when [requirement]'s X-driven count is also its minimum — "X target creatures", exactly
     * X — so the client must require the chosen X selections rather than cap at them.
     */
    fun requirementXConstrainsCountExactly(requirement: TargetRequirement): Boolean {
        return requirement.dynamicMaxCount == DynamicAmount.XValue && requirement.dynamicMinCount == DynamicAmount.XValue
    }

    /**
     * True when [requirement] is a [TargetObject] whose filter compares [property] with X by
     * [operator] — [CardPredicate.CompareNumericProperty] over [DynamicAmount.XValue], anywhere in
     * the predicate tree: "mana value X or less" (`MANA_VALUE LTE`), "mana value X" (Likeness
     * Looter, `MANA_VALUE EQ`), "power X" (Ent-Draught Basin, `POWER EQ`).
     *
     * Surfaced to the client so it can re-filter [TargetInfo.validTargets] by the chosen X after X
     * selection — the enumerator's list is permissive (X is unbound at enumeration time) and would
     * otherwise let the player click a target the server then rejects.
     */
    fun requirementComparesToX(
        requirement: TargetRequirement,
        property: CardNumericProperty,
        operator: ComparisonOperator
    ): Boolean {
        val filter = (requirement as? TargetObject)?.filter ?: return false
        return filter.baseFilter.cardPredicates.any { comparesToX(it, property, operator) }
    }

    fun allRequirementsSatisfied(targetInfos: List<TargetInfo>): Boolean {
        for ((index, info) in targetInfos.withIndex()) {
            if (info.minTargets == 0) continue
            if (info.validTargets.isEmpty()) return false
            if (!info.mustDifferFromEarlier) continue
            // "Another target" and a required earlier slot must have enough different candidates
            // between them. A lone creature in both lists doesn't let a player cast that branch.
            for (i in 0 until index) {
                val earlier = targetInfos[i]
                val required = info.minTargets + earlier.minTargets
                if (earlier.minTargets == 0 || maxOf(info.validTargets.size, earlier.validTargets.size) >= required) continue
                if (info.validTargets.size + earlier.validTargets.count { it !in info.validTargets } < required) return false
            }
        }
        return true
    }

    // Player protection checks

    fun playerHasShroud(state: GameState, playerId: EntityId): Boolean =
        ControllerShroud.appliesTo(state, playerId, predicateEvaluator = predicateEvaluator)

    fun playerHasHexproofAgainst(state: GameState, playerId: EntityId, controllerId: EntityId): Boolean {
        return ControllerHexproof.appliesAgainst(state, playerId, controllerId, predicateEvaluator = predicateEvaluator)
    }

    /**
     * True if [playerId] is protected from a source [sourceId] controlled by [casterId]
     * (CR 702.16, The One Ring) or has hexproof from its quality (CR 702.11d, Veil of Summer) —
     * so the source can't legally target that player. Delegates to the shared
     * [PlayerProtectionRules] used by the targeting validator.
     */
    fun playerHasProtectionFrom(state: GameState, playerId: EntityId, sourceId: EntityId?, casterId: EntityId): Boolean =
        com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules
            .blocksTargeting(state, playerId, sourceId, casterId, predicateEvaluator = predicateEvaluator)

    companion object {
        /**
         * True when [filter] pins a mana value to X (`MANA_VALUE EQ XValue` anywhere in its
         * predicate tree) — the shape of a cost that *defines* X, "sacrifice an artifact or
         * creature with mana value X" (Nahiri's Sacrifice).
         */
        fun filterUsesManaValueEqualsX(filter: GameObjectFilter): Boolean =
            filter.cardPredicates.any { comparesToX(it, CardNumericProperty.MANA_VALUE, ComparisonOperator.EQ) }

        private fun comparesToX(
            predicate: CardPredicate,
            property: CardNumericProperty,
            operator: ComparisonOperator
        ): Boolean = when (predicate) {
            is CardPredicate.CompareNumericProperty ->
                predicate.property == property &&
                    predicate.operator == operator &&
                    predicate.amount == DynamicAmount.XValue
            is CardPredicate.And -> predicate.predicates.any { comparesToX(it, property, operator) }
            is CardPredicate.Or -> predicate.predicates.any { comparesToX(it, property, operator) }
            is CardPredicate.Not -> comparesToX(predicate.predicate, property, operator)
            else -> false
        }

        /**
         * The one definition of "this player target is already decided".
         *
         * Every path that fills a target without asking — the four enumerators, the trigger
         * processor, the modal resumer — goes through here, so the rule cannot drift between them
         * again. It reads no state, hence the companion: the callers outside enumeration have no
         * [TargetEnumerationUtils] instance to reach for.
         */
        fun shouldAutoSelectPlayerTarget(
            requirement: TargetRequirement,
            validTargets: List<EntityId>
        ): Boolean {
            val isPlayerTarget = requirement is TargetPlayer || requirement is TargetOpponent
            return isPlayerTarget && requirement.requiresExactlyOneTarget && validTargets.size == 1
        }
    }
}
