package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.mechanics.mana.withTapProduction
import com.wingedsheep.engine.mechanics.mana.allocateFloating
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CostPaymentContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.CounterEffect
import com.wingedsheep.sdk.scripting.effects.CounterTarget
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource

/**
 * Single, shared engine service that owns paying every [PayCost] variant.
 *
 * Before this existed, five consumers (morph turn-face-up, PayOrSuffer, AnyPlayerMayPay, chain-copy,
 * and the face-up legal-action enumerator) each carried their own `when (cost: PayCost)` switch, each
 * covering a *different, incomplete* subset of the ten variants — so a cost that worked as a morph
 * cost could silently fail as a punisher cost and vice-versa. This service consolidates the two
 * questions every one of them asks:
 *
 * - [canAfford] — the affordability pre-check (CR 118.3). Pure and allocation-light enough to run in
 *   legal-action enumeration; never mutates or prompts.
 * - [pay] — performs the payment, pausing with the right decision (battlefield targeting for
 *   sacrifice / return / tap, card-selection for discard / exile / reveal, yes/no for mana / life,
 *   option-pick for [PayCost.Choice]) and resuming through a single
 *   [com.wingedsheep.engine.core.CostPaymentContinuation].
 *
 * It is deliberately *not* a lowering of costs into effects (a cost is checked, atomic, and can't be
 * responded to — categorically not an effect): [PayCost] stays the authoring vocabulary; this is just
 * the one place that executes it.
 *
 * The payment-performing mutations ([performPayment]) live here too so the resumer is a thin caller.
 */
class CostPaymentService(private val services: EngineServices) {
    private val predicateEvaluator = services.predicateEvaluator

    private val decisionHandler = DecisionHandler()

    // ---------------------------------------------------------------------------------------------
    // Affordability (CR 118.3) — pure, no mutation, safe for the legal-action hot path.
    // ---------------------------------------------------------------------------------------------

    /**
     * Whether [payerId] can pay [cost].
     *
     * The candidate domain for a battlefield selection cost is *source-relative*: the atom's own
     * `excludeSelf` flag decides whether [sourceId] is in it ("sacrifice **another** creature" vs
     * "sacrifice a creature", which the source itself may pay — CR 601.2h). Affordability, the
     * prompt this service builds, and final payment validation all read that one rule, so they can
     * never disagree about which permanents are payable.
     *
     * Delegates to the [companion][Companion] form so legal-action enumerators
     * (e.g. `TurnFaceUpEnumerator`) can call affordability directly with just a [ManaSolver] —
     * one implementation, shared between the payment service and the hot enumeration path.
     */
    fun canAfford(
        state: GameState,
        payerId: EntityId,
        cost: PayCost,
        sourceId: EntityId
    ): Boolean = canAfford(state, payerId, cost, sourceId, services.manaSolver, predicateEvaluator)

    // ---------------------------------------------------------------------------------------------
    // Pay — build the right prompt and push a single continuation.
    // ---------------------------------------------------------------------------------------------

