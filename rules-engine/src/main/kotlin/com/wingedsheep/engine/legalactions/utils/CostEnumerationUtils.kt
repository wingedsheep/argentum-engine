package com.wingedsheep.engine.legalactions.utils

import com.wingedsheep.engine.handlers.actions.ability.tapXExcludedSource
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.CounterRemovalPool
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.mechanics.cost.PutOnLibraryCost
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.mechanics.cost.SameNameDiscardCost
import com.wingedsheep.engine.mechanics.cost.SharedColorRevealCost
import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.*
import com.wingedsheep.engine.mechanics.SummoningSicknessRules
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.ManaSource
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.mechanics.mana.projectedColorsOf
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.NotedCreatureTypesComponent
import com.wingedsheep.engine.state.components.battlefield.NotedOpponentComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Extracted cost-checking helpers from LegalActionsCalculator.
 * These methods check cost payability, find sacrifice/tap/exile targets, etc.
 */
class CostEnumerationUtils(
    private val manaSolver: ManaSolver,
    private val costCalculator: CostCalculator,
    val predicateEvaluator: PredicateEvaluator,
    private val cardRegistry: CardRegistry
) {
    // --- Sacrifice targets ---

    fun findSacrificeTargets(
        state: GameState,
        playerId: EntityId,
        cost: CostAtom.Sacrifice
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = playerId)
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).filter { entityId ->
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            SacrificeCostLegality.canSacrificeForCost(state, entityId) &&
                predicateEvaluator.matches(state, projected, entityId, cost.filter, predicateContext)
        }
    }

    fun findVariableSacrificeTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = playerId)
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).filter { entityId ->
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            SacrificeCostLegality.canSacrificeForCost(state, entityId) &&
                predicateEvaluator.matches(state, projected, entityId, filter, predicateContext)
        }
    }

    /**
     * Battlefield permanents [playerId] controls that match a sacrifice cost's [filter].
     *
     * [sourceId] is the permanent whose ability carries the cost. It goes into the
     * [PredicateContext] so a **source-relative** cost filter resolves against the ability's own
     * source instead of being source-blind — "Sacrifice an Equipment attached to Ronin" /
     * "Sacrifice an Aura attached to this creature" is `…attachedToSource()`, i.e.
     * `StatePredicate.IsAttachedToSource`, which is unconditionally false without a source.
     *
     * That direction is not universal: a *negated* source-relative predicate
     * (`notAttachedToSource()`, `CardPredicate.NotOfSourceChosenType`) matches everything when no
     * source is present, so supplying one makes the candidate pool *smaller*, not larger. Either
     * way the enumerated pool must match what payment will accept, so pass it from every
     * activated-ability enumeration site; null is only correct where the cost genuinely has no
     * source permanent.
     */
    fun findAbilitySacrificeTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        excludeEntityId: EntityId? = null,
        sourceId: EntityId? = null
    ): List<EntityId> = SacrificeCostLegality.sacrificeableForCost(
        state, findAbilityPermanentCostTargets(state, playerId, filter, excludeEntityId, sourceId)
    )

    /**
     * The pool a [CostAtom.VariablePermanents] cost picks from — the same source-relative pool as a
     * sacrifice cost, narrowed by [SacrificeCostLegality] only when the cost sacrifices (an exile or
     * tap variant may still take a creature no cost can sacrifice).
     */
    fun findVariablePermanentCostTargets(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom.VariablePermanents,
        excludeEntityId: EntityId? = null,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val pool = findAbilityPermanentCostTargets(state, playerId, atom.filter, excludeEntityId, sourceId)
        return if (atom.action == com.wingedsheep.sdk.scripting.costs.PermanentCostAction.SACRIFICE) {
            SacrificeCostLegality.sacrificeableForCost(state, pool)
        } else pool
    }

    /**
     * Whether a "Sacrifice all [filter] you control" cost can be paid: controlling none sacrifices
     * nothing (CR 118.3), but one that no cost may sacrifice makes the whole cost unpayable.
     */
    fun canPaySacrificeAll(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom.SacrificeAll,
        sourceId: EntityId? = null
    ): Boolean = findAbilityPermanentCostTargets(state, playerId, atom.filter, null, sourceId)
        .all { SacrificeCostLegality.canSacrificeForCost(state, it) }

    private fun findAbilityPermanentCostTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        excludeEntityId: EntityId?,
        sourceId: EntityId?
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).filter { entityId ->
            if (entityId == excludeEntityId) return@filter false
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            predicateEvaluator.matches(state, projected, entityId, filter, predicateContext)
        }
    }

    // --- Tap targets ---

    /**
     * Untapped battlefield permanents [playerId] controls that match a tap cost's [filter].
     *
     * [excludeEntityId] is the cost's own source when
     * [CostAtom.TapPermanents.excludeSelf][com.wingedsheep.sdk.scripting.costs.CostAtom.TapPermanents.excludeSelf]
     * is set — "tap another untapped …". Pass `if (atom.excludeSelf) sourceId else null` from every
     * enumeration site so the offered pool matches what payment validation will accept; a plain
     * "tap two untapped …" may tap the source itself, so null is correct there.
     *
     * [sourceId] goes into the [PredicateContext] so a source-relative filter resolves the way
     * payment resolves it (payment always has the source in scope).
     */
    fun findAbilityTapTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        excludeEntityId: EntityId? = null,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).filter { entityId ->
            if (entityId == excludeEntityId) return@filter false
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            if (!state.canTapForCost(entityId, container)) return@filter false
            predicateEvaluator.matches(state, projected, entityId, filter, predicateContext)
        }
    }

    /**
     * The permanents a [CostAtom.TapPermanents][com.wingedsheep.sdk.scripting.costs.CostAtom.TapPermanents]
     * cost may turn: [findAbilityTapTargets] for a tap cost, and for the untap mirror
     * (Halo Fountain) the *tapped* matches that are able to become untapped — the same pool
     * `CostHandler.findTapCostCandidates` validates against.
     */
    fun findTapCostTargets(
        state: GameState,
        playerId: EntityId,
        atom: com.wingedsheep.sdk.scripting.costs.CostAtom.TapPermanents,
        excludeEntityId: EntityId? = null,
        sourceId: EntityId? = null
    ): List<EntityId> {
        if (!atom.untaps) return findAbilityTapTargets(state, playerId, atom.filter, excludeEntityId, sourceId)
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        val projected = state.projectedState
        val pool = if (atom.opponentControlled) state.getBattlefield() else projected.getBattlefieldControlledBy(playerId)
        return pool.filter { entityId ->
            if (entityId == excludeEntityId) return@filter false
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            if (!container.has<TappedComponent>()) return@filter false
            if (projected.hasKeyword(entityId, com.wingedsheep.sdk.core.AbilityFlag.CANT_BECOME_UNTAPPED)) return@filter false
            predicateEvaluator.matches(state, projected, entityId, atom.filter, predicateContext)
        }
    }

    /**
     * The permanents that can be part of a legal payment of [atom] for the ability on [sourceId]:
     * [findTapCostTargets] narrowed by the atom's shared-creature-type rule. The ability's own
     * permanent is left out for "another", and when the same cost already taps it
     * ([sourcePaysTapSymbol]: cohort, Loam Dryad). No {T} symbol is involved, so summoning sickness
     * doesn't matter (CR 302.6). One definition for every zone an ability is activated from.
     */
    fun tapCostCandidates(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom.TapPermanents,
        sourceId: EntityId,
        sourcePaysTapSymbol: Boolean = false,
    ): List<EntityId> = SharedCreatureTypeTapCost.eligible(
        state, atom,
        findTapCostTargets(
            state, playerId, atom,
            excludeEntityId = if (atom.excludeSelf || sourcePaysTapSymbol) sourceId else null, sourceId = sourceId
        )
    )

    /**
     * The payload of a graveyard exile with a total to reach — collect evidence (CR 701.59b) or
     * [CostAtom.ExileFromGraveyardForTotal] — or null when the graveyard can't reach it, which makes
     * the cost unpayable.
     */
    fun graveyardTotalCostInfo(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom,
        sourceId: EntityId,
    ): AdditionalCostData? = when (atom) {
        is CostAtom.CollectEvidence -> CollectEvidenceResolver.costInfo(
            state, playerId, CostAtomAmounts.evaluate(state, atom.amount), predicateEvaluator = predicateEvaluator,
        )
        is CostAtom.ExileFromGraveyardForTotal -> GraveyardTotalExileResolver.costInfo(
            state, playerId, atom, excludeCardId = sourceId.takeIf { atom.excludeSelf }, predicateEvaluator = predicateEvaluator,
        )
        else -> null
    }

    // --- Affordability of a cost atom ---

    /**
     * Whether [playerId] has what the non-mana [atom] of the ability on [sourceId] asks for (CR 118.3).
     * It answers for every atom, so an enumerator that doesn't treat one specially still never offers
     * an activation that payment would reject. Mana is the solver's question and always passes here.
     */
    fun canPayAbilityCostAtom(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom,
        sourceId: EntityId,
        lifePurpose: LifePaymentPurpose,
    ): Boolean {
        fun self(exclude: Boolean) = if (exclude) sourceId else null
        fun librarySize() = state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size
        return when (atom) {
            is CostAtom.Mana -> true
            is CostAtom.TapPermanents ->
                tapCostCandidates(state, playerId, atom, sourceId).size >= atom.count
            is CostAtom.Sacrifice ->
                findAbilitySacrificeTargets(state, playerId, atom.filter, self(atom.excludeSelf), sourceId).size >= atom.count
            is CostAtom.ReturnToHand ->
                findAbilityBounceTargets(state, playerId, atom.filter, atom.youControl, sourceId).size >= atom.count
            is CostAtom.Discard -> SameNameDiscardCost.eligible(
                state, atom, findDiscardTargets(state, playerId, atom.filter, sourceId)
            ).size >= atom.count
            is CostAtom.ExileFrom -> {
                val targets = findExileTargets(state, playerId, atom, self(atom.excludeSelf), sourceId)
                targets.size >= atom.count &&
                    (!atom.distinctNames || CostPaymentService.distinctNameCount(state, targets) >= atom.count)
            }
            is CostAtom.CollectEvidence, is CostAtom.ExileFromGraveyardForTotal ->
                graveyardTotalCostInfo(state, playerId, atom, sourceId) != null
            // "Exile one or more other [filter] you control" (Fabrication Foundry): the player picks
            // which during activation. A total-power floor (Mossbridge Troll) must be reachable too.
            is CostAtom.VariablePermanents ->
                findVariablePermanentCostTargets(state, playerId, atom, self(atom.excludeSelf), sourceId).size >= atom.minCount &&
                    (atom.minMeasure <= 0 || VariablePermanentsCost.canPay(state, playerId, atom, sourceId, predicateEvaluator))
            // The activation handler asks for the cards and their order.
            is CostAtom.PutOnLibrary ->
                PutOnLibraryCost.candidates(state, playerId, sourceId, atom, predicateEvaluator).size >= atom.count
            // CR 119.4 / 119.8, and a cost-scoped prohibition such as Karn's Sylex.
            is CostAtom.PayLife -> CostAtomAmounts.canPayLife(
                state, playerId, CostAtomAmounts.life(state, atom, playerId, predicateEvaluator, sourceId), lifePurpose
            )
            // Only a source that can't have counters put on it (Solemnity) can't pay (CR 614.17b).
            is CostAtom.PutCountersOnSelf -> state.projectedState.canReceiveCounters(sourceId, atom.counterType)
            // CR 118.3 — too few matching (for a shared-color reveal, same-colored) cards in hand. The
            // choice of cards is raised by ActivateAbilityHandler as a pause.
            is CostAtom.RevealFromHand -> SharedColorRevealCost.eligible(
                state, atom, findDiscardTargets(state, playerId, atom.filter, sourceId)
            ).size >= atom.count
            // PayCost-only (Tourach's Chant); no activated ability pays it.
            is CostAtom.PutCountersOnPermanent -> true
            // Every card goes, and an empty hand discards nothing (CR 118.3).
            is CostAtom.DiscardHand -> true
            is CostAtom.SacrificeAll -> canPaySacrificeAll(state, playerId, atom, sourceId)
            // Only the player who made the secret choice can reveal it.
            is CostAtom.RevealChosenOpponent ->
                state.getEntity(sourceId)?.get<NotedOpponentComponent>()?.canReveal(playerId) == true
            is CostAtom.RevealNotedCreatureType -> state.getEntity(sourceId)?.get<NotedCreatureTypesComponent>()
                ?.let { it.secretTo == playerId && it.types.isNotEmpty() } == true
            // "Unattach this Equipment" (Sunforger). The granter-scoped form (Toralf's Hammer) is
            // the battlefield enumerator's to answer: only it knows the granter.
            is CostAtom.Unattach -> !atom.ofGrantingPermanent &&
                state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId != null
            // CR 701.17b, and CR 118.3 for exiling the top N: a library too shallow can't pay.
            is CostAtom.Mill -> librarySize() >= atom.count
            is CostAtom.ExileTopOfLibrary -> librarySize() >= atom.count
            is CostAtom.PayPlayerCounters ->
                PlayerCounterPayment.available(state, playerId, atom.counterType) >= CostAtomAmounts.evaluate(state, atom.amount)
            is CostAtom.RemoveCounters -> {
                val needed = (atom.count as? DynamicAmount.Fixed)?.amount ?: 0
                needed <= 0 || needed <= if (atom.self) CounterRemovalPool.countersOn(state, sourceId, atom.counterType)
                else buildRemoveCountersPermanents(state, playerId, atom, sourceId).sumOf { it.availableCounters }
            }
        }
    }

    // --- Bounce targets ---

    /**
     * The permanents a bounce cost may be paid with. [youControl] mirrors
     * [com.wingedsheep.sdk.scripting.costs.CostAtom.ReturnToHand.youControl]: the payer's own
     * permanents by default, every permanent on the battlefield when the cost's ruling is
     * control-agnostic.
     */
    fun findAbilityBounceTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        youControl: Boolean = true,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        val projected = state.projectedState
        val pool = if (youControl) projected.getBattlefieldControlledBy(playerId) else state.getBattlefield()
        return pool.filter { entityId ->
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            predicateEvaluator.matches(state, projected, entityId, filter, predicateContext)
        }
    }

    // --- Exile targets ---

    /**
     * The cards [atom] may be paid with, every one of its pool flags applied — the one call every
     * consumer of a whole [CostAtom.ExileFrom] should make, so none of them silently narrows a
     * widened pool (a processor cost's "a card an opponent owns from exile" lives in the
     * opponents' exile, never the payer's).
     *
     * [sourceId] is the object whose ability carries the cost, so a source-relative filter ("a card
     * exiled with this creature", Void Maw) resolves the way payment resolves it; null for a
     * spell's cost.
     */
    fun findExileTargets(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom.ExileFrom,
        excludeSelfId: EntityId? = null,
        sourceId: EntityId? = null,
    ): List<EntityId> = findExileTargets(
        state, playerId, atom.filter, atom.zone, atom.anyPlayersZone, atom.singleZone, atom.count,
        excludeSelfId = excludeSelfId, sourceId = sourceId,
    ).let { if (atom.topOnly) it.takeLast(atom.count) else it }

    /**
     * The cards an exile cost may be paid with.
     *
     * [anyPlayersZone] widens the pool from the payer's copy of [zone] to every player's — Night
     * Soil exiles "two creature cards from a single graveyard", and an opponent's graveyard is
     * fair game. [singleZone] then adds that cost's other half: all [count] cards must come out of
     * the *same* copy, so a graveyard holding fewer than [count] matches can never contribute to a
     * legal payment and is dropped here. Dropping it is what keeps a naive "take the first
     * [count]" consumer — the AI's strategist, the auto-payment path — from assembling a
     * cross-graveyard selection the payment handler would reject.
     */
    fun findExileTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        zone: Zone,
        anyPlayersZone: Boolean = false,
        singleZone: Boolean = false,
        count: Int = 1,
        /** The cost's source, left out of the pool for an "exile **another** …" cost. */
        excludeSelfId: EntityId? = null,
        sourceId: EntityId? = null,
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        // "Exile a spell you control" (Nivmagus Elemental): the payer's spells on the one stack.
        if (zone == Zone.STACK) {
            return state.spellsControlledBy(playerId).filter { entityId ->
                entityId != excludeSelfId &&
                    predicateEvaluator.matches(state, state.projectedState, entityId, filter, predicateContext)
            }
        }
        val owners = if (anyPlayersZone) state.turnOrder else listOf(playerId)
        val matchesByOwner = owners.map { owner ->
            val pool = if (zone == Zone.BATTLEFIELD) state.projectedState.getBattlefieldControlledBy(owner)
                else state.getZone(ZoneKey(owner, zone))
            pool.filter { entityId ->
                entityId != excludeSelfId &&
                    predicateEvaluator.matches(state, state.projectedState, entityId, filter, predicateContext)
            }
        }
        return if (singleZone) {
            matchesByOwner.filter { it.size >= count }.flatten()
        } else {
            matchesByOwner.flatten()
        }
    }

    /**
     * Find cards in the player's hand matching the filter — used for discard costs on
     * activated abilities (e.g., "Discard a land card: ...").
     */
    fun findDiscardTargets(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val handZone = ZoneKey(playerId, Zone.HAND)
        val hand = state.getZone(handZone)
        val predicateContext = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return hand.filter { predicateEvaluator.matches(state, state.projectedState, it, filter, predicateContext) }
    }

    // --- Morph cost targets ---

    // --- Convoke ---

    fun findConvokeCreatures(state: GameState, playerId: EntityId): List<ConvokeCreatureData> {
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).mapNotNull { entityId ->
            val container = state.getEntity(entityId) ?: return@mapNotNull null
            val cardComponent = container.get<CardComponent>() ?: return@mapNotNull null
            if (!projected.isCreature(entityId)) return@mapNotNull null
            if (!state.canTapForCost(entityId, container)) return@mapNotNull null
            // Projected colours, so the list offered here is the list `AlternativePaymentHandler`
            // will accept — a creature turned another colour convokes for that colour.
            ConvokeCreatureData(entityId, cardComponent.name, projectedColorsOf(projected, entityId))
        }
    }

    /**
     * Whether [manaCost] is payable with the help of convoke taps. [spellContext] describes the
     * spell being cast (or ability being activated) so conditional floating mana — "spend this
     * mana only to cast spells with mana value 4 or greater" (Ashling, Rimebound) — counts toward
     * affordability when it is eligible for *this* payment. Passing null ignores restricted mana
     * entirely, which under-reports affordability and hides the cast from the client.
     *
     * [tapForGenericPermanents] lets a *second* payment help on the same spell — improvise
     * (CR 702.126) is grantable over a whole card type (Ironheart, Clever Champion), so it lands
     * on convoke spells that never printed it. Each such tap pays {1} generic on top of convoke's
     * own reduction, exactly as `CastSpellHandler` applies them in sequence.
     */
    fun canAffordWithConvoke(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        convokeCreatures: List<ConvokeCreatureData>,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null,
        tapForGenericPermanents: List<TapForGenericPermanentData> = emptyList()
    ): Boolean {
        // Convoke creatures with their own mana abilities (e.g. Llanowar Elves) appear in
        // both lists — but tapping the creature can pay either a convoke pip or a mana
        // ability, never both. Exclude them from the mana-source count so the totals
        // don't double-up.
        val convokeIds = convokeCreatures.mapTo(mutableSetOf()) { it.entityId }
        // An artifact *creature* qualifies for both convoke and improvise, but one tap pays one
        // of them — `applyTapForGeneric` skips anything convoke already tapped. Drop the overlap
        // so it isn't counted twice here either.
        val tapPermanents = tapForGenericPermanents.filter { it.entityId !in convokeIds }
        val tapIds = tapPermanents.mapTo(mutableSetOf()) { it.entityId }
        val sourcesForMana = (precomputedSources ?: manaSolver.findAvailableManaSources(state, playerId))
            .filter { it.entityId !in convokeIds && it.entityId !in tapIds }
        val availableMana = manaSolver.getAvailableManaCount(state, playerId, sourcesForMana, spellContext)
        val totalResources = availableMana + convokeCreatures.size + tapPermanents.size
        if (totalResources < manaCost.cmc) return false

        val coloredRequirements = manaCost.colorCount
        val creatureColors = mutableMapOf<Color, Int>()
        for (creature in convokeCreatures) {
            for (color in creature.colors) {
                creatureColors[color] = (creatureColors[color] ?: 0) + 1
            }
        }
        var creaturesUsedForColors = 0
        for ((color, needed) in coloredRequirements) {
            val creaturesOfColor = creatureColors[color] ?: 0
            creaturesUsedForColors += minOf(needed, creaturesOfColor)
        }
        val genericRequired = manaCost.genericAmount
        val creaturesForGeneric = convokeCreatures.size - creaturesUsedForColors
        // Tap-for-generic is generic-only, so it joins the generic pool and never the colored one.
        val resourcesForGeneric = availableMana + creaturesForGeneric + tapPermanents.size
        return resourcesForGeneric >= genericRequired
    }

    // --- Tap-for-generic (Improvise CR 702.126 / Waterbend) ---

    /**
     * Untapped permanents the player controls that may be tapped for a tap-for-generic payment —
     * artifacts only for [TapForGeneric.IMPROVISE], artifacts or creatures for
     * [TapForGeneric.WATERBEND]. Projected types are used so animated lands / type-changed
     * permanents are honored.
     */
    fun findTapForGenericPermanents(
        state: GameState,
        playerId: EntityId,
        eligibility: TapForGeneric
    ): List<TapForGenericPermanentData> {
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).mapNotNull { entityId ->
            val container = state.getEntity(entityId) ?: return@mapNotNull null
            val cardComponent = container.get<CardComponent>() ?: return@mapNotNull null
            if (!eligibility.matches(projected, entityId)) return@mapNotNull null
            if (!state.canTapForCost(entityId, container)) return@mapNotNull null
            TapForGenericPermanentData(entityId, cardComponent.name, projected.isCreature(entityId))
        }
    }

    /**
     * Whether [manaCost] is payable with the help of tap-for-generic taps (improvise/waterbend).
     * Each tapped permanent pays exactly {1} generic, so colored pips must come from mana sources;
     * the generic portion may be covered by mana sources and/or tapped permanents. A permanent
     * tapped this way can't also be a mana source, so any that double as mana sources are excluded
     * from the mana count. [spellContext] lets eligible conditional floating mana count — see
     * [canAffordWithConvoke].
     */
    fun canAffordWithTapForGeneric(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        tapPermanents: List<TapForGenericPermanentData>,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null
    ): Boolean {
        val tapIds = tapPermanents.mapTo(mutableSetOf()) { it.entityId }
        val sourcesForMana = (precomputedSources ?: manaSolver.findAvailableManaSources(state, playerId))
            .filter { it.entityId !in tapIds }
        val availableMana = manaSolver.getAvailableManaCount(state, playerId, sourcesForMana, spellContext)

        // Colored pips can only be paid by mana — these payments are generic-only.
        val coloredRequired = manaCost.colorCount.values.sum()
        if (availableMana < coloredRequired) return false

        val genericRequired = manaCost.genericAmount
        val manaLeftForGeneric = availableMana - coloredRequired
        val resourcesForGeneric = manaLeftForGeneric + tapPermanents.size
        return resourcesForGeneric >= genericRequired
    }

    // --- Harmonize ---

    /**
     * Untapped creatures the player controls that may be tapped for Harmonize. [power] is
     * the projected power (the generic-mana reduction tapping the creature would grant).
     */
    fun findHarmonizeCreatures(state: GameState, playerId: EntityId): List<HarmonizeCreatureData> {
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).mapNotNull { entityId ->
            val container = state.getEntity(entityId) ?: return@mapNotNull null
            val cardComponent = container.get<CardComponent>() ?: return@mapNotNull null
            if (!projected.isCreature(entityId)) return@mapNotNull null
            if (!state.canTapForCost(entityId, container)) return@mapNotNull null
            val power = (projected.getPower(entityId) ?: 0).coerceAtLeast(0)
            HarmonizeCreatureData(entityId, cardComponent.name, power)
        }
    }

    /**
     * Can the player pay [manaCost] either as-is or after tapping a single Harmonize creature
     * (reducing the generic portion by its power)? A creature tapped for Harmonize can't also
     * tap for mana, so it is excluded from the mana sources when evaluating its reduction.
     * [spellContext] lets eligible conditional floating mana count — see [canAffordWithConvoke].
     */
    fun canAffordWithHarmonize(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        harmonizeCreatures: List<HarmonizeCreatureData>,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null
    ): Boolean {
        if (manaSolver.canPay(
                state, playerId, manaCost,
                precomputedSources = precomputedSources, spellContext = spellContext
            )
        ) return true
        val generic = manaCost.genericAmount
        for (creature in harmonizeCreatures) {
            val reduction = minOf(creature.power, generic)
            if (reduction <= 0) continue
            val reducedCost = manaCost.reduceGeneric(reduction)
            val sourcesForMana = (precomputedSources ?: manaSolver.findAvailableManaSources(state, playerId))
                .filter { it.entityId != creature.entityId }
            if (manaSolver.canPay(
                    state, playerId, reducedCost,
                    precomputedSources = sourcesForMana, spellContext = spellContext
                )
            ) return true
        }
        return false
    }

    /**
     * Optimistic maximum X for an X-cost Harmonize spell, considering the best single
     * creature the player could tap. Tapping reduces generic mana by the creature's power,
     * and {X} is generic (TDM release notes), so a tap raises the affordable X. The best of
     * {no tap, each creature} is returned — consistent with [canAffordWithHarmonize]'s
     * affordability (which also assumes the tap). Count-based like the other `maxAffordableX`
     * computations: it doesn't verify color feasibility, so it may slightly over-estimate;
     * the harmonize-creature phase, mana selection, and server validation gate the real cast.
     */
    fun maxAffordableXWithHarmonize(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        harmonizeCreatures: List<HarmonizeCreatureData>,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null
    ): Int {
        if (!manaCost.hasX) return 0
        val xCount = manaCost.xCount.coerceAtLeast(1)
        val fixedCost = manaSolver.leastManaOwed(state, playerId, manaCost) // colored + printed generic; {X} contributes 0
        val sources = precomputedSources ?: manaSolver.findAvailableManaSources(state, playerId)

        fun maxXFor(reduction: Int, excludeId: EntityId?): Int {
            val usable = if (excludeId == null) sources else sources.filter { it.entityId != excludeId }
            val available = manaSolver.getAvailableManaCount(state, playerId, usable, spellContext)
            return ((available - fixedCost + reduction) / xCount).coerceAtLeast(0)
        }

        var best = maxXFor(0, null)
        for (creature in harmonizeCreatures) {
            if (creature.power <= 0) continue
            best = maxOf(best, maxXFor(creature.power, creature.entityId))
        }
        return best
    }

    // --- Delve ---

    fun findDelveCards(state: GameState, playerId: EntityId): List<DelveCardData> {
        val graveyardZone = ZoneKey(playerId, Zone.GRAVEYARD)
        return state.getZone(graveyardZone).mapNotNull { entityId ->
            val container = state.getEntity(entityId) ?: return@mapNotNull null
            val cardComponent = container.get<CardComponent>() ?: return@mapNotNull null
            val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            DelveCardData(entityId, cardComponent.name, cardDef?.metadata?.imageUri)
        }
    }

    /**
     * [spellContext] lets eligible conditional floating mana count — see [canAffordWithConvoke].
     *
     * [tapForGenericPermanents] lets improvise (CR 702.126) help pay what delve leaves behind —
     * delve spells are noncreature, so Ironheart, Clever Champion grants improvise to every one of
     * them. Delve exiles first, then each tap pays {1} of the remaining generic, matching the order
     * `CastSpellHandler` applies them in.
     */
    fun canAffordWithDelve(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        delveCards: List<DelveCardData>,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null,
        tapForGenericPermanents: List<TapForGenericPermanentData> = emptyList()
    ): Boolean {
        val maxDelve = minOf(delveCards.size, manaCost.genericAmount)
        val reducedCost = manaCost.reduceGeneric(maxDelve)
        if (tapForGenericPermanents.isNotEmpty()) {
            return canAffordWithTapForGeneric(
                state, playerId, reducedCost, tapForGenericPermanents,
                precomputedSources = precomputedSources, spellContext = spellContext
            )
        }
        return manaSolver.canPay(
            state, playerId, reducedCost,
            precomputedSources = precomputedSources, spellContext = spellContext
        )
    }

    /** [spellContext] lets eligible conditional floating mana count — see [canAffordWithConvoke]. */
    fun calculateMinDelveNeeded(
        state: GameState,
        playerId: EntityId,
        manaCost: ManaCost,
        delveCards: List<DelveCardData>,
        precomputedSources: List<ManaSource>? = null,
        spellContext: SpellPaymentContext? = null
    ): Int {
        if (manaSolver.canPay(
                state, playerId, manaCost,
                precomputedSources = precomputedSources, spellContext = spellContext
            )
        ) return 0
        val maxDelve = minOf(delveCards.size, manaCost.genericAmount)
        for (delveCount in 1..maxDelve) {
            if (manaSolver.canPay(
                    state, playerId, manaCost.reduceGeneric(delveCount),
                    precomputedSources = precomputedSources, spellContext = spellContext
                )
            ) {
                return delveCount
            }
        }
        return maxDelve
    }

    // --- Ability cost checking ---

    /**
     * Check if a tap cost can be paid on the given entity.
     * Returns true if payable, false if not (entity is tapped or has summoning sickness).
     */
    fun canPayTapCost(state: GameState, entityId: EntityId): Boolean {
        val container = state.getEntity(entityId) ?: return false
        if (!state.canTapForCost(entityId, container)) return false
        // Read creature-ness / haste from projected state so a Vehicle or animated permanent
        // that is currently a creature is gated. Gating on `isCreature` alone (no `isLand`
        // carve-out) is already correct for plain lands — a land that isn't also a creature
        // never satisfies `isCreature` — and it's the only way to catch a land that *is* also a
        // creature (Dryad Arbor: "This land ... is affected by summoning sickness"), which a
        // land-wide carve-out would silently exempt.
        if (state.projectedState.isCreature(entityId) &&
            SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, state.projectedState)
        ) return false
        return true
    }

    /**
     * Check if a TapAttachedCreature cost can be paid on the given entity.
     */
    fun canPayTapAttachedCreatureCost(state: GameState, entityId: EntityId): Boolean {
        val container = state.getEntity(entityId) ?: return false
        val attachedId = container.get<AttachedToComponent>()?.targetId
            ?: return false
        val attachedEntity = state.getEntity(attachedId) ?: return false
        if (!state.canTapForCost(attachedId, attachedEntity)) return false
        return true
    }

    /**
     * Build counter removal info for [CostAtom.RemoveCounters] — the general atom that
     * works for any counter type (or any type when null) and any [GameObjectFilter].
     * Each object in the cost's [CounterRemovalPool] that has counters of the relevant type is surfaced
     * with a per-type breakdown so the client can offer a distributed counter-removal UI.
     */
    fun buildRemoveCountersPermanents(
        state: GameState,
        playerId: EntityId,
        atom: CostAtom.RemoveCounters,
        sourceId: EntityId? = null
    ): List<CounterRemovalCreatureData> {
        val counterType = atom.counterType
        return CounterRemovalPool.members(state, playerId, atom, sourceId, predicateEvaluator).mapNotNull { eid ->
            val container = state.getEntity(eid) ?: return@mapNotNull null
            val counters = CounterRemovalPool.removable(state, eid)
            val card = container.get<CardComponent>() ?: return@mapNotNull null

            // Keyed by the printed spelling: the client shows these keys and echoes them back in
            // `DistributedCounterRemoval.counterType`.
            val (total, byType) = if (counterType != null) {
                val count = counters[counterType] ?: return@mapNotNull null
                count to mapOf(counterType.printed to count)
            } else {
                val nonZero = counters.filter { (type, _) -> atom.accepts(type) }
                if (nonZero.isEmpty()) return@mapNotNull null
                nonZero.values.sum() to nonZero.mapKeys { (type, _) -> type.printed }
            }

            CounterRemovalCreatureData(
                entityId = eid,
                name = card.name,
                availableCounters = total,
                availableCountersByType = byType,
                imageUri = card.imageUri
            )
        }
    }

    /**
     * How many cards in [playerId]'s graveyard an [AbilityCost.ExileXFromGraveyard] cost could
     * exile, honouring its filter. It is the upper bound on X (see [calculateMaxAffordableX]) and,
     * for an ability whose X can't be 0 ("Exile one or more creature cards from your graveyard",
     * Corpseweft — `minimumXValue = 1`), whether the ability can be activated at all.
     */
    fun exileXCandidateCount(
        state: GameState,
        playerId: EntityId,
        cost: AbilityCost.ExileXFromGraveyard,
        sourceId: EntityId?,
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return state.getZone(ZoneKey(playerId, Zone.GRAVEYARD)).count { cardId ->
            predicateEvaluator.matches(state, projected, cardId, cost.filter, context)
        }
    }

    /**
     * Does this cost make the player choose an X that is *not* paid in mana — "remove any number
     * of counters from ~" ([CostAtom.RemoveCounters] with an [DynamicAmount.XValue] count) or
     * "tap X permanents"?
     *
     * Shared by every enumerator that builds a `LegalAction`, because the answer decides whether
     * the client opens its X picker at all. An enumerator that forgets to ask hands the player an
     * activation with no choice, which then pays X = 0 — the storage lands (Bottomless Vault and
     * its cycle) removing zero counters for zero mana was exactly that.
     */
    fun hasPlayerChosenNonManaX(abilityCost: AbilityCost): Boolean {
        fun isXCounterRemoval(cost: AbilityCost): Boolean =
            cost is AbilityCost.Atom &&
                ((cost.atom as? CostAtom.RemoveCounters)?.count is DynamicAmount.XValue ||
                    (cost.atom as? CostAtom.PayPlayerCounters)?.amount is DynamicAmount.XValue)
        return when (abilityCost) {
            AbilityCost.LoyaltyX -> true
            is AbilityCost.TapXPermanents -> true
            is AbilityCost.Atom -> isXCounterRemoval(abilityCost)
            is AbilityCost.Composite -> abilityCost.costs.any(::hasPlayerChosenNonManaX)
            else -> false
        }
    }

    /**
     * Calculate max affordable X for activated abilities, considering various X cost types.
     */
    fun calculateMaxAffordableX(
        state: GameState,
        playerId: EntityId,
        abilityCost: AbilityCost,
        manaCost: ManaCost?,
        precomputedSources: List<ManaSource>? = null,
        /**
         * The permanent whose ability this is. Cost filters routinely scope to it — a
         * "remove any number of +1/+1 counters from ~" cost filters with `sourceItself()`
         * (`StatePredicate.IsSource`), which can never match without this, capping X at 0.
         */
        sourceId: EntityId? = null,
        /** Whose cost this is — a cost-scoped life prohibition (Karn's Sylex) caps "pay X life" at 0. */
        lifePurpose: LifePaymentPurpose = LifePaymentPurpose.ACTIVATE_ABILITY,
        /**
         * The activator's loyalty-cost surcharge (Carth the Lion): a [−X] then removes only X − N
         * counters, so X may go N past the source's loyalty.
         */
        loyaltySurcharge: Int = 0,
        /** The colors that may pay the `{X}` ("spend only black mana on X", Crypt Rats); empty = any. */
        xManaRestriction: Set<Color> = emptySet(),
    ): Int {
        var maxX = if (manaCost != null && manaCost.hasX) {
            val availableSources = manaSolver.getAvailableManaCount(state, playerId, precomputedSources)
            val fixedCost = manaSolver.leastManaOwed(state, playerId, manaCost)
            // Each X symbol is charged once, so a cost like {X}{X}{X} (Momir) consumes 3 mana per
            // point of X — divide the spare mana by the number of X symbols, not just subtract the
            // fixed part. xCount is 1 for the common single-{X} case, so this is a no-op there.
            val xSymbols = manaCost.xCount.coerceAtLeast(1)
            manaSolver.maxXUnderRestriction(
                state, playerId, manaCost, (availableSources - fixedCost).coerceAtLeast(0) / xSymbols,
                xManaRestriction, precomputedSources = precomputedSources,
            )
        } else {
            Int.MAX_VALUE
        }

        PlayerCounterPayment.abilityMaxX(state, playerId, abilityCost)?.let {
            maxX = minOf(maxX, it)
        }

        if (abilityCost == AbilityCost.LoyaltyX) {
            val loyalty = sourceId?.let { state.getEntity(it)?.get<CountersComponent>() }
                ?.getCount(CounterType.LOYALTY) ?: 0
            maxX = minOf(maxX, loyalty + loyaltySurcharge)
        }

        // Cap by the graveyard cards an ExileXFromGraveyard cost could actually exile. The cap must
        // honor the cost's own filter, not just the graveyard size: Winter, Cursed Rider exiles X
        // *artifact* cards, so a graveyard of five with two artifacts affords X = 2, not X = 5.
        // Offering the larger X would let the player pick an activation whose payment then fails in
        // CostHandler (which does apply the filter). A filter-less cost (Necropolis Fiend) matches
        // every card, so this stays the plain graveyard size there.
        val exileXCosts = when (abilityCost) {
            is AbilityCost.Composite -> abilityCost.costs.filterIsInstance<AbilityCost.ExileXFromGraveyard>()
            is AbilityCost.ExileXFromGraveyard -> listOf(abilityCost)
            else -> emptyList()
        }
        if (exileXCosts.isNotEmpty()) {
            exileXCosts.forEach { cost ->
                maxX = minOf(maxX, exileXCandidateCount(state, playerId, cost, sourceId))
            }
        }

        // Cap by the hand cards a DiscardX cost could discard (honouring its filter), for the
        // case where a `{X}` mana symbol makes this an X-picker ability. A measured discard
        // ("discard a card with mana value X") bounds X by the cards' mana values instead: X can't
        // exceed the highest mana value among the matching hand cards (Knollspine Invocation's
        // `{X}` picker), and the selection pause offers only cards measuring exactly X.
        val allDiscardXCosts = when (abilityCost) {
            is AbilityCost.Composite -> abilityCost.costs.filterIsInstance<AbilityCost.DiscardX>()
            is AbilityCost.DiscardX -> listOf(abilityCost)
            else -> emptyList()
        }
        allDiscardXCosts.filter { it.count != null }.forEach { cost ->
            val fitting = com.wingedsheep.engine.mechanics.cost.CostDefinedX.discardCandidates(
                state, playerId, sourceId, cost, predicateEvaluator
            )
            maxX = minOf(maxX, fitting.maxOfOrNull { com.wingedsheep.engine.mechanics.ManaValues.of(state, it) } ?: 0)
        }
        val discardXCosts = allDiscardXCosts.filter { it.count == null }
        if (discardXCosts.isNotEmpty()) {
            val hand = state.getZone(ZoneKey(playerId, Zone.HAND)).filter { it != sourceId }
            val projected = state.projectedState
            val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
            discardXCosts.forEach { cost ->
                maxX = minOf(maxX, hand.count { predicateEvaluator.matches(state, projected, it, cost.filter, context) })
            }
        }

        // Cap by the hand cards a RevealX cost could reveal, when a `{X}` mana symbol makes this an
        // X-picker ability.
        val revealXCosts = when (abilityCost) {
            is AbilityCost.Composite -> abilityCost.costs.filterIsInstance<AbilityCost.RevealX>()
            is AbilityCost.RevealX -> listOf(abilityCost)
            else -> emptyList()
        }
        revealXCosts.forEach { cost -> maxX = minOf(maxX, findDiscardTargets(state, playerId, cost.filter, sourceId).size) }

        // Cap by the counters available for any X-valued counter-removal cost. Use projected
        // battlefield characteristics so animated/type-changing permanents are included correctly.
        val removeXAtoms = when (abilityCost) {
            is AbilityCost.Atom -> listOfNotNull(abilityCost.atom as? CostAtom.RemoveCounters)
                .filter { it.count is com.wingedsheep.sdk.scripting.values.DynamicAmount.XValue }
            is AbilityCost.Composite -> abilityCost.costs.mapNotNull {
                when (it) {
                    is AbilityCost.Atom -> (it.atom as? CostAtom.RemoveCounters)
                        ?.takeIf { atom -> atom.count is com.wingedsheep.sdk.scripting.values.DynamicAmount.XValue }
                    else -> null
                }
            }
            else -> emptyList()
        }
        if (removeXAtoms.isNotEmpty()) {
            val counterCaps = removeXAtoms.map { atom ->
                    // A self-scoped removal ("remove any number of counters from ~") comes off the
                    // source alone; counting every matching permanent would overstate the cap.
                    if (atom.self) {
                        val type = atom.counterType
                        val counters = sourceId?.let { state.getEntity(it)?.get<CountersComponent>() }
                        return@map if (type != null) counters?.getCount(type) ?: 0
                        else counters?.counters?.values?.sum() ?: 0
                    }
                    CounterRemovalPool.available(state, playerId, atom, sourceId, predicateEvaluator)
                }
            if (counterCaps.isNotEmpty()) maxX = minOf(maxX, counterCaps.minOrNull()!!)
        }

        // Cap by untapped matching permanents if TapXPermanents
        val tapXCost = when (abilityCost) {
            is AbilityCost.TapXPermanents -> abilityCost
            is AbilityCost.Composite -> abilityCost.costs.filterIsInstance<AbilityCost.TapXPermanents>().firstOrNull()
            else -> null
        }
        if (tapXCost != null) {
            maxX = minOf(
                maxX,
                findAbilityTapTargets(
                    state, playerId, tapXCost.filter,
                    excludeEntityId = abilityCost.tapXExcludedSource(sourceId), sourceId = sourceId
                ).size
            )
        }

        // Cap by life total if PayXLife. Per CR 119.4 a player may pay an amount of life greater
        // than 0 only if their life total is at least that amount — so X can be as large as the
        // player's current life, paying down to exactly 0 (they then lose to a state-based action
        // per CR 104.3b/704.5, but the payment itself is legal).
        val hasPayXLife = when (abilityCost) {
            is AbilityCost.PayXLife -> true
            is AbilityCost.Composite -> abilityCost.costs.any { it is AbilityCost.PayXLife }
            else -> false
        }
        if (hasPayXLife) {
            // CR 810.9a — team's shared total; CR 119.8 / Karn's Sylex — none payable at all.
            val life = if (state.isLifePaymentBlocked(playerId, lifePurpose)) 0 else state.lifeTotal(playerId)
            maxX = minOf(maxX, life.coerceAtLeast(0))
        }

        return maxX
    }

    companion object {
        /** The "choose what to tap" payload for [atom], offering [candidates]. */
        fun tapCostInfo(atom: CostAtom.TapPermanents, candidates: List<EntityId>): AdditionalCostData =
            AdditionalCostData(
                description = atom.description.replaceFirstChar { it.uppercase() },
                costType = "TapPermanents",
                validTapTargets = candidates,
                tapCount = atom.count,
            )
    }
}
