package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.SourceReferenceText
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.cost.CostPaymentContext
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.PaymentResult
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.EmitKeywordCostPaidEventEffect
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.engine.mechanics.cost.isFreeManaPayment
import com.wingedsheep.engine.mechanics.cost.payCostOptionLabel
import com.wingedsheep.sdk.scripting.effects.SacrificeEffect
import com.wingedsheep.sdk.scripting.CompelledAction
import com.wingedsheep.engine.mechanics.CompelledActionImmunity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for PayOrSufferEffect.
 *
 * Generic "unless" effect handler for punisher mechanics:
 * "Do [suffer], unless you [cost]."
 *
 * Examples:
 * - Thundering Wurm: "When ~ enters the battlefield, sacrifice it unless you discard a land card."
 * - Primeval Force: "When ~ enters the battlefield, sacrifice it unless you sacrifice three Forests."
 *
 * The player is presented with a selection of valid options to pay the cost.
 * If they select exactly the required count, the cost is paid and the suffer effect is avoided.
 * If they select 0 (or don't have enough), the suffer effect is executed.
 */
class PayOrSufferExecutor(
    private val zones: ZoneTransitionService,
    private val cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
    private val decisionHandler: DecisionHandler = DecisionHandler(),
    private val executeEffect: ((GameState, Effect, EffectContext) -> EffectResult)? = null,
    /** The engine's cost-payment service; a provider, since it is built from the whole engine graph. */
    private val costPaymentService: () -> CostPaymentService
) : EffectExecutor<PayOrSufferEffect> {
    private val predicateEvaluator = zones.predicateEvaluator
    private val dynamicAmountEvaluator = predicateEvaluator.amounts
    private val permissions by lazy {
        com.wingedsheep.engine.legalactions.utils.CastPermissionUtils(cardRegistry, predicateEvaluator, predicateEvaluator.conditions)
    }

    override val effectType: KClass<PayOrSufferEffect> = PayOrSufferEffect::class


    override fun execute(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.error(state, "No source for pay or suffer effect")

        // Resolve who must pay — defaults to controller but can be the opponent (e.g., "target opponent loses 3 life unless they sacrifice")
        //
        // The state-aware overload is required, not a nicety: the stateless one answers only the
        // references it can read off the context (You, the target slots, TriggeringPlayer) and
        // returns null for everything else, and null here falls back to the *controller*. So
        // "unless an opponent pays" (Player.AnOpponent, which needs the turn order to resolve) had
        // been billing the ability's own controller — who then bought their own permanent back.
        val payingPlayerId = context.resolvePlayerTarget(effect.player, state)
            ?: context.controllerId

        // CR 107.3: the X announced for the spell also prices each "unless" offer,
        // including the next payer after a previous player declines.
        val price = (effect.cost as? PayCost.Atom)?.atom as? CostAtom.Mana
        val priced = if (price != null && price.cost.hasX) {
            effect.copy(cost = PayCost.Atom(CostAtom.Mana(price.cost.withXAs(context.xValue ?: 0))))
        } else effect
        return resolvePayment(state, lowerKeywordCost(state, priced, payingPlayerId), context, sourceId, payingPlayerId)
    }

    /**
     * A keyword's own cost (Echo) as the payment it really is: paying announces it — the
     * [EmitKeywordCostPaidEventEffect] tail "when this creature's echo cost is paid" (Shah of Naar
     * Isle) watches — and a [com.wingedsheep.sdk.scripting.FreeKeywordCosts] grant [payerId]
     * controls adds {0} as a second way to pay it (Thick-Skinned Goblin: "you may pay {0}, pay its
     * echo cost, or choose not to pay"). Paying {0} is paying the echo cost, so it announces too.
     * A plain "unless" (no keyword) is returned as is.
     */
    private fun lowerKeywordCost(state: GameState, effect: PayOrSufferEffect, payerId: EntityId): PayOrSufferEffect {
        val keyword = effect.keyword ?: return effect
        val announce = EmitKeywordCostPaidEventEffect(keyword)
        val onPaid = effect.onPaid?.let { CompositeEffect(listOf(announce, it)) } ?: announce
        val cost = if (permissions.hasFreeKeywordCost(state, payerId, keyword)) withZeroOption(effect.cost) else effect.cost
        return effect.copy(cost = cost, onPaid = onPaid, keyword = null)
    }

    /** [cost] with {0} beside it — unless it already costs {0} (Shah of Naar Isle's Echo {0}). */
    private fun withZeroOption(cost: PayCost): PayCost {
        val options = (cost as? PayCost.Choice)?.options ?: listOf(cost)
        return if (options.any(::isFreeManaPayment)) cost else PayCost.Choice(options + PayCost.Atom(CostAtom.Mana(ZERO_MANA)))
    }

    private fun resolvePayment(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        sourceId: EntityId,
        payingPlayerId: EntityId
    ): EffectResult {
        // A triggered payment survives the source, including a token that has ceased to exist.
        // Only a cost that actually reads the source needs its characteristics.
        val snapshot = context.lastKnownSourceSnapshot
        val sourceName = if (snapshot?.wasFaceDown == true) "Face-down source"
            else snapshot?.name ?: SourceReferenceText.referenceFor(state, sourceId) ?: "the source"

        // "… can't cause you to discard cards or sacrifice permanents" (Tamiyo, Sigarda): an
        // opponent's "unless you discard / sacrifice" can't be paid that way, so it is suffered.
        if (effect.cost is PayCost.Atom && forbidsPayment(state, payingPlayerId, effect.cost, context)) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        // "If you do, …": the shared service already pays every cost with a paid and a declined
        // follow-up, so a cost with a paid branch goes through it whole. One that can't be paid has
        // no paid branch to run, and falls through to the handlers below, which know when skipping
        // the question would give away a hidden hand (#3340).
        if (effect.onPaid != null) {
            payableCost(state, effect.cost, context, payingPlayerId)?.let { cost ->
                return handleSharedPayment(state, effect, context, cost, sourceId, sourceName, payingPlayerId)
            }
        }

        return when (val cost = effect.cost) {
            is PayCost.Choice -> handleChoiceCost(state, effect, context, cost, sourceId, sourceName, payingPlayerId)
            // "...pay its mana cost": pay the affected permanent's own mana cost. One with no mana
            // cost (a land, most tokens, a face-down creature) can't be paid for (CR 118.6), so the
            // consequence is suffered without a question; a printed {0} is payable.
            is PayCost.OwnManaCost -> {
                // A missing source leaves the cost unknown. Only a known object can have no mana cost.
                if (state.getEntity(sourceId)?.has<CardComponent>() != true) {
                    return EffectResult.error(state, "Missing source mana cost")
                }
                val own = permanentManaCostOrNull(state, sourceId)
                    ?: return executeSufferEffect(state, effect.suffer, context)
                handleManaCost(state, effect, context, CostAtom.Mana(own), sourceId, sourceName, payingPlayerId)
            }
            // "...pay life equal to <rule>": the amount is computed here, where the EffectContext
            // is in hand, then handed to the ordinary life-payment path as a concrete number. This
            // is the only place that can do it — a pipeline-scoped amount (Wand of Ith reads the
            // mana value of the card it just revealed) is unreadable outside the resolution.
            // Floored at 0 so a negative or missing amount is a free "payment" rather than a
            // nonsensical prompt.
            is PayCost.DynamicLife -> {
                val amount = maxOf(0, dynamicAmountEvaluator.evaluate(state, cost.amount, context, state.projectedState))
                handlePayLifeCost(
                    state, effect, context, CostAtom.PayLife(amount), sourceId, sourceName, payingPlayerId
                )
            }
            is PayCost.Atom -> when (val atom = cost.atom) {
                is CostAtom.Discard -> handleDiscardCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                // Perplex — "counter target spell unless its controller discards their hand".
                // Nothing is selected, so this is a yes/no like the random-discard variant.
                is CostAtom.DiscardHand ->
                    handleDiscardHandCost(state, effect, context, sourceId, sourceName, payingPlayerId)
                is CostAtom.Sacrifice -> handleSacrificeCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.PayLife -> handlePayLifeCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.Mana -> handleManaCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.ExileFrom -> handleExileCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.TapPermanents -> handleTapCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                // Drake Familiar — "sacrifice it unless you return an enchantment to its owner's
                // hand". The atom's `youControl` axis decides whether the pool is the payer's own
                // permanents or the whole battlefield.
                is CostAtom.ReturnToHand ->
                    handleReturnToHandCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.RevealFromHand -> EffectResult.error(state, "RevealCard payment for PayOrSuffer not yet implemented")
                // No printed punisher asks for it; fails closed (and canPay below reports it unpayable).
                is CostAtom.PutOnLibrary -> EffectResult.error(state, "PutOnLibrary payment for PayOrSuffer not yet implemented")
                is CostAtom.PutCountersOnSelf -> EffectResult.error(state, "PutCountersOnSelf is an activated-ability cost, not a PayOrSuffer cost")
                // Tourach's Chant / Thelon's Chant — "unless they put a -1/-1 counter on a creature
                // they control". The payer picks which of their permanents takes it.
                is CostAtom.PutCountersOnPermanent ->
                    handlePutCountersCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType ->
                    EffectResult.error(state, "RevealNotedCreatureType is an activated-ability cost, not a PayOrSuffer cost")
                // No printed "unless you sacrifice all …" exists; fails closed (canPay reports it unpayable).
                is CostAtom.SacrificeAll ->
                    EffectResult.error(state, "SacrificeAll payment for PayOrSuffer not yet implemented")
                is CostAtom.Unattach ->
                    EffectResult.error(state, "Unattach is an activated-ability cost, not a PayOrSuffer cost")
                // Deep Spawn — "sacrifice this creature unless you mill two cards".
                is CostAtom.Mill ->
                    handleMillCost(state, effect, context, atom, sourceId, sourceName, payingPlayerId)
                is CostAtom.ExileTopOfLibrary ->
                    EffectResult.error(state, "ExileTopOfLibrary is an activated-ability cost, not a PayOrSuffer cost")
                // No printed "unless you collect evidence" exists — Axebane Ferox's
                // "Ward—Collect evidence 4" runs through WardCost, not PayOrSuffer. Reported
                // unpayable below rather than handled here, so nothing silently succeeds.
                is CostAtom.CollectEvidence ->
                    EffectResult.error(state, "CollectEvidence is not a PayOrSuffer cost")
                // Same reasoning as CollectEvidence, whose shape it generalizes: no printed
                // "unless you exile cards totalling N" exists, so it is reported unpayable rather
                // than prompting into a half-built payment.
                is CostAtom.ExileFromGraveyardForTotal ->
                    EffectResult.error(state, "ExileFromGraveyardForTotal is not a PayOrSuffer cost")
                is CostAtom.VariablePermanents -> EffectResult.error(state, "VariablePermanents payment for PayOrSuffer not supported")
                is CostAtom.PayPlayerCounters, is CostAtom.RemoveCounters -> handleSharedPayment(state, effect, context, cost, sourceId, sourceName, payingPlayerId)
            }
        }
    }

    /**
     * Handle a discard cost - player must discard cards matching filter to avoid suffer effect.
     */
    private fun handleDiscardCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.Discard,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // Handle random discard separately
        if (cost.random) {
            return handleRandomDiscard(state, effect, context, cost, sourceId, sourceName, controllerId)
        }

        // Suffer without asking only when every player can see the cost can't be paid: too few
        // cards in hand. Which cards match the filter is hidden, so a hand without enough of them
        // is still asked, with nothing to pick (#3340). That empty selection is forced, so it's
        // answered without a prompt, and choosing nothing suffers.
        if (state.getHand(controllerId).size < cost.count) {
            return executeSufferEffect(state, effect.suffer, context)
        }
        val validCards = findValidCardsInHand(state, controllerId, cost.filter, context)
            .takeIf { it.size >= cost.count }.orEmpty()

        val prompt = buildDiscardPrompt(cost, sourceName, effect)

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.DISCARD,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = cost.filter,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = prompt,
            options = validCards,
            minSelections = 0,
            maxSelections = cost.count,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            answer = continuation
        )

        // Push continuation to handle the response


        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * Handle random discard variant.
     * Prompts the player with a yes/no choice.
     */
    private fun handleRandomDiscard(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.Discard,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // As for a chosen discard, only the hand's size may skip the question (#3340). A filter
        // the hand can't meet leaves "no" as the only answer.
        if (state.getHand(controllerId).size < cost.count) {
            return executeSufferEffect(state, effect.suffer, context)
        }
        val payable = findValidCardsInHand(state, controllerId, cost.filter, context).size >= cost.count

        // Create a yes/no decision
        val prompt = "Discard ${if (cost.count == 1) "a card" else "${cost.count} cards"} at random to keep $sourceName?"

        val decision = { decisionId: String -> YesNoDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            yesText = "Discard",
            noText = "Accept consequence",
            yesAvailable = payable
        ) }

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.DISCARD,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = cost.filter,
            random = true,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    /**
     * Handle "unless you discard your hand" (Perplex).
     *
     * There is nothing to select — every card in hand goes — so the payer answers a yes/no rather
     * than a card selection. Unlike the counted [CostAtom.Discard] path there is no "not enough
     * cards" shortcut into the suffer effect: an empty hand pays this cost for free (CR 118.3), so
     * the choice is always offered and declining is always possible.
     */
    private fun handleDiscardHandCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        val prompt = "Discard your hand or ${describeConsequence(effect, sourceName)}"

        val decision = { decisionId: String ->
            YesNoDecision(
                id = decisionId,
                playerId = controllerId,
                prompt = prompt,
                context = DecisionContext(
                    sourceId = sourceId,
                    sourceName = sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                yesText = "Discard hand",
                noText = "Accept consequence"
            )
        }

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.DISCARD_HAND,
            sufferEffect = effect.suffer,
            requiredCount = 0,
            filter = GameObjectFilter.Any,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    /**
     * Handle a sacrifice cost - player must sacrifice permanents matching filter to avoid suffer effect.
     */
    private fun handleSacrificeCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.Sacrifice,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // Find all valid permanents on the battlefield that the player controls
        val validPermanents = findValidPermanentsOnBattlefield(
            state, controllerId, cost.filter, selfExclusion(cost.excludeSelf, sourceId), context
        ).filter { SacrificeCostLegality.canBeSacrificed(state, it) }

        // If the player doesn't have enough permanents, automatically execute suffer effect
        if (validPermanents.size < cost.count) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        // Player has enough - present the decision
        val prompt = buildSacrificePrompt(cost, sourceName, effect)

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.SACRIFICE,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = cost.filter,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = prompt,
            options = validPermanents,
            minSelections = 0,
            maxSelections = cost.count,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            useTargetingUI = true,  // Use battlefield targeting UI instead of modal
            answer = continuation
        )

        // Push continuation to handle the response


        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * Handle a put-counters cost — the player picks one permanent they control to take the
     * counters, or declines and suffers. A player with no matching permanent that can take them
     * can't pay at all (CR 614.17b), so the suffer effect runs without a prompt.
     */
    private fun handlePutCountersCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.PutCountersOnPermanent,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        val validPermanents = findValidPermanentsOnBattlefield(
            state, controllerId, cost.filter.canReceiveCounter(cost.counterType), null, context
        )
        if (validPermanents.isEmpty()) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        val consequence = effect.consequenceDescription ?: effect.suffer.description
        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.PUT_COUNTERS,
            sufferEffect = effect.suffer,
            requiredCount = 1,
            filter = cost.filter,
            counterType = cost.counterType,
            requiredCounters = cost.count,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = "${cost.description.replaceFirstChar { it.uppercase() }}, or $consequence?",
            options = validPermanents,
            minSelections = 0,
            maxSelections = 1,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            useTargetingUI = true,
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * Handle a tap cost - player must tap one or more of their untapped permanents
     * to avoid the suffer effect.
     *
     * Filters candidates to permanents the paying player controls that are untapped. Whether the
     * source itself is among them is the atom's call, not this method's — see [selfExclusion].
     */
    private fun handleTapCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.TapPermanents,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // Untapped permanents the player controls that match the filter.
        val validPermanents = SharedCreatureTypeTapCost.eligible(
            state, cost,
            findValidUntappedPermanentsOnBattlefield(
                state, controllerId, cost.filter, selfExclusion(cost.excludeSelf, sourceId), context
            )
        )

        // If the player doesn't have enough untapped permanents, automatically suffer. The untap
        // mirror isn't wired as an "unless you …" cost (no printed card asks for it), so it is
        // unpayable here rather than paid as a tap.
        if (cost.untaps || validPermanents.size < cost.count) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        val prompt = buildTapPrompt(cost, sourceName, effect)

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.TAP,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = cost.filter,
            sharedCreatureType = cost.sharedCreatureType,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = prompt,
            options = validPermanents,
            minSelections = 0,
            maxSelections = cost.count,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            useTargetingUI = true,  // Click an untapped permanent in play to tap it
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * The bounce payment: "sacrifice it unless you return a [filter] to its owner's hand"
     * (Drake Familiar).
     *
     * Structurally the tap payment with a different verb, with one axis of its own:
     * [CostAtom.ReturnToHand.youControl]. Drake Familiar's ruling is explicit that *any*
     * enchantment on the battlefield may be returned, an opponent's included, and that because the
     * ability doesn't target, an untargetable one qualifies too — so the pool for the
     * control-agnostic case is the whole battlefield and the selection deliberately isn't run
     * through targeting legality.
     *
     * Selecting nothing is a decline, exactly as it is for the sacrifice and tap payments, which is
     * the other half of that ruling: "if you choose not to return one, you must sacrifice it".
     */
    private fun handleReturnToHandCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.ReturnToHand,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        val validPermanents = findBounceCandidates(state, controllerId, cost, context)

        // Nothing legal to return — the suffer half happens with no prompt.
        if (validPermanents.size < cost.count) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        val prompt = buildReturnToHandPrompt(cost, sourceName, effect)

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.RETURN_TO_HAND,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = cost.filter,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = prompt,
            options = validPermanents,
            minSelections = 0,
            maxSelections = cost.count,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            useTargetingUI = true,  // Click the permanent in play to return it
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * The permanents a [CostAtom.ReturnToHand] payment may choose from — the payer's own by
     * default, the whole battlefield when the atom is control-agnostic. The source itself is
     * excluded either way, matching [CostPaymentService]'s pool for the same atom: a card that
     * bounces itself to avoid being sacrificed isn't a printed shape, and letting it would make
     * "sacrifice it unless…" self-defeating.
     */
    private fun findBounceCandidates(
        state: GameState,
        playerId: EntityId,
        cost: CostAtom.ReturnToHand,
        context: EffectContext
    ): List<EntityId> =
        if (cost.youControl) {
            findValidPermanentsOnBattlefield(state, playerId, cost.filter, context.sourceId, context)
        } else {
            BattlefieldFilterUtils.findMatchingOnBattlefield(
                state, cost.filter,
                payerContext(context, playerId),
                excludeSelfId = context.sourceId,
                predicateEvaluator = predicateEvaluator
            )
        }

    private fun buildReturnToHandPrompt(
        cost: CostAtom.ReturnToHand,
        sourceName: String,
        effect: PayOrSufferEffect
    ): String {
        val desc = cost.filter.description
        val article = if (desc.first().lowercaseChar() in "aeiou") "an" else "a"
        val scope = if (cost.youControl) " you control" else ""
        val typeText = if (cost.count == 1) "$article $desc$scope" else "${cost.count} ${desc}s$scope"
        return "Return $typeText to its owner's hand or ${describeConsequence(effect, sourceName)}"
    }

    /**
     * Handle a pay life cost - player must pay life to avoid suffer effect.
     */
    /**
     * The [CostAtom.Mill] payment: a yes/no, since milling from the top selects nothing.
     *
     * CR 701.17b — a player can't pay a cost that includes milling more cards than are in their
     * library, so a library shallower than [cost] goes straight to the suffer half without asking.
     * The count announced here is the unmodified one; mill *replacement* effects apply when the
     * payment is actually made, via [CostPaymentService].
     */
    private fun handleMillCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.Mill,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        if (state.getZone(ZoneKey(controllerId, Zone.LIBRARY)).size < cost.count) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        val cards = if (cost.count == 1) "card" else "cards"

        val decision = { decisionId: String -> YesNoDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = "Mill ${cost.count} $cards or ${describeConsequence(effect, sourceName)}?",
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            yesText = "Mill ${cost.count} $cards",
            noText = "Accept consequence"
        ) }

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.MILL,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = GameObjectFilter.Any, // Not used: milling from the top selects nothing.
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation, events = listOf()))
    }

    private fun handlePayLifeCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.PayLife,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // CR 119.4 — life can be paid while the life total is at least the payment, so a player
        // at exactly 3 may pay 3 life (and then loses the game to state-based actions). CR 810.9a
        // — the team's shared total in Two-Headed Giant; CR 119.8 — a player who can't lose life
        // can't pay it. Any of those failing means the consequence is suffered.
        val life = CostAtomAmounts.life(state, cost, controllerId, predicateEvaluator, sourceId)
        if (!CostAtomAmounts.canPayLife(state, controllerId, life, LifePaymentPurpose.OTHER)) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        // Create a yes/no decision
        // "Pay 2 life or exile PuPu UFO?" — the consequence is an imperative or a full clause
        // ("you lose 3 life"), and only "or" reads right before both; "to avoid" wants a gerund.
        val prompt = "Pay $life life or ${describeConsequence(effect, sourceName)}?"

        val decision = { decisionId: String -> YesNoDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            yesText = "Pay life",
            noText = "Accept consequence"
        ) }

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.PAY_LIFE,
            sufferEffect = effect.suffer,
            requiredCount = life,
            filter = GameObjectFilter.Any, // Not used for life payment
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            storedCollections = context.pipeline.storedCollections,
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    /**
     * Handle an exile cost - player must exile cards from a zone to avoid suffer effect.
     */
    private fun handleExileCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.ExileFrom,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // From a hidden zone, only its size may skip the question; which of its cards match is
        // hidden, so too few matches leave only the empty selection (#3340).
        if (publiclyUnpayable(state, controllerId, PayCost.Atom(cost), context)) {
            return executeSufferEffect(state, effect.suffer, context)
        }
        val validCards = findValidCardsInZone(state, controllerId, cost.filter, cost.zone, context)
            .takeIf { it.size >= cost.count }.orEmpty()
            .let { if (cost.topOnly) it.takeLast(cost.count) else it }

        val prompt = buildExilePrompt(cost, sourceName, effect)

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.EXILE,
            sufferEffect = effect.suffer,
            requiredCount = cost.count,
            filter = cost.filter,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            zone = cost.zone
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = controllerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = prompt,
            options = validCards,
            minSelections = 0,
            maxSelections = cost.count,
            ordered = false,
            phase = DecisionPhase.RESOLUTION,
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * Handle a mana cost - player must pay mana to avoid suffer effect.
     */
    private fun handleManaCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: CostAtom.Mana,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        // Suffer without asking only when everyone can see the payment is impossible (#3340). A
        // player who can't actually pay is asked with the consequence as the only answer.
        if (publiclyUnpayable(state, controllerId, PayCost.Atom(cost), context)) {
            return executeSufferEffect(state, effect.suffer, context)
        }
        val payable = canPayCost(state, controllerId, PayCost.Atom(cost), context)

        // Create a yes/no decision
        val consequence = describeConsequence(effect, sourceName)
        val prompt = "Pay ${cost.cost} or $consequence?"

        val decision = { decisionId: String -> YesNoDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            yesText = "Pay ${cost.cost}",
            noText = "Accept consequence",
            yesAvailable = payable
        ) }

        val continuation = PayOrSufferContinuation(
            programOrigin = context.programOrigin,
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = controllerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            costType = PayOrSufferCostType.MANA,
            sufferEffect = effect.suffer,
            requiredCount = 0,
            filter = GameObjectFilter.Any,
            random = false,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            manaCost = cost.cost
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    /**
     * Handle a choice cost - player picks which cost to pay from multiple options.
     */
    private fun handleChoiceCost(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: PayCost.Choice,
        sourceId: EntityId,
        sourceName: String,
        payingPlayerId: EntityId
    ): EffectResult {
        // Build available options: only include costs the player can actually pay
        val availableOptions = mutableListOf<Pair<Int, String>>()
        for ((index, option) in cost.options.withIndex()) {
            if (!forbidsPayment(state, payingPlayerId, option, context) && canPayCost(state, payingPlayerId, option, context)) {
                availableOptions.add(index to payCostOptionLabel(option))
            }
        }

        // Always add the suffer option. Routed through describeConsequence so the authored
        // consequenceDescription wins here too — this list is the *first* thing the payer reads,
        // and an effect description written from the controller's side reads backwards to them.
        val sufferDescription = describeConsequence(effect, sourceName).replaceFirstChar { it.uppercase() }

        val optionLabels = availableOptions.map { it.second } + sufferDescription

        // Suffer without asking only when every player can see that no option can be paid. An
        // option that only hidden cards rule out ("discard a creature card") still gets the
        // question; with nothing payable its only answer is the consequence, a forced pick
        // answered without a prompt (#3340).
        if (cost.options.all { forbidsPayment(state, payingPlayerId, it, context) || publiclyUnpayable(state, payingPlayerId, it, context) }) {
            return executeSufferEffect(state, effect.suffer, context)
        }

        val prompt = "Choose one:"

        val decision = { decisionId: String -> ChooseOptionDecision(
            id = decisionId,
            playerId = payingPlayerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            options = optionLabels
        ) }

        val continuation = PayOrSufferChoiceContinuation(
            resolvingTriggeredAbility = context.resolvingTriggeredAbility,
            playerId = payingPlayerId,
            sourceId = sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            options = availableOptions.map { cost.options[it.first] },
            sufferEffect = effect.suffer,
            targets = context.targets,
            namedTargets = context.pipeline.namedTargets,
            triggeringEntityId = context.triggeringEntityId,
            triggeringPlayerId = context.triggeringPlayerId,
            abilityControllerId = context.controllerId,
            xValue = context.xValue,
            chosenColor = context.chosenColor,
            effectControllerId = context.effectControllerId,
            // Carried so the follow-up prompt for the chosen cost asks in the same words as this
            // one. Dropping it here is invisible until a card routes `player` elsewhere, and then
            // the second question silently reverts to the controller's-side phrasing.
            consequenceDescription = effect.consequenceDescription,
            storedCollections = context.pipeline.storedCollections
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }


    /**
     * [cost] as the shared service can pay it: a computed life amount needs the resolution's
     * context, which only this executor holds, so it is evaluated here. Everything else is concrete.
     */
    private fun concreteCost(state: GameState, cost: PayCost, context: EffectContext): PayCost =
        if (cost is PayCost.DynamicLife) {
            PayCost.Atom(CostAtom.PayLife(
                maxOf(0, dynamicAmountEvaluator.evaluate(state, cost.amount, context, state.projectedState))
            ))
        } else cost

    /**
     * [cost] made [concreteCost] and narrowed to what [playerId] can and may pay: a choice keeps only
     * its payable options. Null when nothing is left.
     */
    private fun payableCost(state: GameState, cost: PayCost, context: EffectContext, playerId: EntityId): PayCost? {
        if (cost is PayCost.Choice) {
            return cost.options.mapNotNull { payableCost(state, it, context, playerId) }
                .takeIf { it.isNotEmpty() }?.let { PayCost.Choice(it) }
        }
        return concreteCost(state, cost, context)
            .takeIf { !forbidsPayment(state, playerId, it, context) && canPayCost(state, playerId, it, context) }
    }

    /**
     * Pays [cost] through [CostPaymentService], with [PayOrSufferEffect.suffer] as its declined
     * follow-up and [PayOrSufferEffect.onPaid] as its paid one. Counter costs always come this way,
     * and so does any cost that has a paid branch.
     */
    private fun handleSharedPayment(
        state: GameState,
        effect: PayOrSufferEffect,
        context: EffectContext,
        cost: PayCost,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId
    ): EffectResult {
        val payment = costPaymentService().pay(
            state = state,
            payerId = controllerId,
            cost = cost,
            sourceId = sourceId,
            ctx = CostPaymentContext(
                effectContext = context,
                objectReferences = context.objectReferences,
                onPaid = effect.onPaid,
                onDeclined = effect.suffer,
                targets = context.targets,
                namedTargets = context.pipeline.namedTargets,
                storedCollections = context.pipeline.storedCollections,
                consequence = describeConsequence(effect, sourceName)
            )
        )
        return when (payment) {
            is PaymentResult.Pending ->
                EffectResult.propagatePause(payment.state, payment.events)
            is PaymentResult.Unaffordable ->
                executeSufferEffect(state, effect.suffer, context)
            is PaymentResult.Paid ->
                effect.onPaid?.let { onPaid ->
                    val paid = executeEffect?.invoke(payment.state, onPaid, context)
                    paid?.copy(events = payment.events + paid.events)
                } ?: EffectResult.success(payment.state, payment.events)
            is PaymentResult.Declined ->
                executeSufferEffect(state, effect.suffer, context)
        }
    }

    /**
     * Whether every player can see that [playerId] can't pay [cost]. Only this may skip a
     * pay-or-suffer question (#3340). A cost that picks filtered cards from a hidden zone (the
     * hand, or the library) can be ruled out publicly only by that zone's size. Which of its cards
     * match the filter is hidden, so a "maybe" there is asked, and [canPayCost] then decides what
     * the question offers.
     *
     * A mana cost is ruled out only by [ManaSolver.couldPossiblyPay]: the solver behind
     * [canPayCost] also counts mana abilities usable from the hand (a Spirit Guide).
     */
    private fun publiclyUnpayable(
        state: GameState,
        playerId: EntityId,
        cost: PayCost,
        context: EffectContext
    ): Boolean = when (cost) {
        is PayCost.Choice -> cost.options.all { publiclyUnpayable(state, playerId, it, context) }
        is PayCost.OwnManaCost -> {
            val ownCost = context.sourceId?.let { permanentManaCostOrNull(state, it) }
            ownCost == null || !ManaSolver(cardRegistry, predicateEvaluator).couldPossiblyPay(state, playerId, ownCost)
        }
        is PayCost.Atom -> when (val atom = cost.atom) {
            is CostAtom.Mana -> !ManaSolver(cardRegistry, predicateEvaluator).couldPossiblyPay(state, playerId, atom.cost)
            is CostAtom.Discard -> state.getHand(playerId).size < atom.count
            is CostAtom.ExileFrom ->
                if (!atom.exiles) true
                else if (atom.zone.isHidden) state.getZone(ZoneKey(playerId, atom.zone)).size < atom.count
                else !canPayCost(state, playerId, cost, context)
            else -> !canPayCost(state, playerId, cost, context)
        }
        else -> !canPayCost(state, playerId, cost, context)
    }

    /**
     * Whether [cost] is a discard or a sacrifice that the resolving spell or ability's controller
     * can't make [payingPlayerId] perform ([CompelledActionImmunity]) — Tamiyo's ruling: against
     * an opponent's "unless you discard / sacrifice", that option can't be chosen. Public, since
     * the protecting permanent is on the battlefield.
     */
    private fun forbidsPayment(state: GameState, payingPlayerId: EntityId, cost: PayCost, context: EffectContext): Boolean {
        val action = when ((cost as? PayCost.Atom)?.atom) {
            is CostAtom.Discard, is CostAtom.DiscardHand -> CompelledAction.DISCARD
            is CostAtom.Sacrifice, is CostAtom.SacrificeAll -> CompelledAction.SACRIFICE
            else -> return false
        }
        return CompelledActionImmunity.appliesTo(
            state, payingPlayerId, context.effectControllerId ?: context.controllerId, action, predicateEvaluator
        )
    }

    /** [ownManaCostOrNull], except that a face-down permanent has no mana cost at all (CR 708.2a). */
    private fun permanentManaCostOrNull(state: GameState, sourceId: EntityId): com.wingedsheep.sdk.core.ManaCost? =
        if (state.projectedState.isFaceDown(sourceId)) null
        else com.wingedsheep.engine.handlers.ownManaCostOrNull(state, sourceId)

    /**
     * Check if a player can pay a specific cost.
     */
    private fun canPayCost(
        state: GameState,
        playerId: EntityId,
        cost: PayCost,
        context: EffectContext
    ): Boolean {
        val sourceId = context.sourceId ?: return false
        return when (cost) {
            is PayCost.OwnManaCost -> {
                // Null when the source has no mana cost, which is unpayable — see the execute branch above.
                val ownCost = permanentManaCostOrNull(state, sourceId)
                ownCost != null && ManaSolver(cardRegistry, predicateEvaluator).canPay(state, playerId, ownCost)
            }
            // Offered rather than filtered out: the amount can only be evaluated in the
            // resolving context, and handlePayLifeCost re-checks affordability for real before
            // charging anyone. Filtering here would silently hide a payable option.
            is PayCost.DynamicLife -> true
            is PayCost.Choice -> cost.options.any { canPayCost(state, playerId, it, context) }
            is PayCost.Atom -> when (val atom = cost.atom) {
                // A same-name discard is wired for activated-ability costs only (CostAtom.Discard.sameName).
                is CostAtom.Discard -> !atom.sameName && !atom.distinctNames &&
                    findValidCardsInHand(state, playerId, atom.filter, context).size >= atom.count
                // Always payable: an empty hand discards nothing, and a cost of nothing is a cost
                // you can pay (CR 118.3). Never filtered out, so the choice is always offered.
                is CostAtom.DiscardHand -> true
                is CostAtom.Sacrifice -> findValidPermanentsOnBattlefield(
                    state, playerId, atom.filter, selfExclusion(atom.excludeSelf, sourceId), context
                ).count { SacrificeCostLegality.canBeSacrificed(state, it) } >= atom.count
                // CR 119.4 / 810.9a / 119.8 — the same affordability rule handlePayLifeCost applies.
                is CostAtom.PayLife -> CostAtomAmounts.canPayLife(
                    state, playerId,
                    CostAtomAmounts.life(state, atom, playerId, predicateEvaluator, sourceId),
                    LifePaymentPurpose.OTHER
                )
                is CostAtom.Mana -> ManaSolver(cardRegistry, predicateEvaluator).canPay(state, playerId, atom.cost)
                // A processor-style move (destination = GRAVEYARD) isn't wired on this rail.
                is CostAtom.ExileFrom -> atom.exiles &&
                    findValidCardsInZone(state, playerId, atom.filter, atom.zone, context).size >= atom.count
                is CostAtom.TapPermanents -> SharedCreatureTypeTapCost.eligible(
                    state, atom,
                    findValidUntappedPermanentsOnBattlefield(
                        state, playerId, atom.filter, selfExclusion(atom.excludeSelf, sourceId), context
                    )
                ).size >= atom.count
                is CostAtom.ReturnToHand -> atom.exactly == null &&
                    findBounceCandidates(state, playerId, atom, context).size >= atom.count
                is CostAtom.RevealFromHand -> false
                is CostAtom.PutOnLibrary -> false
                is CostAtom.PutCountersOnSelf -> false
                // Unpayable with nothing to put the counter on — which is exactly the punisher
                // clause's teeth: a player with no creatures takes the damage.
                is CostAtom.PutCountersOnPermanent ->
                    findValidPermanentsOnBattlefield(
                        state, playerId, atom.filter.canReceiveCounter(atom.counterType), null, context
                    ).isNotEmpty()
                is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType -> false
                is CostAtom.Unattach -> false
                is CostAtom.SacrificeAll -> false
                is CostAtom.VariablePermanents -> false
                // CR 701.17b — a player can't pay a cost that includes milling more cards than
                // their library holds, so a library shallower than the cost makes this unpayable
                // and the suffer half happens. Deep Spawn's own rules text depends on that.
                is CostAtom.Mill -> state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size >= atom.count
                // See the execute branch: no printed "unless you exile the top N" exists, so this
                // is reported unpayable rather than prompting into an error.
                is CostAtom.ExileTopOfLibrary -> false
                // See the execute branch: unpayable rather than prompting into an error.
                is CostAtom.CollectEvidence -> false
                is CostAtom.ExileFromGraveyardForTotal -> false
                is CostAtom.PayPlayerCounters, is CostAtom.RemoveCounters ->
                    costPaymentService().canAfford(state, playerId, cost, sourceId)
            }
        }
    }

    /**
     * Find all cards in hand that match the specified filter.
     */
    private fun findValidCardsInHand(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        context: EffectContext
    ): List<EntityId> {
        val handZone = ZoneKey(playerId, Zone.HAND)
        val hand = state.getZone(handZone)
        val predicateContext = payerContext(context, playerId)

        return hand.filter { cardId ->
            predicateEvaluator.matches(state, state.projectedState, cardId, filter, predicateContext)
        }
    }

    /**
     * Find all cards in a given zone that match the specified filter.
     */
    private fun findValidCardsInZone(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        zone: Zone,
        context: EffectContext
    ): List<EntityId> {
        val predicateContext = payerContext(context, playerId)
        if (zone == Zone.BATTLEFIELD) {
            return BattlefieldFilterUtils.findMatchingOnBattlefield(
                state, filter.youControl(), predicateContext,
                predicateEvaluator = predicateEvaluator
            )
        }
        val zoneKey = ZoneKey(playerId, zone)
        val cards = state.getZone(zoneKey)
        return cards.filter { cardId ->
            predicateEvaluator.matches(state, state.projectedState, cardId, filter, predicateContext)
        }
    }

    /**
     * The source id to keep out of a cost's candidate set, or `null` to leave it in.
     *
     * The printed word "another" is what decides this, and the cost atom already carries it as
     * `excludeSelf` — so the answer has to come from the atom, never from a blanket policy here.
     * Vulshok War-Boar's "sacrifice an artifact" and Public Thoroughfare's "tap an untapped
     * artifact or land you control" are both self-inclusive as printed; only a cost authored with
     * `Costs.SacrificeAnother`-style intent excludes the source.
     *
     * This mirrors [com.wingedsheep.engine.mechanics.cost.CostPaymentService], which has always
     * read the flag. Hardcoding the exclusion here made the two payment paths disagree about the
     * same atom, and silently outlawed the self-payment line that Public Thoroughfare's and
     * Command Bridge's rulings both spell out (2024-02-02: "In the unusual case where Public
     * Thoroughfare is untapped as its triggered ability is resolving, you can tap it for its own
     * triggered ability.").
     */
    private fun selfExclusion(excludeSelf: Boolean, sourceId: EntityId): EntityId? =
        if (excludeSelf) sourceId else null

    /**
     * The predicate context a payment candidate is judged in: the whole resolution — its source,
     * its chosen targets, pipeline values — but with the *payer* as "you", since a cost filter
     * ("a nonland permanent", "a card") reads from the paying player's side.
     *
     * The resolution's targets are what let a cost name a role the spell targets: Torment of
     * Venom's "sacrifice **another** nonland permanent" excludes the target creature through
     * `otherThan(EffectTarget.ContextTarget(0))`. A source-only context dropped the targets, so
     * that exclusion silently matched nothing and the target itself became a legal payment.
     */
    private fun payerContext(context: EffectContext, payerId: EntityId): PredicateContext =
        PredicateContext.fromEffectContext(context).copy(controllerId = payerId)

    /**
     * Find all permanents on the battlefield that match the filter.
     *
     * [excludeSelfId] is the source only when the cost atom asks for it — see
     * [selfExclusion] for why this can't be hardcoded.
     *
     * The resolution [context] goes into the [PredicateContext] (see [payerContext]) because a
     * cost filter may be *source-relative*:
     * `attachedToBySource()` (Curse Artifact's "sacrifice **that** artifact"), `ExiledWithSource`,
     * `NotOfSourceChosenType`. Those predicates return `false` outright with no source in context,
     * so leaving it out doesn't merely widen the candidate set — it empties it, the cost reads as
     * unpayable, and the executor runs the suffer effect **without ever prompting**. The player
     * silently loses a choice the card gives them, which is the worst shape this bug can take.
     */
    private fun findValidPermanentsOnBattlefield(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        excludeSelfId: EntityId?,
        context: EffectContext
    ): List<EntityId> {
        return BattlefieldFilterUtils.findMatchingOnBattlefield(
            state, filter.youControl(),
            payerContext(context, playerId),
            excludeSelfId = excludeSelfId,
            predicateEvaluator = predicateEvaluator
        )
    }

    /**
     * Find all untapped permanents the player controls that match the filter.
     *
     * [excludeSelfId] is the source only when the cost atom asks for it — see [selfExclusion].
     */
    private fun findValidUntappedPermanentsOnBattlefield(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        excludeSelfId: EntityId?,
        context: EffectContext
    ): List<EntityId> {
        return BattlefieldFilterUtils.findMatchingOnBattlefield(
            state, filter.youControl().untapped(),
            payerContext(context, playerId),
            excludeSelfId = excludeSelfId,
            predicateEvaluator = predicateEvaluator
        )
    }

    /**
     * Execute the suffer effect.
     */
    private fun executeSufferEffect(
        state: GameState,
        sufferEffect: Effect,
        context: EffectContext
    ): EffectResult {
        // Use injected executor if available, otherwise handle common cases
        if (executeEffect != null) {
            return executeEffect.invoke(state, sufferEffect, context)
        }

        // Fallback: Handle the most common suffer effects directly
        return when (sufferEffect) {
            is SacrificeSelfEffect -> {
                // Handle "sacrifice this" - the most common suffer effect
                val sourceId = context.sourceId ?: return EffectResult.success(state)
                val controllerId = context.controllerId
                sacrificePermanent(state, controllerId, sourceId)
            }
            is SacrificeEffect -> {
                // Handle "sacrifice this" when using SacrificeEffect
                // For PayOrSufferEffect, we assume it means sacrifice self
                val sourceId = context.sourceId ?: return EffectResult.success(state)
                val controllerId = context.controllerId
                sacrificePermanent(state, controllerId, sourceId)
            }
            else -> {
                // For other effects, we'd need the full executor registry
                // This should be handled by the registry in practice
                EffectResult.error(state, "Cannot execute suffer effect: ${sufferEffect::class.simpleName}")
            }
        }
    }

    /**
     * Sacrifice a permanent.
     */
    private fun sacrificePermanent(
        state: GameState,
        playerId: EntityId,
        permanentId: EntityId
    ): EffectResult {
        // Only a permanent the player still controls (CR 701.21a), and that can be sacrificed at all
        if (permanentId !in state.controlledBattlefield(playerId) || !SacrificeCostLegality.canBeSacrificed(state, permanentId)) {
            return EffectResult.success(state)
        }

        val permanentName = state.getEntity(permanentId)?.get<CardComponent>()?.name ?: "Unknown"

        // Route the move through ZoneTransitionService so the sacrifice gets the full transition
        // (LKI, counters/attachments cleanup, graveyard turn history) like every other sacrifice.
        val tracked = ZoneTransitionService.trackPermanentSacrifice(state, listOf(permanentId), playerId)
        val transition = zones.moveToZone(tracked, permanentId, Zone.GRAVEYARD)
        val newState = transition.state
        val events = listOf(PermanentsSacrificedEvent(playerId, listOf(permanentId), listOf(permanentName))) +
            transition.events

        return EffectResult.success(newState, events)
    }

    /**
     * Build prompt for discard cost.
     */
    private fun buildDiscardPrompt(cost: CostAtom.Discard, sourceName: String, effect: PayOrSufferEffect): String {
        val desc = cost.filter.description
        val typeText = if (cost.count == 1) {
            val article = if (desc == "card") "a" else if (desc.first().lowercaseChar() in "aeiou") "an" else "a"
            "$article $desc"
        } else {
            "${cost.count} ${desc}s"
        }
        val consequence = describeConsequence(effect, sourceName)
        return "Discard $typeText or $consequence"
    }

    /**
     * One object of [desc]: "a land", "an artifact" — or the bare phrase when it already names a
     * determined object ("this creature", from a `sourceItself()` filter), which takes no article.
     */
    private fun singular(desc: String): String = when {
        desc.startsWith("this ") || desc.startsWith("that ") -> desc
        desc.first().lowercaseChar() in "aeiou" -> "an $desc"
        else -> "a $desc"
    }

    /**
     * Build prompt for sacrifice cost.
     */
    private fun buildSacrificePrompt(cost: CostAtom.Sacrifice, sourceName: String, effect: PayOrSufferEffect): String {
        val desc = cost.filter.description
        val typeText = if (cost.count == 1) {
            singular(desc)
        } else {
            "${cost.count} ${desc}s"
        }
        val consequence = describeConsequence(effect, sourceName)
        return "Sacrifice $typeText or $consequence"
    }

    /**
     * Build prompt for tap cost.
     */
    private fun buildTapPrompt(cost: CostAtom.TapPermanents, sourceName: String, effect: PayOrSufferEffect): String {
        // The atom's own phrase ("tap two untapped creatures you control") — one wording for the
        // cost wherever it is shown, including a filter that already carries "you control".
        val consequence = describeConsequence(effect, sourceName)
        return "${cost.description.replaceFirstChar { it.uppercase() }} or $consequence"
    }

    /**
     * Build prompt for exile cost.
     */
    private fun buildExilePrompt(cost: CostAtom.ExileFrom, sourceName: String, effect: PayOrSufferEffect): String {
        val desc = cost.filter.description
        val typeText = if (cost.count == 1) {
            singular(desc)
        } else {
            "${cost.count} ${desc}s"
        }
        val zoneName = cost.zone.name.lowercase()
        val consequence = describeConsequence(effect, sourceName)
        return "Exile $typeText from your $zoneName or $consequence"
    }

    /**
     * Describe the consequence of not paying the cost.
     */
    private fun describeConsequence(effect: PayOrSufferEffect, sourceName: String): String {
        effect.consequenceDescription?.let { return it }
        return when (val sufferEffect = effect.suffer) {
            is SacrificeSelfEffect,
            is SacrificeEffect -> "sacrifice $sourceName"
            is SacrificeTargetEffect ->
                if (sufferEffect.target == EffectTarget.Self) "sacrifice $sourceName"
                else SourceReferenceText.clause(sufferEffect, sourceName)
            // Spliced mid-sentence ("Pay 2 life or exile PuPu UFO?"): lower-cased, the source named.
            else -> SourceReferenceText.clause(sufferEffect, sourceName)
        }
    }

    companion object {
        /** "{0}" — printed, so the option reads "Pay {0}" ([ManaCost.ZERO] prints nothing). */
        private val ZERO_MANA = ManaCost.parse("{0}")


        /**
         * The cards a confirmed random "unless you discard" payment discards: [count] of the
         * [filter]-matching cards in [playerId]'s hand, chosen at random, and the state after the
         * shuffle that picked them. The caller discards them through the shared discard path.
         */
        fun pickRandomDiscard(
            zones: ZoneTransitionService,
            state: GameState,
            playerId: EntityId,
            filter: GameObjectFilter,
            count: Int,
            sourceId: EntityId?
        ): Pair<List<EntityId>, GameState> {
            val hand = state.getZone(ZoneKey(playerId, Zone.HAND))
            val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
            val validCards = hand.filter { cardId ->
                zones.predicateEvaluator.matches(state, state.projectedState, cardId, filter, context)
            }
            if (validCards.isEmpty()) return emptyList<EntityId>() to state
            val (shuffledValid, stateAfterShuffle) = state.nextRandom { shuffle(validCards) }
            return shuffledValid.take(count) to stateAfterShuffle
        }
    }
}