    /**
     * Attempt to pay [cost]. Returns [PaymentResult.Unaffordable] synchronously when the payer can't
     * pay; otherwise returns [PaymentResult.Pending] with a [CostPaymentContinuation] pushed. The
     * terminal paid/declined outcome (and the [ctx] follow-up) is realized when that continuation
     * resumes.
     */
    fun pay(
        state: GameState,
        payerId: EntityId,
        cost: PayCost,
        sourceId: EntityId,
        ctx: CostPaymentContext = CostPaymentContext()
    ): PaymentResult {
        val resolved = resolve(state, cost, sourceId)
        if (!canAfford(state, payerId, resolved, sourceId)) {
            return PaymentResult.Unaffordable(state)
        }
        val sourceSnapshot = ctx.effectContext?.lastKnownSourceSnapshot
        val sourceName = if (sourceSnapshot?.wasFaceDown == true) "Face-down source" else
            state.getEntity(sourceId)?.get<CardComponent>()?.name ?: sourceSnapshot?.name ?: "the source"
        // The one source-relative candidate domain — the same list affordability counted above and
        // the resumer validates the response against.
        val candidates = selectionCandidates(state, payerId, resolved, sourceId, predicateEvaluator = predicateEvaluator).orEmpty()

        return when (resolved) {
            is PayCost.Choice -> choicePrompt(state, payerId, resolved, sourceId, sourceName, ctx)
            // resolve() only yields OwnManaCost when unresolvable, and canAfford already rejected it.
            is PayCost.OwnManaCost -> PaymentResult.Unaffordable(state)
            // Lowered to a concrete PayLife by PayOrSufferExecutor, the only caller that holds the
            // EffectContext its amount may need. Reaching the generic cost-payment service means it
            // was used as a spell/ability cost, where no such context exists.
            is PayCost.DynamicLife -> PaymentResult.Unaffordable(state)
            is PayCost.Atom -> when (val atom = resolved.atom) {
                is CostAtom.Mana ->
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "Pay ${atom.cost}?", "Pay ${atom.cost}")
                is CostAtom.PayLife -> {
                    val life = CostAtomAmounts.life(state, atom, payerId, predicateEvaluator, sourceId)
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "Pay $life life?", "Pay $life life")
                }
                // Nothing to select — every card goes — so this is a yes/no like a random discard.
                is CostAtom.DiscardHand ->
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "Discard your hand?", "Discard hand")
                is CostAtom.Discard ->
                    if (atom.random) {
                        val word = if (atom.count == 1) "a card" else "${atom.count} cards"
                        yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "Discard $word at random?", "Discard")
                    } else {
                        selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = false)
                    }
                is CostAtom.ExileFrom ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = atom.zone == Zone.BATTLEFIELD)
                // Collect evidence N (CR 701.59a) — the whole graveyard is selectable and the gate
                // is the summed mana value, so the count cap is simply "all of them".
                //
                // This is the resolution-time `PayCost` rail (ward, "unless you …"): it has no
                // target list of its own, so a target-derived threshold would read 0 here. Nothing
                // prints one on this rail — the derived shape is a cast-time additional cost, where
                // `CastSpellHandler` prices it from the announced targets.
                is CostAtom.CollectEvidence ->
                    selectionPrompt(
                        state, payerId, resolved, sourceId, sourceName, ctx, candidates, candidates.size,
                        useTargetingUI = false,
                        minTotalManaValue = com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                            .evaluate(state, atom.amount),
                    )
                // Milling takes no selection — the cards are the top of the library — so this is a
                // plain yes/no like paying life.
                is CostAtom.Mill ->
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "${atom.description.replaceFirstChar { it.uppercase() }}?", atom.description.replaceFirstChar { it.uppercase() })
                // Same shape as Mill: the cards are the top of the library, so there is nothing to
                // select and the prompt is a plain yes/no.
                is CostAtom.ExileTopOfLibrary ->
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "${atom.description.replaceFirstChar { it.uppercase() }}?", atom.description.replaceFirstChar { it.uppercase() })
                is CostAtom.RevealFromHand ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = false)
                is CostAtom.PutOnLibrary ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = false)
                is CostAtom.Sacrifice ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = true)
                is CostAtom.ReturnToHand ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = true)
                is CostAtom.TapPermanents ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, atom.count, useTargetingUI = true)
                // Activated-ability-scoped (see canAfford below, which reports it unaffordable as a
                // PayCost) — unreachable, but a yes/no is its shape if it is ever wired up.
                is CostAtom.PutCountersOnSelf ->
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "${atom.description}?", atom.description)
                // Tourach's Chant / Thelon's Chant — the payer picks which of their permanents
                // takes the counter, on the battlefield rather than in an overlay.
                is CostAtom.PutCountersOnPermanent ->
                    selectionPrompt(state, payerId, resolved, sourceId, sourceName, ctx, candidates, 1, useTargetingUI = true)
                is CostAtom.PayPlayerCounters -> {
                    val label = atom.description.replaceFirstChar { it.uppercase() }
                    yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, "$label?", label)
                }
                is CostAtom.RemoveCounters -> {
                    val count = when (val c = atom.count) {
                        is com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed -> c.amount
                        else -> 0
                    }
                    if (atom.self) {
                        // Self-removal: no permanent selection needed, just confirm
                        val prompt = atom.description
                        yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, prompt, prompt)
                    } else {
                        if (candidates.isEmpty()) {
                            return PaymentResult.Unaffordable(state)
                        }
                        // A typed counter cost is player-distributed: selecting the same entity
                        // multiple times assigns multiple counters to it. Any-type costs remain
                        // auto-resolved because their counter type must be chosen per removal.
                        val counterType = atom.counterType
                        if (counterType != null && count > 0) {
                            val limits = candidates.associateWith { id ->
                                state.getEntity(id)?.get<CountersComponent>()?.getCount(counterType) ?: 0
                            }.filterValues { it > 0 }
                            selectionPrompt(
                                state, payerId, resolved, sourceId, sourceName, ctx,
                                limits.keys.toList(), count, useTargetingUI = true,
                                selectionLimits = limits
                            )
                        } else {
                            val prompt = "Remove $atom?"
                            yesNoPrompt(state, payerId, resolved, sourceId, sourceName, ctx, prompt, prompt.removeSuffix("?"))
                        }
                    }
                }
                // Reading a secret note off the source permanent is activated-ability-only; as a
                // PayCost there is no such source, so it fails closed like the two below.
                is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType -> PaymentResult.Unaffordable(state)
                // Unattaching reads the source's own attachment; a PayCost has no such source, so
                // it fails closed like its neighbours.
                is CostAtom.Unattach -> PaymentResult.Unaffordable(state)
                // VariablePermanents is an activated-ability-only cost, never a PayCost.
                is CostAtom.VariablePermanents -> PaymentResult.Unaffordable(state)
                // Casting-only today (Soulblast); no printed "unless you sacrifice all …" exists.
                is CostAtom.SacrificeAll -> PaymentResult.Unaffordable(state)
                // Likewise ExileFromGraveyardForTotal: canAfford reports it unaffordable as a
                // PayCost, so this is unreachable and fails closed rather than half-prompting.
                is CostAtom.ExileFromGraveyardForTotal -> PaymentResult.Unaffordable(state)
            }
        }
    }

    private fun yesNoPrompt(
        state: GameState,
        payerId: EntityId,
        cost: PayCost,
        sourceId: EntityId,
        sourceName: String,
        ctx: CostPaymentContext,
        prompt: String,
        yesText: String
    ): PaymentResult {
        // A pay-or-suffer caller names what declining costs: "Pay {E}, or sacrifice Static Prison?"
        // A successful counter payment ends an offer chain. Declining passes the question
        // along, so show what paying does instead of rendering the next player's nested offer.
        val counter = ctx.onPaid as? CounterEffect
        val countering = counter?.targetSource == CounterTargetSource.TriggeringEntity &&
            counter.target == CounterTarget.Spell
        val spellName = if (countering) ctx.effectContext?.triggerContext?.triggeringSpellName
            ?.takeIf { it.isNotBlank() } ?: "that spell" else null
        val consequence = if (countering) null else ctx.consequence
        val result = decisionHandler.createYesNoDecision(
            state = state,
            playerId = payerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = when {
                spellName != null -> "${prompt.removeSuffix("?")} to counter $spellName?"
                consequence != null -> "${prompt.removeSuffix("?")}, or $consequence?"
                else -> prompt
            },
            yesText = yesText,
            noText = consequence?.replaceFirstChar { it.uppercase() } ?: "Don't pay",
            phase = DecisionPhase.RESOLUTION,
            answer = continuation(payerId, sourceId, sourceName, cost, ctx)
        )
        val decision = result.pendingDecision!!
        return PaymentResult.Pending(result.state, decision, result.events)
    }

    private fun selectionPrompt(
        state: GameState,
        payerId: EntityId,
        cost: PayCost,
        sourceId: EntityId,
        sourceName: String,
        ctx: CostPaymentContext,
        options: List<EntityId>,
        count: Int,
        useTargetingUI: Boolean,
        /**
         * Floor on the summed mana value of the selection — collect evidence N (CR 701.59a), the
         * one cost here whose constraint is a sum rather than a count. Null for every other cost.
         * `minSelections` stays 0 regardless: this whole context is "pay or decline", and an empty
         * selection is the decline.
         */
        minTotalManaValue: Int? = null,
        selectionLimits: Map<EntityId, Int>? = null
    ): PaymentResult {
        val result = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = payerId,
            sourceId = sourceId,
            sourceName = sourceName,
            // As in [yesNoPrompt], a pay-or-suffer caller names what declining costs.
            prompt = cost.description.replaceFirstChar { it.uppercase() } +
                (ctx.consequence?.let { ", or $it?" } ?: "?"),
            options = options,
            minSelections = 0,
            maxSelections = count,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            useTargetingUI = useTargetingUI,
            minTotalManaValue = minTotalManaValue,
            selectionLimits = selectionLimits,
            answer = continuation(payerId, sourceId, sourceName, cost, ctx)
        )
        val decision = result.pendingDecision!!
        return PaymentResult.Pending(result.state, decision, result.events)
    }

    private fun choicePrompt(
        state: GameState,
        payerId: EntityId,
        cost: PayCost.Choice,
        sourceId: EntityId,
        sourceName: String,
        ctx: CostPaymentContext
    ): PaymentResult {
        // Offer only options the payer can actually pay; index 0..affordable.size-1 maps positionally,
        // and the trailing option (the consequence, or "Don't pay") means decline.
        val affordable = cost.options.filter { canAfford(state, payerId, it, sourceId) }
        val labels = affordable.map(::payCostOptionLabel) +
            (ctx.consequence?.replaceFirstChar { it.uppercase() } ?: "Don't pay")
        // Store the reduced (affordable-only) Choice so the resumer can map the option index directly.
        val reduced = PayCost.Choice(affordable)
        val result = state.suspendForDecision(
            question = { id -> ChooseOptionDecision(
                id = id,
                playerId = payerId,
                prompt = "Choose one:",
                context = DecisionContext(sourceId = sourceId, sourceName = sourceName, phase = DecisionPhase.RESOLUTION),
                options = labels
            ) },
            answer = continuation(payerId, sourceId, sourceName, reduced, ctx)
        )
        return PaymentResult.Pending(result.state, result.pendingDecision!!, result.events)
    }

    private fun continuation(
        payerId: EntityId,
        sourceId: EntityId,
        sourceName: String,
        cost: PayCost,
        ctx: CostPaymentContext
    ): CostPaymentContinuation = CostPaymentContinuation(
        payerId = payerId,
        sourceId = sourceId,
        sourceName = sourceName,
        cost = cost,
        onPaid = ctx.onPaid,
        objectReferences = ctx.objectReferences,
        onDeclined = ctx.onDeclined,
        targets = ctx.targets,
        namedTargets = ctx.namedTargets,
        storedCollections = ctx.storedCollections,
        effectContext = ctx.effectContext,
        consequence = ctx.consequence,
    )

    // ---------------------------------------------------------------------------------------------
    // Perform payment — mutate state once the payer has committed. Called by the resumer.
    // ---------------------------------------------------------------------------------------------

    /**
     * Apply the payment for [cost], where [selected] maps each entity the payer chose to the number
     * of units assigned to it (empty for yes/no costs and random discard). Returns the new state, the emitted
     * events, and whether the payment actually completed (mana solving can still fail defensively).
     *
     * [cost] must already be resolved ([PayCost.OwnManaCost] mapped to a [PayCost.Atom] CostAtom.Mana) and, for
     * [PayCost.Choice], a single chosen sub-cost — the resumer never calls this with a Choice.
     */
    fun performPayment(
        state: GameState,
        payerId: EntityId,
        cost: PayCost,
        sourceId: EntityId,
        selected: Map<EntityId, Int>,
        /**
         * For a [CostAtom.Mill]: the count the payer chose when the order of their mill
         * replacements changes it ([millOrderOutcomes]); ignored otherwise.
         */
        millCount: Int? = null
    ): CostPaymentExecution = when (cost) {
        is PayCost.OwnManaCost -> CostPaymentExecution(state, emptyList(), success = false)
        is PayCost.Choice -> CostPaymentExecution(state, emptyList(), success = false)
        // See pay(): only reachable when used outside PayOrSuffer, where the amount is unknowable.
        is PayCost.DynamicLife -> CostPaymentExecution(state, emptyList(), success = false)
        is PayCost.Atom -> when (val atom = cost.atom) {
            is CostAtom.Mana -> payMana(state, payerId, atom.cost, sourceId)
            is CostAtom.PayLife -> payLife(state, payerId, CostAtomAmounts.life(state, atom, payerId, predicateEvaluator, sourceId))
            is CostAtom.Discard ->
                if (atom.random) discardRandom(state, payerId, atom.filter, atom.count)
                else discardSelected(state, payerId, selected.keys.toList())
            is CostAtom.DiscardHand -> discardHand(state, payerId)
            is CostAtom.ExileFrom -> exileSelected(state, payerId, selected.keys.toList(), atom.zone)
            is CostAtom.CollectEvidence ->
                when (
                    val result = com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.collect(
                        services.zones,
                        state, payerId,
                        com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                            .evaluate(state, atom.amount),
                        selected.keys.toList(),
                        state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Collect evidence",
                        linkToSourceId = sourceId.takeIf { atom.linkToSource },
                    )
                ) {
                    is com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.Result.Success ->
                        CostPaymentExecution(result.state, result.events, success = true)
                    is com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.Result.Failure ->
                        CostPaymentExecution(state, emptyList(), success = false)
                }
            is CostAtom.Mill -> millTop(state, payerId, atom.count, millCount)
            is CostAtom.ExileTopOfLibrary -> exileTop(state, payerId, atom.count)
            is CostAtom.RevealFromHand -> revealSelected(state, payerId, selected.keys.toList())
            is CostAtom.PutOnLibrary -> PutOnLibraryCost.pay(state, services.zones, payerId, atom, selected.keys.toList())
            is CostAtom.Sacrifice -> sacrificeSelected(state, payerId, selected.keys.toList())
            is CostAtom.ReturnToHand -> returnSelected(state, selected.keys.toList())
            is CostAtom.TapPermanents -> tapSelected(state, selected.keys.toList())
            // Not offered as a PayCost (canAfford reports it unaffordable) — an activated-ability
            // cost is paid through CostHandler.payAtom, which owns the counter-placement path.
            is CostAtom.PutCountersOnSelf -> CostPaymentExecution(state, emptyList(), success = false)
            is CostAtom.PutCountersOnPermanent ->
                putCountersOnSelected(state, payerId, selected.keys.toList(), atom.counterType, atom.count)
            is CostAtom.PayPlayerCounters -> {
                val amount = (atom.amount as? DynamicAmount.Fixed)?.amount
                val result = amount?.let { PlayerCounterPayment.pay(state, payerId, atom.counterType, it) }
                if (result == null) CostPaymentExecution(state, emptyList(), false)
                else CostPaymentExecution(result.first, result.second, true)
            }
            is CostAtom.RemoveCounters -> performRemoveCounters(state, payerId, atom, sourceId, selected)
            // Likewise activated-ability-only — see the prompt branch above.
            is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType -> CostPaymentExecution(state, emptyList(), success = false)
            // Likewise activated-ability-only — see the prompt branch above.
            is CostAtom.Unattach -> CostPaymentExecution(state, emptyList(), success = false)
            // VariablePermanents is an activated-ability-only cost, never a PayCost.
            is CostAtom.VariablePermanents -> CostPaymentExecution(state, emptyList(), success = false)
            is CostAtom.SacrificeAll -> CostPaymentExecution(state, emptyList(), success = false)
            // Likewise ExileFromGraveyardForTotal — see the prompt branch above.
            is CostAtom.ExileFromGraveyardForTotal ->
                CostPaymentExecution(state, emptyList(), success = false)
        }
    }

    private fun performRemoveCounters(
        state: GameState,
        payerId: EntityId,
        atom: CostAtom.RemoveCounters,
        sourceId: EntityId,
        selected: Map<EntityId, Int>
    ): CostPaymentExecution {
        val required = when (val c = atom.count) {
            is com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed -> c.amount
            else -> return CostPaymentExecution(state, emptyList(), success = false)
        }
        var newState = state
        val events = mutableListOf<GameEvent>()
        val counterType = atom.counterType?.let {
            it
        }

        var remaining = required
        if (atom.self) {
            // Match affordability even when the source has never had counters.
            if (required == 0) return CostPaymentExecution(state, emptyList(), success = true)
            val selfId = sourceId
            val container = newState.getEntity(selfId)
                ?: return CostPaymentExecution(state, emptyList(), success = false)
            val counters = container.get<CountersComponent>()
                ?: return CostPaymentExecution(state, emptyList(), success = false)
            if (counterType != null) {
                if (CounterRemovalPool.countersOn(newState, selfId, counterType) < required) {
                    return CostPaymentExecution(state, emptyList(), success = false)
                }
                newState = newState.updateEntity(selfId) { c ->
                    c.with(counters.withRemoved(counterType, required))
                }
                events.add(CountersRemovedEvent(selfId, counterType, required, container.get<CardComponent>()?.name ?: "Permanent", removedBy = payerId))
                remaining = 0
            } else {
                var selfRemaining = required
                for ((type, available) in CounterRemovalPool.removable(newState, selfId)) {
                    if (selfRemaining == 0) break
                    val toRemove = minOf(selfRemaining, available)
                    newState = newState.updateEntity(selfId) { c ->
                        val current = c.get<CountersComponent>()
                            ?: return@updateEntity c
                        c.with(current.withRemoved(type, toRemove))
                    }
                    events.add(
                        CountersRemovedEvent(
                            selfId,
                            type,
                            toRemove,
                            container.get<CardComponent>()?.name ?: "Permanent",
                            removedBy = payerId
                        )
                    )
                    selfRemaining -= toRemove
                }
                remaining = selfRemaining
            }
        } else if (counterType != null && selected.isNotEmpty()) {
            val totalSelected = selected.values.sum()
            if (selected.values.any { it <= 0 } || totalSelected != required) {
                return CostPaymentExecution(state, emptyList(), success = false)
            }
            val removals = selected.map { (entityId, count) ->
                DistributedCounterRemoval(entityId, counterType.printed, count)
            }
            return applyDistributedCounterRemovals(newState, payerId, atom, removals, sourceId, predicateEvaluator = predicateEvaluator)
        } else {
            // Auto-resolve: remove from the pool members with the most counters first
            val candidates = CounterRemovalPool.members(newState, payerId, atom, sourceId, predicateEvaluator)
                .sortedByDescending { CounterRemovalPool.countersOn(newState, it, counterType) }
            for (entityId in candidates) {
                if (remaining <= 0) break
                val container = newState.getEntity(entityId) ?: continue
                val name = container.get<CardComponent>()?.name ?: "Permanent"
                for ((type, available) in CounterRemovalPool.removable(newState, entityId).entries.sortedByDescending { it.value }) {
                    if (!atom.accepts(type) || available <= 0) continue
                    val toRemove = minOf(remaining, available)
                    newState = newState.updateEntity(entityId) { c ->
                        c.with(requireNotNull(c.get<CountersComponent>()).withRemoved(type, toRemove))
                    }
                    events.add(CountersRemovedEvent(entityId, type, toRemove, name, removedBy = payerId))
                    remaining -= toRemove
                    if (remaining == 0) break
                }
            }
        }
        return CostPaymentExecution(newState, events, success = remaining <= 0)
    }

    private fun payMana(state: GameState, payerId: EntityId, manaCost: ManaCost, sourceId: EntityId): CostPaymentExecution {
        val playerEntity = state.getEntity(payerId) ?: return CostPaymentExecution(state, emptyList(), false)
        val poolComponent = playerEntity.get<ManaPoolComponent>() ?: ManaPoolComponent()
        val pool = ManaPool(
            poolComponent.white, poolComponent.blue, poolComponent.black,
            poolComponent.red, poolComponent.green, poolComponent.colorless,
            restrictedMana = poolComponent.restrictedMana,
            snowMana = poolComponent.snowMana,
            manaUnits = poolComponent.manaUnits,
            snowColorless = poolComponent.snowColorless
        ).withSpendingColors(state, payerId)

        // Spend floating mana first, then tap sources for the remainder.
        val paymentContext = SpellPaymentContext.forResolutionCost(manaCost)
        val partial = pool.payPartial(manaCost, paymentContext)
        var combined = pool
        var current = state
        val events = mutableListOf<GameEvent>()

        if (!partial.remainingCost.isEmpty()) {
            val solution = services.manaSolver.solve(current, payerId, partial.remainingCost, spellContext = paymentContext)
                ?: return CostPaymentExecution(state, emptyList(), false)
            val (afterTaps, tapEvents) = services.manaAbilitySideEffectExecutor
                .tapSourcesWithSideEffects(current, solution, payerId)
            current = afterTaps
            events.addAll(tapEvents)
            combined = combined.withTapProduction(state, solution)
        }

        val payment = combined.allocateFloating(manaCost, paymentContext)
            ?: return CostPaymentExecution(state, emptyList(), false)
        val newPool = payment.pool
        current = current.updateEntity(payerId) {
            it.with(poolComponent.copy(
                white = newPool.white, blue = newPool.blue, black = newPool.black,
                red = newPool.red, green = newPool.green, colorless = newPool.colorless,
                restrictedMana = newPool.restrictedMana, snowMana = newPool.snowMana,
                manaUnits = newPool.manaUnits, snowColorless = newPool.snowColorless,
            ))
        }

        val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "the source"
        events.add(
            ManaSpentEvent(
                playerId = payerId,
                reason = "Pay cost for $sourceName",
                white = payment.spent.white,
                blue = payment.spent.blue,
                black = payment.spent.black,
                red = payment.spent.red,
                green = payment.spent.green,
                colorless = payment.spent.colorless
            )
        )
        return CostPaymentExecution(current, events, success = true)
    }

    private fun payLife(state: GameState, payerId: EntityId, amount: Int): CostPaymentExecution {
        if (amount >= CostAtomAmounts.UNPRICEABLE) return CostPaymentExecution(state, emptyList(), success = false)
        val (newState, events) = LifePaymentService.pay(services.zones, state, payerId, amount)
            ?: return CostPaymentExecution(state, emptyList(), success = false)
        return CostPaymentExecution(newState, events, success = true)
    }

    private fun discardSelected(state: GameState, payerId: EntityId, selected: List<EntityId>): CostPaymentExecution {
        // Through the shared discard path, so a card-intrinsic discard replacement (madness,
        // CR 702.35a) applies to a card discarded to pay a cost just as it does anywhere else.
        val result = services.zones.discardCards(state, payerId, selected)
        return CostPaymentExecution(result.state, result.events, success = true)
    }

    /**
     * Discard every card in [payerId]'s hand as a cost payment. An empty hand is a successful
     * payment of nothing (CR 118.3), not a failure.
     */
    private fun discardHand(state: GameState, payerId: EntityId): CostPaymentExecution {
        val hand = state.getZone(ZoneKey(payerId, Zone.HAND)).toList()
        if (hand.isEmpty()) return CostPaymentExecution(state, emptyList(), success = true)
        val result = services.zones.discardCards(state, payerId, hand)
        return CostPaymentExecution(result.state, result.events, success = true)
    }

    private fun discardRandom(state: GameState, payerId: EntityId, filter: GameObjectFilter, count: Int): CostPaymentExecution {
        val handZone = ZoneKey(payerId, Zone.HAND)
        val context = PredicateContext(controllerId = payerId)
        val valid = state.getZone(handZone).filter {
            predicateEvaluator.matches(state, state.projectedState, it, filter, context)
        }
        if (valid.isEmpty()) return CostPaymentExecution(state, emptyList(), success = false)

        val (shuffled, stateAfterShuffle) = state.nextRandom { shuffle(valid) }
        val toDiscard = shuffled.take(count)
        val result = services.zones.discardCards(stateAfterShuffle, payerId, toDiscard)
        val events = if (toDiscard.isEmpty()) result.events else result.events +
            com.wingedsheep.engine.core.PlayerActionTakenEvent(payerId, "Discarded at random", randomChoice = true)
        return CostPaymentExecution(result.state, events, success = true)
    }

    /**
     * The distinct counts a [cost] that mills could come to for [payerId] when the order of their
     * mill replacements matters (CR 616.1), or null when it isn't a mill or no order matters.
     */
    fun millOrderOutcomes(state: GameState, payerId: EntityId, cost: PayCost): List<KeywordActionAmountModifier.AmountOutcome>? {
        val atom = (cost as? PayCost.Atom)?.atom as? CostAtom.Mill ?: return null
        return KeywordActionAmountModifier.millOutcomes(state, payerId, atom.count, predicateEvaluator)
            .takeIf { it.size > 1 }
    }

    /**
     * Mill the top [count] cards as a cost payment (CR 701.17a). Mirrors `CostHandler.payAtom`'s
     * mill branch: the announced count runs through the [KeywordActionAmountModifier] replacement chokepoint
     * (CR 616.1) and the library→graveyard moves go through [ZoneTransitionService] so mill triggers
     * and animations see the canonical zone changes.
     */
    private fun millTop(state: GameState, payerId: EntityId, count: Int, chosenCount: Int?): CostPaymentExecution {
        // When the replacements' order matters the payer chose a count first (the resumer's
        // second step); without one — or with one no order produces — the payment fails closed.
        val outcomes = KeywordActionAmountModifier.millOutcomes(state, payerId, count, predicateEvaluator)
        val effectiveCount = outcomes.singleOrNull()?.count
            ?: chosenCount?.takeIf { chosen -> outcomes.any { it.count == chosen } }
            ?: return CostPaymentExecution(state, emptyList(), success = false)
        val milled = state.getZone(ZoneKey(payerId, Zone.LIBRARY)).take(effectiveCount)
        val result = services.zones.moveToZoneBatch(state, milled, Zone.GRAVEYARD)
        val (newState, milledEvent) = ZoneTransitionService.trackMill(result.state, result.events, milled)
        return CostPaymentExecution(newState, result.events + listOfNotNull(milledEvent), success = true)
    }

    /**
     * The [CostAtom.ExileTopOfLibrary] payment: the top [count] cards straight to exile.
     *
     * Mirrors [millTop] except for the destination and the absent mill replacement — exiling from
     * the top is not milling (CR 701.17a), so the announced count is the paid count. [canAfford]
     * has already guaranteed the library is deep enough.
     */
    private fun exileTop(state: GameState, payerId: EntityId, count: Int): CostPaymentExecution {
        val exiled = state.getZone(ZoneKey(payerId, Zone.LIBRARY)).take(count)
        val result = services.zones.moveToZoneBatch(state, exiled, Zone.EXILE)
        return CostPaymentExecution(result.state, result.events, success = true)
    }

    private fun exileSelected(state: GameState, payerId: EntityId, selected: List<EntityId>, zone: Zone): CostPaymentExecution {
        val fromZone = ZoneKey(payerId, zone)
        val exileZone = ZoneKey(payerId, Zone.EXILE)
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (cardId in selected) {
            val name = newState.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown"
            val oldObjectRef = newState.objectRef(cardId)
            newState = newState.removeFromZone(fromZone, cardId).addToZone(exileZone, cardId)
            // Record the origin zone the way ZoneTransitionService does, so a later CR 610.3
            // "return it to its previous zone" (CardDestination.ToZoneExiledFrom) can put a card
            // exiled as a *cost* back where it came from instead of taking the fallback.
            newState = newState.updateEntity(cardId) { c -> c.with(ExiledFromZoneComponent(zone)) }
            events.add(ZoneChangeEvent(cardId, name, zone, Zone.EXILE, payerId, oldObject = oldObjectRef, newObject = newState.objectRef(cardId)))
        }
        return CostPaymentExecution(newState, events, success = true)
    }

    private fun revealSelected(state: GameState, payerId: EntityId, selected: List<EntityId>): CostPaymentExecution {
        // The cards stay in hand; revealing is purely informational.
        val names = selected.map { state.getEntity(it)?.get<CardComponent>()?.name ?: "Unknown" }
        val events = listOf(CardsRevealedEvent(payerId, selected, names, source = "Cost payment"))
        return CostPaymentExecution(state, events, success = true)
    }

    private fun sacrificeSelected(state: GameState, payerId: EntityId, selected: List<EntityId>): CostPaymentExecution {
        var newState = state
        val events = mutableListOf<GameEvent>()
        if (selected.isNotEmpty()) {
            val names = selected.map { newState.getEntity(it)?.get<CardComponent>()?.name ?: "Unknown" }
            events.add(PermanentsSacrificedEvent(payerId, selected, names))
            newState = ZoneTransitionService.trackPermanentSacrifice(newState, selected, payerId)
        }
        val transition = services.zones.moveToZoneBatch(newState, selected, Zone.GRAVEYARD)
        newState = transition.state
        events.addAll(transition.events)
        return CostPaymentExecution(newState, events, success = true)
    }

    private fun returnSelected(state: GameState, selected: List<EntityId>): CostPaymentExecution {
        if (selected.any { state.getEntity(it)?.get<CardComponent>() == null }) {
            return CostPaymentExecution(state, emptyList(), success = false)
        }
        // One event: every returned permanent leaves together ([ZoneTransitionService.moveToZoneBatch]).
        val result = services.zones.moveToZoneBatch(state, selected, Zone.HAND)
        return CostPaymentExecution(result.state, result.events, success = true)
    }

    /**
     * Put [count] counters of [counterType] on each selected permanent — the payment half of
     * [CostAtom.PutCountersOnPermanent]. Selection is a single permanent in every printed use, but
     * the loop costs nothing and keeps the shape uniform with the other selection payments.
     */
    private fun putCountersOnSelected(
        state: GameState,
        payerId: EntityId,
        selected: List<EntityId>,
        counterType: CounterType,
        count: Int
    ): CostPaymentExecution {
        if (selected.isEmpty()) return CostPaymentExecution(state, emptyList(), success = false)
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (permanentId in selected) {
            val container = newState.getEntity(permanentId) ?: continue
            // A cost's counters are still a placement (placement replacements apply), but not an
            // effect's — Doubling Season's "if an effect would put" passes them by.
            val placed = com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils.applyCounterPlacementModifiers(
                newState, permanentId, counterType, count, placerId = payerId,
                predicateEvaluator = predicateEvaluator, byEffect = false
            )
            if (placed <= 0) continue
            // Read the counters inside the update so a repeated id accumulates rather than
            // clobbering — no printed cost selects the same permanent twice, but the loop shouldn't
            // depend on that.
            newState = newState.updateEntity(permanentId) { c ->
                c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(counterType, placed))
            }
            val (marked, firstThisTurn, firstOfTypeThisTurn) = com.wingedsheep.engine.handlers.effects.DamageUtils
                .recordCounterPlacement(newState, permanentId, counterType, placerId = payerId)
            newState = marked
            events.add(
                com.wingedsheep.engine.core.CountersAddedEvent(
                    permanentId,
                    counterType,
                    placed,
                    container.get<CardComponent>()?.name ?: "Permanent",
                    firstThisTurn,
                    firstOfTypeThisTurn = firstOfTypeThisTurn,
                    placedBy = payerId
                )
            )
        }
        return CostPaymentExecution(newState, events, success = true)
    }

    private fun tapSelected(state: GameState, selected: List<EntityId>): CostPaymentExecution {
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (permanentId in selected) {
            val (tappedState, tapEvent) = tap(newState, permanentId)
            newState = tappedState
            events.addAll(tapEvent)
        }
        return CostPaymentExecution(newState, events, success = true)
    }

    // ---------------------------------------------------------------------------------------------
    // Shared helpers
    // ---------------------------------------------------------------------------------------------

    /** How many entities a selection cost requires; 0 for non-selection costs. */
    fun requiredCount(cost: PayCost): Int = when (cost) {
        is PayCost.Atom -> cost.atom.selectionCount
        // A life payment selects nothing, dynamic amount or not.
        is PayCost.OwnManaCost, is PayCost.Choice, is PayCost.DynamicLife -> 0
    }

    /**
     * Affordability + the pure cost-candidate reads live here so the one implementation is shared by
     * both the payment service (instance [pay]/[canAfford]) and legal-action enumeration, which has a
     * [ManaSolver] but not a full [EngineServices]. Everything here is pure and allocation-light
     * enough for the enumeration hot path — it never mutates or prompts.
     */
    companion object {

        /**
         * Whether [payerId] can pay [cost]; see the instance [canAfford]. Takes a bare [ManaSolver]
         * so legal-action enumerators can gate the action without constructing the full service.
         */
        fun canAfford(
            state: GameState,
            payerId: EntityId,
            cost: PayCost,
            sourceId: EntityId,
            manaSolver: ManaSolver,
            predicateEvaluator: PredicateEvaluator,
            /**
             * Why the cost is paid. Any purpose but [LifePaymentPurpose.OTHER] means it is paid to cast
             * a spell or activate an ability, which gates two things: a cost-scoped life prohibition
             * (Karn's Sylex) and the sacrifice pool, which then drops permanents no cost may sacrifice
             * ([SacrificeCostLegality], Angel of Jubilation). OTHER (a resolving spell's "unless you pay",
             * a morph cost) is reached by neither.
             */
            purpose: LifePaymentPurpose = LifePaymentPurpose.OTHER
        ): Boolean {
            return when (val c = resolve(state, cost, sourceId)) {
                // Only unresolvable own-mana-costs reach here (missing source/card component) — unpayable.
                is PayCost.OwnManaCost -> false
                // Unknowable without the resolving effect's context; see pay().
                is PayCost.DynamicLife -> false
                is PayCost.Choice -> c.options.any { canAfford(state, payerId, it, sourceId, manaSolver, predicateEvaluator = predicateEvaluator, purpose = purpose) }
                is PayCost.Atom -> when (val atom = c.atom) {
                    is CostAtom.Mana -> manaSolver.canPay(state, payerId, atom.cost,
                        spellContext = SpellPaymentContext.forResolutionCost(atom.cost))
                    // CR 119.4 — a player may pay life only if their life total is at least the amount; paying
                    // life that would reduce them to 0 or less is legal (they then lose as a state-based action).
                    is CostAtom.PayLife -> CostAtomAmounts.canPayLife( // CR 119.8 too
                        state, payerId, CostAtomAmounts.life(state, atom, payerId, predicateEvaluator, sourceId), purpose
                    )
                    // A same-name discard is wired for activated-ability costs only (see CostAtom.Discard.sameName).
                    is CostAtom.Discard -> !atom.sameName && !atom.distinctNames &&
                        domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator).size >= atom.count
                    // CR 118.3 — an empty hand discards nothing, and a cost of nothing is payable.
                    is CostAtom.DiscardHand -> true
                    // A processor-style move (destination = GRAVEYARD) is wired for activation and
                    // spell additional costs only; this "unless you pay" rail reports it unpayable.
                    // So is "exile a spell you control" (zone = STACK), an activation cost only.
                    is CostAtom.ExileFrom -> atom.exiles && atom.zone != Zone.STACK && run {
                        val candidates = domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator)
                        if (atom.distinctNames) distinctNameCount(state, candidates) >= atom.count
                        else candidates.size >= atom.count
                    }
                    // CR 701.59b — unpayable unless the graveyard's *total mana value* reaches N.
                    // Card count says nothing here: five lands total 0 and pay nothing.
                    is CostAtom.CollectEvidence ->
                        com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
                            .canCollect(
                                state, payerId,
                                com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                                    .evaluate(state, atom.amount),
                                predicateEvaluator = predicateEvaluator
                            )
                    // Activated-ability-only; nothing prompts or pays it as a PayCost, so it is
                    // reported unaffordable rather than offered into a dead payment path.
                    is CostAtom.ExileFromGraveyardForTotal -> false
                    // CR 701.17b — a mill cost is unpayable when the library holds fewer cards.
                    is CostAtom.Mill -> state.getZone(ZoneKey(payerId, Zone.LIBRARY)).size >= atom.count
                    // CR 118.3 — the top N cards have to be there to be exiled.
                    is CostAtom.ExileTopOfLibrary ->
                        state.getZone(ZoneKey(payerId, Zone.LIBRARY)).size >= atom.count
                    // A shared-color reveal is wired for activated-ability costs only (see CostAtom.RevealFromHand.sharedColor).
                    is CostAtom.RevealFromHand -> !atom.sharedColor &&
                        domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator).size >= atom.count
                    is CostAtom.PutOnLibrary -> domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator).size >= atom.count
                    is CostAtom.Sacrifice -> {
                        // Paid as part of casting or activating (not while something resolves), the
                        // pool drops what no cost may sacrifice (Angel of Jubilation).
                        val candidates = domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator)
                            .let { if (purpose == LifePaymentPurpose.OTHER) it else SacrificeCostLegality.sacrificeableForCost(state, it) }
                        if (atom.distinctNames) distinctNameCount(state, candidates) >= atom.count
                        else candidates.size >= atom.count
                    }
                    is CostAtom.ReturnToHand -> atom.exactly == null &&
                        domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator).size >= atom.count
                    is CostAtom.TapPermanents -> domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator).size >= atom.count
                    // Activated-ability cost only: no printed morph / "unless you …" cost puts
                    // counters on a permanent, and CostHandler owns the placement path.
                    is CostAtom.PutCountersOnSelf -> false
                    // Unpayable with nothing to put the counter on — which is the whole point of
                    // the punisher clause it backs.
                    is CostAtom.PutCountersOnPermanent -> domain(state, payerId, c, sourceId, predicateEvaluator = predicateEvaluator).isNotEmpty()
                    // Activated-ability cost only (it reads a note on the source permanent).
                    is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType -> false
                    // Activated-ability cost only (it reads the source's own attachment).
                    is CostAtom.Unattach -> false
                    is CostAtom.PayPlayerCounters ->
                        (atom.amount as? DynamicAmount.Fixed)?.let {
                            PlayerCounterPayment.available(state, payerId, atom.counterType) >= it.amount
                        } ?: false
                    is CostAtom.RemoveCounters -> {
                        val needed = when (val c = atom.count) {
                            is com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed -> c.amount
                            is com.wingedsheep.sdk.scripting.values.DynamicAmount.XValue -> 0
                            else -> 0
                        }
                        if (needed <= 0) return@canAfford true
                        if (atom.self) {
                            val counters = state.getEntity(sourceId)?.get<CountersComponent>() ?: return@canAfford false
                            val ct = atom.counterType?.let { it }
                            if (ct != null) counters.getCount(ct) >= needed
                            else counters.counters.values.sum() >= needed
                        } else {
                            CounterRemovalPool.available(state, payerId, atom, sourceId, predicateEvaluator) >= needed
                        }
                    }
                    // VariablePermanents is an activated-ability-only cost, never a PayCost.
                    is CostAtom.VariablePermanents -> false
                    // See pay(): casting-only today, never a PayCost.
                    is CostAtom.SacrificeAll -> false
                }
            }
        }

        /**
         * The objects [payerId] may pick to pay [cost] — the **one** source-relative candidate rule,
         * shared by [canAfford], the prompt [pay] builds, and the resumer's final validation, so
         * those three can never disagree about which objects are legal.
         *
         * The source-relative part is the atom's own `excludeSelf`: "sacrifice **another** creature"
         * excludes the cost's source, a plain "sacrifice a creature" does not — the source may pay
         * its own cost (CR 601.2h). A blanket source exclusion here is what made a self-inclusive
         * cost falsely unaffordable on a board holding only the source, and what let a self-exclusive
         * one be offered and then rejected at payment.
         *
         * Null for a cost with no object domain at all (mana, life, mill, self counter removal, the
         * activated-ability-only atoms, and the option pick of a [PayCost.Choice]). A domain is not
         * the same as a prompt: a random discard has a domain (the matching cards in hand) but is
         * paid with a yes/no.
         */
        fun selectionCandidates(
            state: GameState,
            payerId: EntityId,
            cost: PayCost,
            sourceId: EntityId,
            predicateEvaluator: PredicateEvaluator
        ): List<EntityId>? = when (val c = resolve(state, cost, sourceId)) {
            is PayCost.OwnManaCost, is PayCost.Choice, is PayCost.DynamicLife -> null
            is PayCost.Atom -> when (val atom = c.atom) {
                is CostAtom.Discard -> cardsInHand(state, payerId, atom.filter, sourceId, predicateEvaluator = predicateEvaluator)
                // The whole hand goes, so there is nothing for the payer to pick.
                is CostAtom.DiscardHand -> null
                is CostAtom.RevealFromHand -> cardsInHand(state, payerId, atom.filter, sourceId, predicateEvaluator = predicateEvaluator)
                is CostAtom.PutOnLibrary -> PutOnLibraryCost.candidates(state, payerId, sourceId, atom, predicateEvaluator)
                is CostAtom.ExileFrom ->
                    cardsInZone(state, payerId, atom.filter, atom.zone, if (atom.excludeSelf) sourceId else null, sourceId, predicateEvaluator = predicateEvaluator)
                        .let { if (atom.topOnly) it.takeLast(atom.count) else it }
                // Collect evidence N (CR 701.59a) — the whole graveyard is selectable; the gate is
                // the summed mana value, checked in [canAfford].
                is CostAtom.CollectEvidence ->
                    com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.candidates(state, payerId, predicateEvaluator = predicateEvaluator).cards
                is CostAtom.Sacrifice ->
                    controlledMatching(state, payerId, atom.filter, if (atom.excludeSelf) sourceId else null, sourceId, predicateEvaluator = predicateEvaluator)
                        .filter { SacrificeCostLegality.canBeSacrificed(state, it) }
                // ReturnToHand carries no `excludeSelf` axis, so the source stays out of the pool —
                // one rule, applied identically by affordability, prompt, and validation. Its
                // `youControl` axis is off by default only for the handful of cards whose ruling
                // says any permanent qualifies (Drake Familiar), and then the pool is the whole
                // battlefield rather than the payer's half.
                is CostAtom.ReturnToHand ->
                    if (atom.youControl) controlledMatching(state, payerId, atom.filter, sourceId, sourceId, predicateEvaluator = predicateEvaluator)
                    else anyMatching(state, payerId, atom.filter, sourceId, sourceId, predicateEvaluator = predicateEvaluator)
                // The untap mirror is an activated-ability cost only (CostHandler pays it); as a
                // PayCost it has no candidates, so it is reported unaffordable, never paid as a tap.
                is CostAtom.TapPermanents -> if (atom.untaps) emptyList() else SharedCreatureTypeTapCost.eligible(
                    state, atom,
                    controlledUntapped(state, payerId, atom.filter, if (atom.excludeSelf) sourceId else null, sourceId, predicateEvaluator = predicateEvaluator)
                )
                // The source is in the pool unless the filter says "other" (`notSourceItself()`,
                // Tekuthal), which the source id lets the evaluator see. Self-removal picks nothing.
                is CostAtom.RemoveCounters ->
                    if (atom.self) null else CounterRemovalPool.members(state, payerId, atom, sourceId, predicateEvaluator)
                // ExileFromGraveyardForTotal does pick objects, but only ever as an activated-ability
                // cost — CostHandler owns its selection, and [canAfford] already reports it
                // unaffordable as a PayCost, so it has no domain on this path.
                is CostAtom.PutCountersOnPermanent ->
                    controlledMatching(
                        state, payerId, atom.filter.canReceiveCounter(atom.counterType),
                        sourceId = sourceId, predicateEvaluator = predicateEvaluator
                    )
                is CostAtom.PayPlayerCounters, is CostAtom.Mana, is CostAtom.PayLife, is CostAtom.Mill,
                is CostAtom.ExileTopOfLibrary,
                is CostAtom.PutCountersOnSelf, is CostAtom.VariablePermanents, is CostAtom.SacrificeAll,
                is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType, is CostAtom.Unattach,
                is CostAtom.ExileFromGraveyardForTotal -> null
            }
        }

        /** [selectionCandidates] for a cost whose branch already knows it has a domain. */
        private fun domain(state: GameState, payerId: EntityId, cost: PayCost, sourceId: EntityId, predicateEvaluator: PredicateEvaluator): List<EntityId> =
            selectionCandidates(state, payerId, cost, sourceId, predicateEvaluator = predicateEvaluator).orEmpty()

        /**
         * Lowers [PayCost.OwnManaCost] to a concrete [PayCost.Atom] (CostAtom.Mana) against the source's printed cost so
         * every other code path sees a uniform shape. A source with no mana cost (a land, a token) has an
         * empty [ManaCost] — which is `{0}` and trivially payable. Returns the cost unchanged if the
         * source/card component is missing (unresolvable → reported unaffordable).
         */
        fun resolve(state: GameState, cost: PayCost, sourceId: EntityId): PayCost {
            if (cost !is PayCost.OwnManaCost) return cost
            val manaCost = state.getEntity(sourceId)?.get<CardComponent>()?.manaCost ?: return cost
            return PayCost.Atom(CostAtom.Mana(manaCost))
        }

        fun cardsInHand(state: GameState, playerId: EntityId, filter: GameObjectFilter, sourceId: EntityId? = null, predicateEvaluator: PredicateEvaluator): List<EntityId> {
            val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
            return state.getZone(playerId, Zone.HAND).filter {
                predicateEvaluator.matches(state, state.projectedState, it, filter, context)
            }
        }

        fun cardsInZone(
            state: GameState,
            playerId: EntityId,
            filter: GameObjectFilter,
            zone: Zone,
            excludeSelfId: EntityId? = null,
            sourceId: EntityId? = null,
            predicateEvaluator: PredicateEvaluator
        ): List<EntityId> {
            if (zone == Zone.BATTLEFIELD) {
                return BattlefieldFilterUtils.findMatchingOnBattlefield(
                    state, filter.youControl(), PredicateContext(controllerId = playerId, sourceId = sourceId), excludeSelfId = excludeSelfId,
                    predicateEvaluator = predicateEvaluator
                )
            }
            val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
            return state.getZone(playerId, zone).filter {
                it != excludeSelfId && predicateEvaluator.matches(state, state.projectedState, it, filter, context)
            }
        }

        fun controlledMatching(
            state: GameState,
            playerId: EntityId,
            filter: GameObjectFilter,
            excludeSelfId: EntityId? = null,
            sourceId: EntityId? = null,
            predicateEvaluator: PredicateEvaluator
        ): List<EntityId> =
            BattlefieldFilterUtils.findMatchingOnBattlefield(
                state, filter.youControl(), PredicateContext(controllerId = playerId, sourceId = sourceId), excludeSelfId = excludeSelfId,
                predicateEvaluator = predicateEvaluator
            )

        /**
         * Every permanent matching [filter], whoever controls it — the pool for a cost whose
         * ruling is explicitly control-agnostic ([CostAtom.ReturnToHand] with `youControl = false`).
         * The filter is passed through untouched, so a controller predicate it carries of its own
         * still applies.
         */
        fun anyMatching(
            state: GameState,
            playerId: EntityId,
            filter: GameObjectFilter,
            excludeSelfId: EntityId? = null,
            sourceId: EntityId? = null,
            predicateEvaluator: PredicateEvaluator
        ): List<EntityId> =
            BattlefieldFilterUtils.findMatchingOnBattlefield(
                state, filter, PredicateContext(controllerId = playerId, sourceId = sourceId), excludeSelfId = excludeSelfId,
                predicateEvaluator = predicateEvaluator
            )

        /** [excludeSelfId] only for costs that say "another" — a plain "tap two untapped …" may tap the source itself. */
        fun controlledUntapped(state: GameState, playerId: EntityId, filter: GameObjectFilter, excludeSelfId: EntityId?, sourceId: EntityId? = null, predicateEvaluator: PredicateEvaluator): List<EntityId> =
            BattlefieldFilterUtils.findMatchingOnBattlefield(
                state, filter.youControl().untapped(), PredicateContext(controllerId = playerId, sourceId = sourceId), excludeSelfId = excludeSelfId,
                predicateEvaluator = predicateEvaluator
            )

        /** Number of distinct card names among [candidates] — for "with different names" costs. */
        fun distinctNameCount(state: GameState, candidates: List<EntityId>): Int =
            candidates.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }.toSet().size

        /** Whether [selected] permanents all have pairwise-different names. */
        fun allDistinctNames(state: GameState, selected: List<EntityId>): Boolean {
            val names = selected.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }
            return names.size == selected.size && names.toSet().size == names.size
        }

        /**
         * Apply distributed counter removals from [removals], validating each against the atom's
         * [CounterRemovalPool] and counter availability. Returns the updated state, emitted events,
         * and whether the operation succeeded.
         *
         * Single implementation shared by [CostHandler][com.wingedsheep.engine.handlers.CostHandler]
         * (activated-ability costs) and [CostPaymentService] (PayCost variants: morph, punisher,
         * choice, etc.) — the one place counter-removal payment mutation lives.
         */
        internal fun applyDistributedCounterRemovals(
            state: GameState,
            playerId: EntityId,
            atom: CostAtom.RemoveCounters,
            removals: List<DistributedCounterRemoval>,
            sourceId: EntityId?,
            predicateEvaluator: PredicateEvaluator
        ): CostPaymentExecution {
            if (removals.isEmpty()) return CostPaymentExecution(state, emptyList(), success = true)
            if (removals.any { it.count <= 0 || (atom.singleObject && it.entityId != removals.first().entityId) }) {
                return CostPaymentExecution(state, emptyList(), success = false)
            }
            val pool = CounterRemovalPool.members(state, playerId, atom, sourceId, predicateEvaluator)
            var newState = state
            val events = mutableListOf<GameEvent>()
            for (removal in removals) {
                val container = newState.getEntity(removal.entityId)
                    ?: return CostPaymentExecution(state, emptyList(), success = false)
                if (removal.entityId !in pool) {
                    return CostPaymentExecution(state, emptyList(), success = false)
                }
                val resolvedType = CounterType.of(removal.counterType)
                if (!atom.accepts(resolvedType)) {
                    return CostPaymentExecution(state, emptyList(), success = false)
                }
                val counters = container.get<CountersComponent>()
                    ?: return CostPaymentExecution(state, emptyList(), success = false)
                val available = CounterRemovalPool.countersOn(newState, removal.entityId, resolvedType)
                if (available < removal.count) {
                    return CostPaymentExecution(state, emptyList(), success = false)
                }
                newState = newState.updateEntity(removal.entityId) { c ->
                    c.with(counters.withRemoved(resolvedType, removal.count))
                }
                val entityName = container.get<CardComponent>()?.name ?: "Permanent"
                events.add(CountersRemovedEvent(removal.entityId, resolvedType, removal.count, entityName, removedBy = playerId))
            }
            return CostPaymentExecution(newState, events, success = true)
        }
    }
}

