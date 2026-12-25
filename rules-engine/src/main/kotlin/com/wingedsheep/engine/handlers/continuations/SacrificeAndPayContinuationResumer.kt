package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.handlers.effects.zones.ForceExileMultiZoneExecutor
import com.wingedsheep.engine.handlers.effects.zones.ForceSacrificeExecutor
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.player.AnyPlayerMayPayPrompt
import com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

class SacrificeAndPayContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices
) : ContinuationResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(SacrificeContinuation::class, ::resumeSacrifice),
        resumer(ExileMultiZoneContinuation::class, ::resumeExileMultiZone),
        resumer(PayOrSufferContinuation::class, ::resumePayOrSuffer),
        resumer(PayOrSufferManaSelectionContinuation::class, ::resumePayOrSufferManaSelection),
        resumer(PayOrSufferMillOrderContinuation::class, ::resumePayOrSufferMillOrder),
        resumer(PayOrSufferChoiceContinuation::class, ::resumePayOrSufferChoice),
        resumer(AnyPlayerMayPayContinuation::class, ::resumeAnyPlayerMayPay),
        resumer(UntapTypeContinuation::class, ::resumeUntapType),
        resumer(UntapChoiceContinuation::class, ::resumeUntapChoice),
        resumer(UntapStepSkipChoiceContinuation::class, ::resumeUntapStepSkipChoice)
    )

    fun resumeSacrifice(
        state: GameState,
        continuation: SacrificeContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for sacrifice")
        }

        val playerId = continuation.playerId
        val selectedPermanents = response.selectedCards

        // An edict (ForceSacrifice) holds every player's choice until the last one has chosen,
        // then sacrifices them all at once (CR 101.4).
        if (continuation.filter != null) {
            val executor = ForceSacrificeExecutor(services.zones, dynamicAmountEvaluator = services.dynamicAmountEvaluator)
            val result = executor.processPlayers(
                state, continuation.remainingPlayers, continuation.filter,
                continuation.count, continuation.sourceId,
                chosen = continuation.chosen + SacrificeChoice(playerId, selectedPermanents),
                perPlayerCounts = continuation.perPlayerCounts,
                // A game saved before the frame carried its context resumes with the plain one.
                filterContext = continuation.filterContext ?: com.wingedsheep.engine.handlers.EffectContext(
                    sourceId = continuation.sourceId, controllerId = playerId,
                    objectReferences = continuation.objectReferences,
                )
            )
            if (result.outcome is Outcome.Paused) {
                return ExecutionResult.propagatePause(result.state, result.events.toList())
            }
            val withSnapshots = withSacrificeSnapshots(result.state, result.updatedSacrificedPermanents)
            return finishSacrificeInstruction(withSnapshots, result.events.toList(), checkForMore)
        }

        // Move selected permanents from battlefield to owner's graveyard
        var newState = state
        val events = mutableListOf<GameEvent>()

        // Capture characteristics BEFORE the zone change so sibling effects can read the
        // sacrificed permanents' supertypes / subtypes / controllers / token-ness (Rise of the
        // Witch-king "if you sacrificed a creature this way…" rider; Exploit's `EmitExploitedEventEffect`
        // reading `wasToken` for Skull Skaab's "exploits a nontoken creature"). The GameState overload
        // records token-ness ([TokenComponent], not a projected value) too.
        val snapshots = if (selectedPermanents.isNotEmpty()) {
            com.wingedsheep.engine.state.components.stack.captureEntitySnapshots(
                selectedPermanents, newState
            )
        } else {
            emptyList()
        }

        if (selectedPermanents.isNotEmpty()) {
            val permanentNames = selectedPermanents.map { id ->
                newState.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown"
            }
            events.add(PermanentsSacrificedEvent(playerId, selectedPermanents, permanentNames))
            newState = ZoneTransitionService.trackPermanentSacrifice(newState, selectedPermanents, playerId)
        }

        val transitionResult = services.zones.moveToZoneBatch(newState, selectedPermanents, Zone.GRAVEYARD)
        newState = transitionResult.state
        events.addAll(transitionResult.events)

        newState = withSacrificeSnapshots(newState, snapshots)

        return finishSacrificeInstruction(newState, events, checkForMore)
    }

    /** Finalize the resumed instruction before a sibling can read its graveyard order. */
    private fun finishSacrificeInstruction(
        state: GameState,
        events: List<GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        // Sacrifice snapshots were already published to the enclosing effect frames;
        // the ordering continuation parks the move events until the owner answers.
        val ordered = com.wingedsheep.engine.mechanics.GraveyardOrdering.finish(
            ExecutionResult.success(state, events)
        )
        return if (ordered.outcome is Outcome.Paused) ordered
        else checkForMore(ordered.state, ordered.events)
    }

    /**
     * Publish [snapshots] of just-sacrificed permanents onto the enclosing [EffectProgram]s
     * (and reflexive / gated-action frames) so
     * a sibling effect resolving after this paused sacrifice can read
     * `context.sacrificedPermanents` (Rise of the Witch-king's "if you sacrificed a creature this
     * way…" rider). Mirrors `CreatureTypeChoiceContinuationResumer`'s "walk the stack and patch the
     * captured effectContext" pattern.
     */
    private fun withSacrificeSnapshots(
        state: GameState,
        snapshots: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>
    ): GameState {
        if (snapshots.isEmpty()) return state
        fun com.wingedsheep.engine.handlers.EffectContext.withSnapshots() = copy(
            sacrificedPermanents = sacrificedPermanents + snapshots.filterNot { it in sacrificedPermanents }
        )
        return state.copy(continuationStack = state.continuationStack.map { frame ->
            when (frame) {
                is EffectProgram -> frame.copy(effectContext = frame.effectContext.withSnapshots())
                // "When you sacrifice an Aura this way" (Three Dog) reads what a paused sacrifice
                // chose, as does a Gate.DoAction's payoff — both wait beneath the sacrifice.
                is com.wingedsheep.engine.core.ReflexiveTriggerTargetContinuation ->
                    frame.copy(effectContext = frame.effectContext.withSnapshots())
                is com.wingedsheep.engine.core.GatedActionContinuation ->
                    frame.copy(effectContext = frame.effectContext.withSnapshots())
                else -> frame
            }
        })
    }

    fun resumeExileMultiZone(
        state: GameState,
        continuation: ExileMultiZoneContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for multi-zone exile")
        }

        val result = ForceExileMultiZoneExecutor.exileEntities(
            services.zones,
            state, response.selectedCards, continuation.exiledBy
        )

        return checkForMore(result.state, result.events.toList())
    }

    fun resumePayOrSuffer(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val playerId = continuation.playerId
        val sourceId = continuation.sourceId
        val sourceName = continuation.sourceName

        return when (continuation.costType) {
            PayOrSufferCostType.DISCARD -> {
                if (continuation.random) {
                    resumePayOrSufferRandomDiscard(state, continuation, response, checkForMore)
                } else {
                    resumePayOrSufferDiscard(state, continuation, response, checkForMore)
                }
            }
            PayOrSufferCostType.DISCARD_HAND -> resumePayOrSufferDiscardHand(state, continuation, response, checkForMore)
            PayOrSufferCostType.SACRIFICE -> resumePayOrSufferSacrifice(state, continuation, response, checkForMore)
            PayOrSufferCostType.PAY_LIFE -> resumePayOrSufferPayLife(state, continuation, response, checkForMore)
            PayOrSufferCostType.MILL -> resumePayOrSufferMill(state, continuation, response, checkForMore)
            PayOrSufferCostType.MANA -> resumePayOrSufferMana(state, continuation, response, checkForMore)
            PayOrSufferCostType.EXILE -> resumePayOrSufferExile(state, continuation, response, checkForMore)
            PayOrSufferCostType.TAP -> resumePayOrSufferTap(state, continuation, response, checkForMore)
            PayOrSufferCostType.RETURN_TO_HAND -> resumePayOrSufferReturnToHand(state, continuation, response, checkForMore)
            PayOrSufferCostType.PUT_COUNTERS -> resumePayOrSufferPutCounters(state, continuation, response, checkForMore)
            PayOrSufferCostType.REMOVE_COUNTERS, PayOrSufferCostType.CHOICE -> ExecutionResult.error(state, "Choice cost type should be handled by PayOrSufferChoiceContinuation, not PayOrSufferContinuation")
        }
    }

    /**
     * Resume after player picks which cost to pay from a multi-option PayOrSufferEffect.
     */
    fun resumePayOrSufferChoice(
        state: GameState,
        continuation: PayOrSufferChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for pay or suffer choice")
        }

        val chosenIndex = response.optionIndex

        // Last option is always the suffer effect
        if (chosenIndex >= continuation.options.size) {
            // Player chose the suffer option — runs under the ability's controller (see
            // executePayOrSufferConsequence), not the player who declined the costs.
            val context = EffectContext(
                resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
                sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
                controllerId = continuation.abilityControllerId ?: continuation.playerId,
                targets = continuation.targets,
                pipeline = PipelineState(
                    namedTargets = continuation.namedTargets,
                    storedCollections = continuation.storedCollections,
                ),
                triggeringEntityId = continuation.triggeringEntityId,
                triggeringPlayerId = continuation.triggeringPlayerId
            )
            val result = services.effectExecutorRegistry.execute(state, continuation.sufferEffect, context).toExecutionResult()
            return if (result.outcome is Outcome.Paused) result else checkForMore(result.state, result.events.toList())
        }

        // Player chose a cost option — lower it to a single-cost PayOrSufferEffect and execute it.
        // The ability keeps its controller: the payer is pinned by id as the effect's `player`,
        // never smuggled in as the context's controller. Swapping the controller would make the
        // payer the one who suffers ("draw a card unless target opponent sacrifices a creature or
        // pays 3 life" — a declined follow-up handed the draw to the opponent) and would check a
        // compelled-action immunity against the wrong player.
        val chosenCost = continuation.options[chosenIndex]
        val singleCostEffect = PayOrSufferEffect(
            cost = chosenCost,
            suffer = continuation.sufferEffect,
            player = EffectTarget.SpecificEntity(continuation.playerId),
            consequenceDescription = continuation.consequenceDescription
        )
        val context = EffectContext(
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.abilityControllerId ?: continuation.playerId,
            targets = continuation.targets,
            pipeline = PipelineState(
                namedTargets = continuation.namedTargets,
                storedCollections = continuation.storedCollections,
            ),
            triggeringEntityId = continuation.triggeringEntityId,
            triggeringPlayerId = continuation.triggeringPlayerId
        )
        val result = services.effectExecutorRegistry.execute(state, singleCostEffect, context).toExecutionResult()
        return if (result.outcome is Outcome.Paused) result else checkForMore(result.state, result.events.toList())
    }

    /**
     * Handle discard cost selection for pay or suffer.
     */
    private fun resumePayOrSufferDiscard(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for pay or suffer discard")
        }

        val playerId = continuation.playerId
        val sourceId = continuation.sourceId
        val selectedCards = response.selectedCards

        // If player didn't select enough cards, execute the suffer effect
        if (selectedCards.size < continuation.requiredCount) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // Player paid the cost — discard the selected cards through the shared discard path, so a
        // card-intrinsic discard replacement (madness, CR 702.35a) applies here too.
        return payUnlessDiscard(state, continuation, selectedCards, checkForMore)
    }

    /**
     * Discard [cards] to pay [continuation]'s "unless you discard" demand, caused by the spell or
     * ability that made it ([EffectDiscardDestinations.payUnlessDiscard]); may pause for a
     * discard-destination choice (Nephalia Academy).
     */
    private fun payUnlessDiscard(
        state: GameState,
        continuation: PayOrSufferContinuation,
        cards: List<EntityId>,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val result = com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.payUnlessDiscard(
            services.effectExecutorRegistry, state, continuation.playerId, cards,
            demandedBy = continuation.abilityControllerId, sourceId = continuation.sourceId,
            origin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter
                .startedBy(SacrificeAndPayContinuationResumer::class, continuation.programOrigin),
        ).toExecutionResult()
        if (result.error != null || result.outcome is Outcome.Paused) return result
        return checkForMore(result.newState, result.events.toList())
    }

    /**
     * Handle random discard yes/no choice for pay or suffer.
     */
    private fun resumePayOrSufferRandomDiscard(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay or suffer random discard")
        }

        if (!response.choice) {
            // Player declined - execute suffer effect
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // Player chose to pay - pick the random cards, then discard them
        val (picked, afterShuffle) = com.wingedsheep.engine.handlers.effects.player.PayOrSufferExecutor.pickRandomDiscard(
            services.zones,
            state,
            continuation.playerId,
            continuation.filter,
            continuation.requiredCount,
            continuation.sourceId
        )
        return payUnlessDiscard(afterShuffle, continuation, picked, checkForMore)
    }

    /**
     * Resume the "unless you discard your hand" yes/no (Perplex).
     *
     * Declining runs the suffer effect; accepting empties the hand — including the case where the
     * hand is already empty, which pays the cost for free rather than failing it.
     */
    private fun resumePayOrSufferDiscardHand(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay or suffer discard hand")
        }

        if (!response.choice) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // An empty hand pays for free (nothing moves).
        return payUnlessDiscard(state, continuation, state.getHand(continuation.playerId).toList(), checkForMore)
    }

    /**
     * Handle sacrifice cost selection for pay or suffer.
     */
    private fun resumePayOrSufferSacrifice(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for pay or suffer sacrifice")
        }

        val playerId = continuation.playerId
        val selectedPermanents = response.selectedCards

        // If player didn't select enough permanents, execute the suffer effect
        if (selectedPermanents.size < continuation.requiredCount) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // Player paid the cost - sacrifice the selected permanents
        var newState = state
        val events = mutableListOf<GameEvent>()

        val permanentNames = selectedPermanents.map { id ->
            newState.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown"
        }
        events.add(PermanentsSacrificedEvent(playerId, selectedPermanents, permanentNames))
        newState = ZoneTransitionService.trackPermanentSacrifice(newState, selectedPermanents, playerId)

        val transitionResult = services.zones.moveToZoneBatch(newState, selectedPermanents, Zone.GRAVEYARD)
        newState = transitionResult.state
        events.addAll(transitionResult.events)

        return checkForMore(newState, events)
    }

    /**
     * Handle the bounce payment for pay or suffer (Drake Familiar).
     *
     * Selecting nothing is a decline, as it is for the sacrifice and tap payments — which is the
     * card's own ruling: "if you choose not to return one, you must sacrifice it". The move goes
     * through [ZoneTransitionService] rather than a bare zone write so attachments, counters, and
     * leaves-the-battlefield triggers are all handled; the permanent goes to its *owner's* hand,
     * which is what that service already does for [Zone.HAND].
     */
    private fun resumePayOrSufferReturnToHand(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for pay or suffer return to hand")
        }

        val selectedPermanents = response.selectedCards

        if (selectedPermanents.size < continuation.requiredCount) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        val transitionResult = services.zones.moveToZoneBatch(newState, selectedPermanents, Zone.HAND)
        newState = transitionResult.state
        events.addAll(transitionResult.events)

        return checkForMore(newState, events)
    }

    /**
     * Handle tap-permanent selection for pay or suffer.
     * Tapping each selected permanent emits a TappedEvent so "becomes tapped" triggers fire.
     */
    private fun resumePayOrSufferTap(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for pay or suffer tap")
        }

        val selectedPermanents = response.selectedCards

        // If player didn't select enough untapped permanents (or ones that don't share a creature
        // type when the cost demands it), execute the suffer effect.
        if (selectedPermanents.size < continuation.requiredCount ||
            !SharedCreatureTypeTapCost.satisfiedBy(state, continuation.sharedCreatureType, selectedPermanents)
        ) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // Player paid the cost - tap each selected permanent.
        var newState = state
        val events = mutableListOf<GameEvent>()

        for (permanentId in selectedPermanents) {
            val (tappedState, tapEvent) = tap(newState, permanentId)
            newState = tappedState
            events.addAll(tapEvent)
        }

        return checkForMore(newState, events)
    }

    /**
     * Handle the put-counters payment for pay or suffer (Tourach's Chant, Thelon's Chant).
     *
     * Selecting nothing is a decline, exactly as it is for the sacrifice and tap payments.
     */
    private fun resumePayOrSufferPutCounters(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for pay or suffer put counters")
        }

        val selected = response.selectedCards
        if (selected.size < continuation.requiredCount) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        val counterType = continuation.counterType
            ?: return ExecutionResult.error(state, "Put-counters payment has no counter type")

        // Counters put on to pay a cost are an ordinary counter placement (CR 122.6), so this runs
        // the same four-step chokepoint as CostHandler's PutCountersOnSelf and AddCountersExecutor:
        // the "can't have counters put on it" gate (Solemnity), the placement replacements
        // (Hardened Scales — a cost isn't an effect, so not Doubling Season's "if an effect would
        // put", CR 118.12), the first-placement-this-turn marker, and a
        // CountersAddedEvent that names its placer. Skipping any of them is silent — a placer-less
        // event makes every placer-restricted trigger decline, and nothing fails.
        val placerId = continuation.playerId
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (permanentId in selected) {
            val container = newState.getEntity(permanentId) ?: continue
            if (!newState.projectedState.canReceiveCounters(permanentId, counterType)) continue
            val counters = container.get<CountersComponent>() ?: CountersComponent()
            val modifiedCount = ReplacementEffectUtils.applyCounterPlacementModifiers(
                newState, permanentId, counterType, continuation.requiredCounters, placerId = placerId,
                predicateEvaluator = services.predicateEvaluator, byEffect = false
            )
            val firstThisTurn = DamageUtils.isFirstCounterThisTurn(newState, permanentId)
            val firstOfTypeThisTurn = DamageUtils.isFirstCounterOfTypeThisTurn(newState, permanentId, counterType)
            newState = newState.updateEntity(permanentId) { c ->
                c.with(counters.withAdded(counterType, modifiedCount))
            }.let {
                DamageUtils.markCounterPlacedOnCreature(it, placerId, permanentId, counterType)
            }
            events.add(
                CountersAddedEvent(
                    permanentId,
                    counterType,
                    modifiedCount,
                    container.get<CardComponent>()?.name ?: "Permanent",
                    firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn,
                    placedBy = placerId,
                )
            )
        }

        return checkForMore(newState, events)
    }

    /**
     * Handle pay life yes/no choice for pay or suffer.
     */
    private fun resumePayOrSufferPayLife(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay or suffer pay life")
        }

        if (!response.choice) {
            // Player declined - execute suffer effect
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // Player chose to pay life
        val (newState, events) = LifePaymentService
            .pay(services.zones, state, continuation.playerId, continuation.requiredCount)
            ?: return ExecutionResult.error(state, "Player has no life total")

        return checkForMore(newState, events)
    }

    /**
     * Resume the [CostAtom.Mill] payment for pay-or-suffer (Deep Spawn).
     *
     * Affordability was settled before the prompt — CR 701.17b forbids paying a mill cost deeper
     * than the library — so a yes here always pays. Mill *replacement* effects apply now, which is
     * why the count goes through [KeywordActionAmountModifier] rather than being taken literally.
     */
    private fun resumePayOrSufferMill(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay or suffer mill")
        }

        if (!response.choice) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        val playerId = continuation.playerId
        val outcomes = KeywordActionAmountModifier.millOutcomes(state, playerId, continuation.requiredCount, services.predicateEvaluator)
        // When the order of the payer's mill replacements changes the count, they pick it (CR 616.1).
        if (outcomes.size > 1) {
            val action = KeywordActionAmountModifier.Action.MILL
            return state.suspendForDecision(
                question = { decisionId -> ChooseOptionDecision(
                    id = decisionId,
                    playerId = playerId,
                    prompt = KeywordActionAmountModifier.prompt(action),
                    context = DecisionContext(
                        sourceId = continuation.sourceId,
                        sourceName = continuation.sourceName,
                        phase = DecisionPhase.RESOLUTION
                    ),
                    options = KeywordActionAmountModifier.optionLabels(action, outcomes),
                ) },
                answer = PayOrSufferMillOrderContinuation(continuation, outcomes.map { it.count }),
            )
        }
        return payOrSufferMill(state, playerId, outcomes.single().count, checkForMore)
    }

    /** Pays the pay-or-suffer mill with the count the payer picked for their replacements' order. */
    private fun resumePayOrSufferMillOrder(
        state: GameState,
        continuation: PayOrSufferMillOrderContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse || response.optionIndex !in continuation.counts.indices) {
            return ExecutionResult.error(state, "Expected a mill replacement-order choice")
        }
        return payOrSufferMill(state, continuation.inner.playerId, continuation.counts[response.optionIndex], checkForMore)
    }

    private fun payOrSufferMill(state: GameState, playerId: EntityId, count: Int, checkForMore: CheckForMore): ExecutionResult {
        val milled = state.getZone(ZoneKey(playerId, Zone.LIBRARY)).take(count)
        val result = services.zones.moveToZoneBatch(state, milled, Zone.GRAVEYARD)
        val (millState, milledEvent) = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
            .trackMill(result.state, result.events, milled)

        return checkForMore(millState, result.events + listOfNotNull(milledEvent))
    }

    /**
     * Handle exile cost selection for pay or suffer.
     */
    private fun resumePayOrSufferExile(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for pay or suffer exile")
        }

        val playerId = continuation.playerId
        val selectedCards = response.selectedCards

        // If player didn't select enough cards, execute the suffer effect
        if (selectedCards.size < continuation.requiredCount) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        // Player paid the cost - exile the selected cards
        val sourceZone = continuation.zone ?: Zone.HAND
        val fromZone = ZoneKey(playerId, sourceZone)
        val exileZone = ZoneKey(playerId, Zone.EXILE)
        var newState = state
        val events = mutableListOf<GameEvent>()

        for (cardId in selectedCards) {
            val cardName = newState.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown"
            val oldObject = newState.objectRef(cardId)
            newState = newState.removeFromZone(fromZone, cardId)
            newState = newState.addToZone(exileZone, cardId)
            events.add(
                ZoneChangeEvent(
                    entityId = cardId,
                    entityName = cardName,
                    fromZone = sourceZone,
                    toZone = Zone.EXILE,
                    ownerId = playerId, oldObject = oldObject, newObject = newState.objectRef(cardId)
                )
            )
        }

        return checkForMore(newState, events)
    }

    /**
     * Raises the mana-source window for a "pay or suffer" cost the payer just agreed to.
     */
    private fun openManaSourceWindow(
        state: GameState,
        continuation: PayOrSufferContinuation,
        manaCost: ManaCost
    ): ExecutionResult {
        return state.suspendForDecision(
            question = { decisionId -> ManaPaymentWindow.buildDecision(
                state = state,
                playerId = continuation.playerId,
                cost = manaCost,
                decisionId = decisionId,
                prompt = "Pay $manaCost",
                context = DecisionContext(
                    sourceId = continuation.sourceId,
                    sourceName = continuation.sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                canDecline = true,
                manaSolver = services.manaSolver
            ) },
            answer = { decision -> PayOrSufferManaSelectionContinuation(
                inner = continuation,
                manaCost = manaCost,
                availableSources = decision.availableSources
        ) },
        )
    }

    /**
     * Applies the payer's source picks, then re-enters the payment with the mana floating so the
     * ordinary "pay from pool" path finishes it. Declining is the same outcome as answering "no".
     */
    private fun resumePayOrSufferManaSelection(
        state: GameState,
        continuation: PayOrSufferManaSelectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is ManaSourcesSelectedResponse) {
            return ExecutionResult.error(state, "Expected mana sources selected response for pay or suffer")
        }
        val inner = continuation.inner
        val floated = ManaPaymentWindow.floatSelectedMana(
            services.zones,
            state, inner.playerId, continuation.manaCost, response, continuation.availableSources, services
        )
        if (!floated.paid && ManaPaymentWindow.isHandPicked(response)) {
            return ExecutionResult.error(state, "Selected sources cannot pay the cost")
        }
        if (!floated.paid) return executePayOrSufferConsequence(floated.state, inner, checkForMore)

        // Settle directly rather than re-entering the yes-branch: that would notice a short
        // submission and raise the window a second time, which is a loop with a stubborn client.
        return settleManaPayment(
            floated.state, inner, continuation.manaCost, floated.events, checkForMore,
            handPicked = ManaPaymentWindow.isHandPicked(response),
        )
    }

    /**
     * Handle mana cost yes/no choice for pay or suffer.
     */
    private fun resumePayOrSufferMana(
        state: GameState,
        continuation: PayOrSufferContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay or suffer mana")
        }

        if (!response.choice) {
            return executePayOrSufferConsequence(state, continuation, checkForMore)
        }

        val manaCost = continuation.manaCost
            ?: return ExecutionResult.error(state, "No mana cost stored in continuation")
        val playerId = continuation.playerId

        // A second step: which sources to tap. Handing the cost straight to the auto-tap solver
        // gave the payer no say, and no chance to activate a mana ability for a cost the solver
        // can't auto-tap — a Treasure, an Ashnod's Altar — which `canPay` counts as affordable, so
        // "yes" could be accepted and then silently drop through to the suffer effect.
        // CR 605.3a; see [ManaPaymentWindow].
        if (!ManaPaymentWindow.floatingManaCovers(state, playerId, manaCost)) {
            return openManaSourceWindow(state, continuation, manaCost)
        }
        return settleManaPayment(state, continuation, manaCost, emptyList(), checkForMore)
    }

    /**
     * Spends [manaCost] from the payer's pool and runs the paid branch. Whatever they were going to
     * tap is already tapped and floating by the time this runs — either they had the mana, or the
     * source window put it there — so coming up short means the cost simply wasn't paid.
     */
    private fun settleManaPayment(
        state: GameState,
        continuation: PayOrSufferContinuation,
        manaCost: ManaCost,
        priorEvents: List<GameEvent>,
        checkForMore: CheckForMore,
        handPicked: Boolean = false,
    ): ExecutionResult {
        val playerId = continuation.playerId
        val playerEntity = state.getEntity(playerId)
            ?: return ExecutionResult.error(state, "Paying player not found")

        val manaPoolComponent = playerEntity.get<ManaPoolComponent>()
            ?: return ExecutionResult.error(state, "Player has no mana pool")

        val manaPool = ManaPool(
            manaPoolComponent.white,
            manaPoolComponent.blue,
            manaPoolComponent.black,
            manaPoolComponent.red,
            manaPoolComponent.green,
            manaPoolComponent.colorless,
            restrictedMana = manaPoolComponent.restrictedMana,
            snowMana = manaPoolComponent.snowMana,
            manaUnits = manaPoolComponent.manaUnits,
            snowColorless = manaPoolComponent.snowColorless
        ).withSpendingColors(state, playerId)

        val currentPool = manaPool
        var currentState = state
        val events = priorEvents.toMutableList()

        // No solver fallback here: everything the payer meant to tap is already in the pool —
        // either they had the mana floating, or the source window put it there. Auto-tapping the
        // shortfall would silently overrule what they picked.
        val newPool = currentPool.pay(manaCost)
            ?: return if (handPicked) ExecutionResult.error(state, "Selected sources cannot pay the cost")
            else executePayOrSufferConsequence(state, continuation, checkForMore)

        currentState = currentState.updateEntity(playerId) { container ->
            container.with(
                ManaPoolComponent(
                    white = newPool.white,
                    blue = newPool.blue,
                    black = newPool.black,
                    red = newPool.red,
                    green = newPool.green,
                    colorless = newPool.colorless,
                    restrictedMana = newPool.restrictedMana,
                    snowMana = newPool.snowMana,
                    manaUnits = newPool.manaUnits,
                    snowColorless = newPool.snowColorless
                )
            )
        }

        return checkForMore(currentState, events)
    }

    private fun executePayOrSufferConsequence(
        state: GameState,
        continuation: PayOrSufferContinuation,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val sourceId = continuation.sourceId
        val sufferEffect = continuation.sufferEffect

        // Create context for executing the suffer effect, preserving targets AND the original
        // trigger context. Without the latter, effects like LoseLifeEffect(1, PlayerRef(TriggeringPlayer))
        // (a triggered "that player loses 1 life unless they pay {1}" declined) silently fizzle.
        //
        // The suffer effect belongs to the triggered ability, so it resolves under the ability's
        // controller — not [playerId], which is the player who declined to pay. The two diverge
        // only when the cost was routed to a non-controller (Meathook Massacre II: an opponent
        // declines to pay 3 life, and *you* — the ability's controller — return the dead creature
        // under your control). `EffectTarget.Controller` in the consequence must mean the ability's
        // controller for that theft to work. The auto-suffer path already runs under the original
        // (ability-controller) context, so this keeps both paths consistent. Falls back to the payer
        // for the common case where the payer is the controller.
        val context = EffectContext(
            programOrigin = continuation.programOrigin ?: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect::class),
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            sourceId = sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.abilityControllerId ?: continuation.playerId,
            targets = continuation.targets,
            pipeline = PipelineState(
                namedTargets = continuation.namedTargets,
                // Carried across the pause so a collection-reading suffer effect still resolves —
                // Wand of Ith discards "the card revealed this way".
                storedCollections = continuation.storedCollections,
            ),
            triggeringEntityId = continuation.triggeringEntityId,
            triggeringPlayerId = continuation.triggeringPlayerId
        )

        // Execute the suffer effect using the registry
        val result = services.effectExecutorRegistry.execute(state, sufferEffect, context).toExecutionResult()

        return if (result.outcome is Outcome.Paused) {
            result
        } else {
            checkForMore(result.state, result.events.toList())
        }
    }

    /**
     * Resume after a player decides whether to pay for "any player may [cost]" effects.
     *
     * Dispatches on the cost type: [CostAtom.Sacrifice] and [CostAtom.TapPermanents] expect a card
     * selection, [CostAtom.PayLife] a yes/no. If the current player pays, [AnyPlayerMayPayContinuation.consequence] runs. If they
     * decline, the next eligible player is asked; once none remain,
     * [AnyPlayerMayPayContinuation.consequenceIfNonePaid] runs.
     */
    fun resumeAnyPlayerMayPay(
        state: GameState,
        continuation: AnyPlayerMayPayContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val playerId = continuation.currentPlayerId

        // A free choice (null cost): yes runs the consequence with nothing paid, no asks the next player.
        if (continuation.cost == null) {
            if (response !is YesNoResponse) {
                return ExecutionResult.error(state, "Expected yes/no response for any player may choose")
            }
            if (!response.choice) return askNextPlayerForAnyPlayerMayPay(state, continuation, checkForMore)
            return runAnyPlayerMayPayConsequence(state, continuation, continuation.consequence, emptyList(), checkForMore, payer = playerId)
        }

        when (val atom = (continuation.cost as? PayCost.Atom)?.atom) {
            is CostAtom.Sacrifice -> {
                if (response !is CardsSelectedResponse) {
                    return ExecutionResult.error(state, "Expected card selection response for any player may pay")
                }
                val selectedPermanents = response.selectedCards
                if (selectedPermanents.size < continuation.requiredCount) {
                    return askNextPlayerForAnyPlayerMayPay(state, continuation, checkForMore)
                }
                // No domain re-check here: `DecisionValidators.validateSelectCards` already rejects
                // anything outside the decision's `options`, and those options come from
                // [anyPlayerSacrificeCandidates] on both the initial and the next-player path — so an
                // `excludeSelf` source can never reach this payment.
                var newState = state
                val events = mutableListOf<GameEvent>()
                events.add(PermanentsSacrificedEvent(playerId, selectedPermanents))
                newState = ZoneTransitionService.trackPermanentSacrifice(newState, selectedPermanents, playerId)
                val transitionResult = services.zones.moveToZoneBatch(newState, selectedPermanents, Zone.GRAVEYARD)
                newState = transitionResult.state
                events.addAll(transitionResult.events)
                return runAnyPlayerMayPayConsequence(newState, continuation, continuation.consequence, events, checkForMore, payer = playerId)
            }

            is CostAtom.TapPermanents -> {
                if (response !is CardsSelectedResponse) {
                    return ExecutionResult.error(state, "Expected card selection response for any player may pay")
                }
                // Too few picks, or picks that don't share the creature type the cost demands, are
                // a decline — the same rule every other tap-cost payment path applies.
                if (response.selectedCards.size < continuation.requiredCount ||
                    !SharedCreatureTypeTapCost.satisfiedBy(state, atom, response.selectedCards)
                ) {
                    return askNextPlayerForAnyPlayerMayPay(state, continuation, checkForMore)
                }
                val payment = services.costPaymentService.performPayment(
                    state, playerId, continuation.cost, continuation.sourceId,
                    response.selectedCards.associateWith { 1 }
                )
                if (!payment.success) return askNextPlayerForAnyPlayerMayPay(state, continuation, checkForMore)
                return runAnyPlayerMayPayConsequence(payment.state, continuation, continuation.consequence, payment.events, checkForMore, payer = playerId)
            }

            is CostAtom.PayLife -> {
                if (response !is YesNoResponse) {
                    return ExecutionResult.error(state, "Expected yes/no response for any player may pay life")
                }
                if (!response.choice) {
                    return askNextPlayerForAnyPlayerMayPay(state, continuation, checkForMore)
                }

                val (newState, paymentEvents) = LifePaymentService
                    .pay(services.zones, state, playerId, continuation.requiredCount)
                    ?: return ExecutionResult.error(state, "Player has no life total")
                val events = paymentEvents.toMutableList()
                return runAnyPlayerMayPayConsequence(newState, continuation, continuation.consequence, events, checkForMore, payer = playerId)
            }

            else -> return ExecutionResult.error(
                state,
                "Unsupported cost type for AnyPlayerMayPay resume: ${continuation.cost?.let { it::class.simpleName }}"
            )
        }
    }

    /**
     * Execute one of the AnyPlayerMayPay consequence branches (may be null = nothing), carrying the
     * pipeline's stored collections so the effect can reference cards gathered earlier this resolution.
     */
    private fun runAnyPlayerMayPayConsequence(
        state: GameState,
        continuation: AnyPlayerMayPayContinuation,
        consequence: com.wingedsheep.sdk.scripting.effects.Effect?,
        priorEvents: List<GameEvent>,
        checkForMore: CheckForMore,
        payer: EntityId? = null
    ): ExecutionResult {
        if (consequence == null) return checkForMore(state, priorEvents)
        // "That player" — the one who paid (or said yes) — stored for the consequence to name.
        val storedCollections = if (payer != null && continuation.storePayerAs != null) {
            continuation.storedCollections + (continuation.storePayerAs to listOf(payer))
        } else continuation.storedCollections
        val context = EffectContext(
            programOrigin = continuation.programOrigin ?: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect::class),
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences.authorize(priorEvents),
            controllerId = continuation.controllerId,
            pipeline = PipelineState(storedCollections = storedCollections),
            triggeringEntityId = continuation.triggeringEntityId,
            triggeringPlayerId = continuation.triggeringPlayerId
        )
        val result = services.effectExecutorRegistry.execute(state, consequence, context).toExecutionResult()
        val allEvents = priorEvents + result.events
        return if (result.outcome is Outcome.Paused) result.copy(events = allEvents) else checkForMore(result.state, allEvents)
    }

    /**
     * The permanents [playerId] may sacrifice to pay an "any player may sacrifice …" [cost] whose
     * source is [sourceId].
     *
     * The same rule the initial prompt uses (`AnyPlayerMayPayExecutor`), applied here so the
     * continuation can't widen or narrow the domain between players:
     *
     * - the atom's own `excludeSelf` — and nothing else — decides whether the source is in the pool;
     * - control comes from *projected* state via [BattlefieldFilterUtils], not from a raw
     *   `ZoneKey(playerId, BATTLEFIELD)` scan, so a permanent whose controller was changed by a
     *   continuous effect is offered to the player who actually controls it.
     */
    private fun anyPlayerSacrificeCandidates(
        state: GameState,
        playerId: EntityId,
        cost: CostAtom.Sacrifice,
        sourceId: EntityId
    ): List<EntityId> =
        BattlefieldFilterUtils.findMatchingOnBattlefield(
            state,
            cost.filter.youControl(),
            PredicateContext(controllerId = playerId),
            excludeSelfId = if (cost.excludeSelf) sourceId else null,
            predicateEvaluator = services.predicateEvaluator
        )

    /**
     * Find and ask the next eligible player for "any player may [cost]" effects.
     * If no player can pay, runs the "none paid" consequence (e.g., reanimate the discarded card).
     */
    private fun askNextPlayerForAnyPlayerMayPay(
        state: GameState,
        continuation: AnyPlayerMayPayContinuation,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val cost = continuation.cost
        val decisionHandler = DecisionHandler()

        for ((index, nextPlayerId) in continuation.remainingPlayers.withIndex()) {
            val remainingAfter = continuation.remainingPlayers.drop(index + 1)
            if (cost == null) {
                // A free choice: every remaining player may accept, so the next one is asked.
                return state.suspendForDecision(
                    question = AnyPlayerMayPayPrompt.freeChoice(
                        continuation.prompt.orEmpty(), nextPlayerId, continuation.sourceId, continuation.sourceName
                    ),
                    answer = continuation.copy(currentPlayerId = nextPlayerId, remainingPlayers = remainingAfter),
                    events = emptyList(),
                )
            }
            when (val atom = (cost as? PayCost.Atom)?.atom) {
                is CostAtom.Sacrifice, is CostAtom.TapPermanents -> {
                    val validPermanents = if (atom is CostAtom.Sacrifice) {
                        anyPlayerSacrificeCandidates(state, nextPlayerId, atom, continuation.sourceId)
                    } else {
                        CostPaymentService.selectionCandidates(
                            state, nextPlayerId, cost, continuation.sourceId, services.predicateEvaluator
                        ).orEmpty()
                    }
                    val count = atom.selectionCount
                    if (validPermanents.size >= count) {
                        val prompt = AnyPlayerMayPayPrompt.selection(
                            atom, continuation.sourceName,
                            continuation.consequence, continuation.consequenceIfNonePaid
                        )
                        val newContinuation = continuation.copy(
                            currentPlayerId = nextPlayerId,
                            remainingPlayers = remainingAfter
                        )

                        val decisionResult = decisionHandler.createCardSelectionDecision(
                            state = state,
                            playerId = nextPlayerId,
                            sourceId = continuation.sourceId,
                            sourceName = continuation.sourceName,
                            prompt = prompt,
                            options = validPermanents,
                            minSelections = 0,
                            maxSelections = count,
                            ordered = false,
                            phase = DecisionPhase.RESOLUTION,
                            useTargetingUI = true,
                            answer = newContinuation,
                        )
                        return ExecutionResult.propagatePause(
                            decisionResult.state,
                            decisionResult.events
                        )
                    }
                }

                is CostAtom.PayLife -> {
                    // CR 810.9a — team's shared total; CR 119.8 — a life-loss lock forbids paying.
                    val life = CostAtomAmounts.life(state, atom, nextPlayerId, services.predicateEvaluator, continuation.sourceId)
                    if (CostAtomAmounts.canPayLife(state, nextPlayerId, life, LifePaymentPurpose.OTHER)) {
                        val prompt = continuation.prompt
                            ?: "Pay $life life to prevent ${continuation.sourceName}'s effect?"
                        val question = { decisionId: String -> YesNoDecision(
                            id = decisionId,
                            playerId = nextPlayerId,
                            prompt = prompt,
                            context = DecisionContext(
                                sourceId = continuation.sourceId,
                                sourceName = continuation.sourceName,
                                phase = DecisionPhase.RESOLUTION
                            ),
                            yesText = "Pay $life life",
                            noText = "Don't pay"
                        ) }
                        val newContinuation = continuation.copy(
                            currentPlayerId = nextPlayerId,
                            remainingPlayers = remainingAfter,
                            requiredCount = life,
                        )
                        return state.suspendForDecision(
                            question = question,
                            answer = newContinuation,
                            events = emptyList(),
                        )
                    }
                }

                else -> {}
            }
        }

        // No player paid - run the "none paid" branch.
        return runAnyPlayerMayPayConsequence(state, continuation, continuation.consequenceIfNonePaid, emptyList(), checkForMore)
    }

    fun resumeUntapStepSkipChoice(state: GameState, continuation: UntapStepSkipChoiceContinuation,
        response: DecisionResponse, checkForMore: CheckForMore): ExecutionResult {
        val result = services.turnManager.beginningPhaseManager.resumeUntapStepSkipChoice(state, continuation, response)
        return if (result.outcome is Outcome.Done) checkForMore(result.state, result.events) else result
    }

    private fun resumeUntapType(state: GameState, continuation: UntapTypeContinuation,
        response: DecisionResponse, checkForMore: CheckForMore): ExecutionResult {
        val result = services.turnManager.beginningPhaseManager.resumeUntapType(state, continuation, response)
        return if (result.outcome is Outcome.Done) checkForMore(result.state, result.events) else result
    }

    fun resumeUntapChoice(
        state: GameState,
        continuation: UntapChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for untap choice")
        }

        val keepTapped = response.selectedCards.toSet()
        val toUntap = continuation.allPermanentsToUntap.filter { it !in keepTapped }

        // Enforce any untap-count caps (Damping Field). The decision's minSelections already forces
        // the player to keep enough tapped when the matching pool is homogeneous; this is defence in
        // depth against a selection that satisfies the count but leaves a filter over its cap (which
        // can happen when the keep-tapped pool also holds optional MAY_NOT_UNTAP permanents outside
        // the filter). The decision stays pending, so the rejection re-prompts; spell out the exact
        // shortfall so the player can correct it rather than guess.
        for (limit in continuation.untapLimits) {
            val untappingMatching = limit.matchingPermanents.count { it in toUntap }
            if (untappingMatching > limit.max) {
                val mustKeepMore = untappingMatching - limit.max
                return ExecutionResult.error(
                    state,
                    "At most ${limit.max} of the restricted permanents may untap; " +
                        "keep $mustKeepMore more of them tapped"
                )
            }
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        // Untap the permanents that the player did NOT choose to keep tapped.
        // Stun counters replace each untap event per Rule 122.1d; the granted
        // "remove a +1/+1 counter to untap" replacement applies on this (active
        // player's) untap step, so pass projected state.
        for (entityId in toUntap) {
            val (afterUntap, untapEvents) = untapOrConsumeStun(newState, entityId, newState.projectedState)
            newState = afterUntap
            events.addAll(untapEvents)
        }

        newState = services.turnManager.beginningPhaseManager.returnDuringUntap(newState, continuation.untappingTeam, events)

        // Remove WhileSourceTapped (and the power-gated variant) floating effects whose
        // source is no longer tapped. The power-comparison half of the variant duration is
        // gated per-frame by StateProjector; cleanup only enforces the tapped condition.
        newState = newState.copy(
            floatingEffects = newState.floatingEffects.filter { floatingEffect ->
                when (floatingEffect.duration) {
                    is Duration.WhileSourceTapped,
                    is Duration.WhileSourceTappedAndAffectedPowerAtMostSource ->
                        com.wingedsheep.engine.mechanics.durations.GrantDurationGate.sourceTapped(newState, floatingEffect)
                    else -> true
                }
            }
        )

        // Remove summoning sickness from all creatures the active player controls
        val activePlayer = continuation.playerId
        val projected = newState.projectedState
        val creaturesToRefresh = newState.entities.filter { (entityId, container) ->
            projected.getController(entityId) == activePlayer &&
                container.has<com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent>()
        }.keys

        for (entityId in creaturesToRefresh) {
            newState = newState.updateEntity(entityId) {
                it.without<com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent>()
            }
        }

        // CR 712.20 — an "attach it to a player" Aura face the untap step's day/night change
        // transformed into gets its player before the step ends (TransformAttachToPlayer).
        com.wingedsheep.engine.handlers.effects.permanent.attachments.TransformAttachToPlayer
            .settle(newState, services.cardRegistry, services.zones.predicateEvaluator)?.let { settled ->
                if (settled.outcome !is Outcome.Done) return settled.copy(events = events + settled.events)
                return checkForMore(settled.state, events + settled.events)
            }

        // The rest of the turn (TurnManager parks it beneath this choice) carries on from here.
        return checkForMore(newState, events)
    }
}