/**
 * Result of [CostPaymentService.performPayment]: the post-payment state, the events it emitted, and
 * whether the payment actually completed ([success] is false only on a defensive failure such as a
 * mana solve that unexpectedly comes up short, in which case [state]/[events] are left untouched).
 */
data class CostPaymentExecution(
    val state: GameState,
    val events: List<GameEvent>,
    val success: Boolean
)

/**
 * Whether [cost] is a mana payment of {0} — the leg a [com.wingedsheep.sdk.scripting.FreeKeywordCosts]
 * waiver adds, or Shah of Naar Isle's printed Echo {0}. Nothing is spent paying it.
 */
fun isFreeManaPayment(cost: PayCost): Boolean {
    val mana = ((cost as? PayCost.Atom)?.atom as? CostAtom.Mana)?.cost ?: return false
    return mana.cmc == 0 && mana.symbols.all { it is com.wingedsheep.sdk.core.ManaSymbol.Generic }
}

/**
 * One option's button text in a "pay one of these costs" choice, its own verb first: a mana option
 * reads "Pay {1}{R}" (a [com.wingedsheep.sdk.scripting.FreeKeywordCosts] waiver "Pay {0}"), not a
 * bare symbol run. Shared by the cost-payment service and `PayOrSufferExecutor`'s choice prompt.
 */
fun payCostOptionLabel(cost: PayCost): String {
    val mana = ((cost as? PayCost.Atom)?.atom as? CostAtom.Mana)?.cost
    if (mana != null) return "Pay $mana"
    return cost.description.replaceFirstChar { it.uppercase() }
}
