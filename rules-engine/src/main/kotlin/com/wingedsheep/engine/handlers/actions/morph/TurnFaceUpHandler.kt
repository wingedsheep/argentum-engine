package com.wingedsheep.engine.handlers.actions.morph

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ConspiracyComponent
import com.wingedsheep.engine.core.revealAgenda
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.mechanics.layers.LayerTimestamps
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.core.TurnFaceUpEvent
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice
import com.wingedsheep.engine.mechanics.cost.CostPaymentContext
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.PaymentResult
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.TurnedPermanentFaceUpThisTurnComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.TurnFaceUpEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Handler for the TurnFaceUp action.
 *
 * Turning a face-down creature face up is a special action that:
 * - Doesn't use the stack
 * - Can be done any time the player has priority
 * - Requires paying the morph cost
 */
class TurnFaceUpHandler(
    private val cardRegistry: CardRegistry,
    private val manaSolver: ManaSolver,
    private val costHandler: CostHandler,
    private val costCalculator: CostCalculator,
    private val effectExecutorRegistry: com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry,
    private val manaAbilitySideEffectExecutor: com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor,
    private val costPaymentService: CostPaymentService,
    private val staticAbilityHandler: StaticAbilityHandler = StaticAbilityHandler(cardRegistry)
) : ActionHandler<TurnFaceUp> {
    override val actionType: KClass<TurnFaceUp> = TurnFaceUp::class

    /**
     * The turn-up cost as a *concrete* amount of mana, with the chosen X folded in.
     *
     * A `{X}` symbol has no mana of its own (CR 107.3 — X is 0 until a value is announced), so a
     * cost like Aurelia's Vindicator's `Disguise {X}{3}{W}` reads as `{3}{W}` to anything that just
     * pays a [ManaCost]. The [ManaSolver] paths take `xValue` as a separate argument and charge it
     * themselves; [ManaPool.pay] has no such argument, so the pool paths must resolve X into
     * generic mana up front or the player flips for free. `xCount` is the number of `{X}` symbols
     * (`{X}{X}{R}` charges X twice).
     */
    private fun withXResolved(cost: ManaCost, xValue: Int): ManaCost {
        if (!cost.hasX) return cost
        val xMana = xValue * cost.xCount.coerceAtLeast(1)
        val withoutX = ManaCost(cost.symbols.filterNot { it is ManaSymbol.X })
        return if (xMana > 0) withoutX + ManaCost(listOf(ManaSymbol.generic(xMana))) else withoutX
    }

    override fun validate(state: GameState, action: TurnFaceUp): String? {
        if (!state.hasPriority(action.playerId)) {
            return "You don't have priority"
        }

        val container = state.getEntity(action.sourceId)
            ?: return "Permanent not found: ${action.sourceId}"

        if (container.has<ConspiracyComponent>()) {
            return if (action.sourceId in state.getZone(action.playerId, Zone.COMMAND) &&
                container.has<FaceDownComponent>() && action.procedureIndex == 0 &&
                action.costTargetIds.isEmpty() && action.xValue == null
            ) null else "Not your face-down agenda"
        }
        val controller = state.projectedState.getController(action.sourceId)
            ?: container.get<ControllerComponent>()?.playerId
        if (controller != action.playerId) {
            return "You don't control this permanent"
        }

        if (action.sourceId !in state.getBattlefield()) {
            return "Permanent is not on the battlefield"
        }

        if (!container.has<FaceDownComponent>()) {
            return "This creature is not face-down"
        }

        // "It can't be turned face up" (e.g. Unable to Scream enchanting a face-down creature).
        if (state.projectedState.cantBeTurnedFaceUp(action.sourceId)) {
            return "This creature can't be turned face up"
        }

        val morphData = container.get<MorphDataComponent>()
            ?: return "This creature cannot be turned face up (no morph cost)"

        // Which turn-up procedure the player picked. Only a manifested/cloaked card that also
        // prints morph or disguise offers more than one (CR 701.40c/d, 701.58c/d); the index is
        // client-supplied, so bounds-check it here rather than trusting it.
        val procedure = morphData.proceduresOf(state, action.sourceId).getOrNull(action.procedureIndex)
            ?: return "No such turn-up procedure: ${action.procedureIndex}"
        // "If the permanent wouldn't have a morph cost if it were face up, it can't be turned face
        // up this way" (CR 702.37e, 702.168d): a lose-all-abilities effect closes the morph and
        // disguise routes; a manifest or cloak route stays open.
        if (!procedure.isOpen(state.projectedState.hasLostAllAbilities(action.sourceId))) {
            return "This creature has lost its ${procedure.label.lowercase()} ability"
        }
        // Lets restricted mana tagged "spend only to turn permanents face up" (Overgrown Zealot) — or
        // only for some procedures, "a morph cost" (Qarsi Deceiver) — pay for this procedure.
        val faceUpContext = SpellPaymentContext.turnFaceUp(procedure.mechanic)

        // Validate cost payment based on morph cost type.
        val morphCost = procedure.cost
        val manaMorph = (morphCost as? PayCost.Atom)?.atom as? CostAtom.Mana
        when {
            manaMorph != null -> {
                // Mana morph payment stays in this handler: it carries the rich up-front UX
                // (explicit mana-source selection, X, auto-tap preview) that the shared
                // CostPaymentService's yes/no mana path deliberately doesn't model.
                // Increases (Exiled Doomsayer) then the procedure's own reduction (Fugitive
                // Codebreaker) — the same pricing the enumerator quoted.
                val manaCost = costCalculator.calculateTurnFaceUpCost(
                    state, manaMorph.cost, procedure.costReduction, action.playerId, action.sourceId
                )
                val xValue = action.xValue ?: 0
                when (action.paymentStrategy) {
                    is PaymentStrategy.AutoPay -> {
                        if (!manaSolver.canPay(state, action.playerId, manaCost, xValue, spellContext = faceUpContext)) {
                            return "Not enough mana to turn this creature face up"
                        }
                    }
                    is PaymentStrategy.FromPool -> {
                        val poolComponent = state.getEntity(action.playerId)?.get<ManaPoolComponent>()
                            ?: ManaPoolComponent()
                        val pool = ManaPool(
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
                        ).withSpendingColors(state, action.playerId)
                        if (!costHandler.canPayManaCost(pool, withXResolved(manaCost, xValue), faceUpContext)) {
                            return "Insufficient mana in pool to turn this creature face up"
                        }
                    }
                    is PaymentStrategy.Explicit -> {
                        for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                            val sourceContainer = state.getEntity(sourceId)
                                ?: return "Mana source not found: $sourceId"
                            if (!state.canTapForCost(sourceId, sourceContainer)) {
                                return state.tapCostError(sourceId, "Mana source is already tapped: $sourceId")
                            }
                        }
                        // Verify the chosen sources can actually pay the colored cost.
                        // We do this by asking the solver to pay using ONLY the chosen sources
                        // (excluding everything else from consideration).
                        val chosen = action.paymentStrategy.manaAbilitiesToActivate.toSet()
                        val excluded = manaSolver.findAvailableManaSources(state, action.playerId)
                            .map { it.entityId }
                            .filter { it !in chosen }
                            .toSet()
                        if (manaSolver.solve(state, action.playerId, manaCost, xValue, excludeSources = excluded, spellContext = faceUpContext) == null) {
                            return "Selected mana sources cannot pay the morph cost"
                        }
                    }
                }
            }
            // Every other morph cost (life, sacrifice, discard, reveal, exile, return, tap,
            // own-mana-cost, choice) is paid through CostPaymentService at resolution. The only
            // pre-check the action needs is affordability (CR 118.3) — the cost-specific selection
            // happens afterward as a decision pause, so there are no costTargetIds to validate.
            else -> {
                if (!costPaymentService.canAfford(state, action.playerId, morphCost, action.sourceId)) {
                    return "Cannot pay the morph cost to turn this creature face up"
                }
            }
        }

        return null
    }

    override fun execute(state: GameState, action: TurnFaceUp): ExecutionResult {
        var currentState = state
        val events = mutableListOf<GameEvent>()

        val container = state.getEntity(action.sourceId)
            ?: return ExecutionResult.error(state, "Permanent not found")

        if (container.has<ConspiracyComponent>()) {
            val choice = requireNotNull(container.get<ConspiracyComponent>()).choice
            val event = CardsRevealedEvent(
                action.playerId, listOf(action.sourceId), listOf(choice.card),
                source = choice.names.joinToString(" and ")
            )
            val revealed = state.updateEntity(action.sourceId) { it.revealAgenda(cardRegistry) }
            // A conspiracy gets a new timestamp as it turns face up (CR 613.7j).
            return ExecutionResult.success(LayerTimestamps.renew(revealed, action.sourceId), listOf(event))
        }

        val morphData = container.get<MorphDataComponent>()
            ?: return ExecutionResult.error(state, "No morph data found")

        val procedure = morphData.proceduresOf(state, action.sourceId).getOrNull(action.procedureIndex)
            ?: return ExecutionResult.error(state, "No such turn-up procedure: ${action.procedureIndex}")
        // Lets restricted mana tagged "spend only to turn permanents face up" (Overgrown Zealot) — or
        // only for some procedures, "a morph cost" (Qarsi Deceiver) — pay for this procedure.
        val faceUpContext = SpellPaymentContext.turnFaceUp(procedure.mechanic)

        val cardComponent = container.get<CardComponent>()
        val cardDef = cardRegistry.getCard(morphData.originalCardDefinitionId)
        val cardName = cardDef?.name ?: cardComponent?.name ?: "Unknown"

        // Pay the morph cost (including any morph cost increases and self-scoped reductions)
        val xValue = action.xValue ?: 0
        val morphCost = procedure.cost
        // CR 702.37b ties megamorph's +1/+1 counter to the megamorph cost specifically, so the
        // face-up effect rides the procedure: a cloaked megamorph creature turned face up for its
        // mana cost instead gets no counter.
        val faceUpEffect = procedure.faceUpEffect
        val manaMorph = (morphCost as? PayCost.Atom)?.atom as? CostAtom.Mana
        when {
            manaMorph != null -> {
                val manaCost = costCalculator.calculateTurnFaceUpCost(
                    currentState, manaMorph.cost, procedure.costReduction, action.playerId, action.sourceId
                )
                when (action.paymentStrategy) {
                    is PaymentStrategy.FromPool -> {
                        val poolComponent = currentState.getEntity(action.playerId)?.get<ManaPoolComponent>()
                            ?: ManaPoolComponent()
                        val pool = ManaPool(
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
                        ).withSpendingColors(currentState, action.playerId)

                        val newPool = costHandler.payManaCost(pool, withXResolved(manaCost, xValue), faceUpContext)
                            ?: return ExecutionResult.error(currentState, "Insufficient mana in pool")

                        currentState = currentState.updateEntity(action.playerId) { c ->
                            c.with(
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

                        events.add(
                            ManaSpentEvent(
                                playerId = action.playerId,
                                reason = "Turn face up $cardName",
                                white = poolComponent.white - newPool.white,
                                blue = poolComponent.blue - newPool.blue,
                                black = poolComponent.black - newPool.black,
                                red = poolComponent.red - newPool.red,
                                green = poolComponent.green - newPool.green,
                                colorless = poolComponent.colorless - newPool.colorless
                            )
                        )
                    }

                    is PaymentStrategy.AutoPay -> {
                        // Use floating mana first
                        val poolComponent = currentState.getEntity(action.playerId)?.get<ManaPoolComponent>()
                            ?: ManaPoolComponent()
                        val pool = ManaPool(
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
                        ).withSpendingColors(currentState, action.playerId)

                        val partialResult = pool.payPartial(manaCost, faceUpContext)
                        var poolAfterPayment = partialResult.newPool
                        val remainingCost = partialResult.remainingCost
                        val manaSpentFromPool = partialResult.manaSpent

                        var whiteSpent = manaSpentFromPool.white
                        var blueSpent = manaSpentFromPool.blue
                        var blackSpent = manaSpentFromPool.black
                        var redSpent = manaSpentFromPool.red
                        var greenSpent = manaSpentFromPool.green
                        var colorlessSpent = manaSpentFromPool.colorless

                        // Pay for X from remaining pool (multiply by X symbol count for XX costs)
                        val xSymbolCount = manaCost.xCount.coerceAtLeast(1)
                        var xRemainingToPay = xValue * xSymbolCount
                        while (xRemainingToPay > 0 && poolAfterPayment.colorless > 0) {
                            poolAfterPayment = poolAfterPayment.spendColorless()!!
                            colorlessSpent++
                            xRemainingToPay--
                        }
                        for (color in listOf(Color.GREEN, Color.RED, Color.BLACK, Color.BLUE, Color.WHITE)) {
                            while (xRemainingToPay > 0) {
                                val current = when (color) {
                                    Color.WHITE -> poolAfterPayment.white
                                    Color.BLUE -> poolAfterPayment.blue
                                    Color.BLACK -> poolAfterPayment.black
                                    Color.RED -> poolAfterPayment.red
                                    Color.GREEN -> poolAfterPayment.green
                                }
                                if (current <= 0) break
                                poolAfterPayment = when (color) {
                                    Color.WHITE -> poolAfterPayment.spend(color)!!.also { whiteSpent++ }
                                    Color.BLUE -> poolAfterPayment.spend(color)!!.also { blueSpent++ }
                                    Color.BLACK -> poolAfterPayment.spend(color)!!.also { blackSpent++ }
                                    Color.RED -> poolAfterPayment.spend(color)!!.also { redSpent++ }
                                    Color.GREEN -> poolAfterPayment.spend(color)!!.also { greenSpent++ }
                                }
                                xRemainingToPay--
                            }
                        }

                        currentState = currentState.updateEntity(action.playerId) { c ->
                            c.with(
                                ManaPoolComponent(
                                    white = poolAfterPayment.white,
                                    blue = poolAfterPayment.blue,
                                    black = poolAfterPayment.black,
                                    red = poolAfterPayment.red,
                                    green = poolAfterPayment.green,
                                    colorless = poolAfterPayment.colorless,
                                    restrictedMana = poolAfterPayment.restrictedMana,
                                    snowMana = poolAfterPayment.snowMana,
                                    manaUnits = poolAfterPayment.manaUnits,
                                    snowColorless = poolAfterPayment.snowColorless
                                )
                            )
                        }

                        // Tap lands for remaining cost (using xRemainingToPay instead of full xValue)
                        if (!remainingCost.isEmpty() || xRemainingToPay > 0) {
                            val solution = manaSolver.solve(currentState, action.playerId, remainingCost, xRemainingToPay, spellContext = faceUpContext)
                                ?: return ExecutionResult.error(currentState, "Not enough mana to turn face up")

                            val (stateAfterTaps, tapEvents) = manaAbilitySideEffectExecutor
                                .tapSourcesWithSideEffects(currentState, solution, action.playerId)
                            currentState = stateAfterTaps
                            events.addAll(tapEvents)

                            for ((_, production) in solution.manaProduced) {
                                when (production.color) {
                                    Color.WHITE -> whiteSpent++
                                    Color.BLUE -> blueSpent++
                                    Color.BLACK -> blackSpent++
                                    Color.RED -> redSpent++
                                    Color.GREEN -> greenSpent++
                                    null -> colorlessSpent += production.colorless
                                }
                            }
                        }

                        events.add(
                            ManaSpentEvent(
                                playerId = action.playerId,
                                reason = "Turn face up $cardName",
                                white = whiteSpent,
                                blue = blueSpent,
                                black = blackSpent,
                                red = redSpent,
                                green = greenSpent,
                                colorless = colorlessSpent
                            )
                        )
                    }

                    is PaymentStrategy.Explicit -> {
                        val credited = manaSolver.creditExplicitSources(currentState, action.playerId, action.paymentStrategy.manaAbilitiesToActivate, manaCost, xValue, faceUpContext)
                        for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                            val (tappedState, tapEvents) = manaAbilitySideEffectExecutor.tapForManaPayingLife(currentState, sourceId, action.playerId, credited[sourceId])
                            currentState = tappedState
                            events.addAll(tapEvents)
                        }
                    }
                }
            }
            // Every non-mana morph cost (life, sacrifice, discard, reveal, exile, return, tap,
            // own-mana-cost, choice) is handed to the shared CostPaymentService. It pauses for the
            // cost-specific decision — battlefield targeting for sacrifice/return/tap, card
            // selection for discard/reveal/exile, yes/no for life — and on payment runs `onPaid`,
            // which flips the creature face up (plus any megamorph faceUpEffect). The resulting
            // TurnFaceUpEvent is picked up by SubmitDecisionHandler, which fires the "when turned
            // face up" triggers and restores priority. A decline runs nothing, leaving the creature
            // face down — equivalent to never having taken the action.
            else -> {
                val flip: com.wingedsheep.sdk.scripting.effects.Effect =
                    faceUpEffect
                        ?.let { TurnFaceUpEffect(EffectTarget.Self) then it }
                        ?: TurnFaceUpEffect(EffectTarget.Self)
                return when (
                    val result = costPaymentService.pay(
                        currentState,
                        action.playerId,
                        morphCost,
                        action.sourceId,
                        CostPaymentContext(onPaid = flip, objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                            captured = true, origin = currentState.objectRef(action.sourceId),
                            source = currentState.objectRef(action.sourceId),
                            resolutionKey = "morph:${action.sourceId.value}:${currentState.objectRef(action.sourceId)?.generation}"))
                    )
                ) {
                    is PaymentResult.Pending ->
                        ExecutionResult.propagatePause(result.state, events + result.events)
                    is PaymentResult.Unaffordable ->
                        ExecutionResult.error(currentState, "Cannot pay the morph cost to turn this creature face up")
                    // Selection / yes-no payments never settle synchronously — they always pause first.
                    else ->
                        ExecutionResult.error(currentState, "Unexpected synchronous morph payment result")
                }
            }
        }

        // Turn the creature face up and add static ability components. The face-down mode marker
        // goes with it: the characteristic-defining effect (and with it disguise's/cloak's ward
        // {2}) ends when the permanent is turned face up — CR 701.40a / 701.58a / 702.168a.
        currentState = currentState.updateEntity(action.sourceId) { c ->
            // Turned face up — Illusionary Mask's "has not been turned face up" rider ends for good.
            var updated = com.wingedsheep.engine.mechanics.FaceUpInstead.removeRider(
                c.without<FaceDownComponent>().without<FaceDownModeComponent>()
                    .with(com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent)
            )
            updated = staticAbilityHandler.addContinuousEffectComponent(updated)
            updated = staticAbilityHandler.addReplacementEffectComponent(updated)
            updated
        }
        // CR 613.7f — a permanent gets a new timestamp each time it turns face up.
        currentState = LayerTimestamps.renew(currentState, action.sourceId)

        // Execute face-up replacement effect (e.g., "put five +1/+1 counters on it")
        if (faceUpEffect != null) {
            val effectContext = com.wingedsheep.engine.handlers.EffectContext(
                sourceId = action.sourceId,
                objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true,
                    origin = currentState.objectRef(action.sourceId), source = currentState.objectRef(action.sourceId),
                    resolutionKey = "face-up:${action.sourceId.value}:${currentState.objectRef(action.sourceId)?.generation}"),
                controllerId = action.playerId,
                programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(TurnFaceUpHandler::class),
            )
            val effectResult = effectExecutorRegistry.execute(currentState, faceUpEffect, effectContext)
            if (effectResult.error == null) {
                currentState = effectResult.state
                events.addAll(effectResult.events)
            }
        }

        val turnFaceUpEvent = TurnFaceUpEvent(
            entityId = action.sourceId,
            cardName = cardName,
            controllerId = action.playerId,
            xValue = if (action.xValue != null && action.xValue > 0) action.xValue else null
        )
        events.add(turnFaceUpEvent)

        // Track "you turned a permanent face up this turn" (Oblivious Bookworm). Per-player
        // count, cleared at the turn boundary by CleanupPhaseManager.
        currentState = currentState.updateEntity(action.playerId) { container ->
            val existing = container.get<TurnedPermanentFaceUpThisTurnComponent>()
                ?: TurnedPermanentFaceUpThisTurnComponent()
            container.with(TurnedPermanentFaceUpThisTurnComponent(existing.count + 1))
        }

        // "As this creature is turned face up, it becomes your choice of …" — asked once this action
        // settles, before state-based actions.
        currentState = TurnedFaceUpChoice.queue(
            currentState, action.sourceId, action.playerId, TurnedFaceUpChoice.of(container, cardRegistry)
        )

        // Player retains priority after turning face up.
        // Must call withPriority to clear priorityPassedBy — otherwise the opponent's
        // earlier pass is treated as still valid, causing both players to appear "passed"
        // and the game to advance without giving the opponent priority after the flip.
        return ExecutionResult.success(currentState.withPriority(action.playerId), events)
    }

    companion object {
        fun create(services: EngineServices): TurnFaceUpHandler {
            return TurnFaceUpHandler(
                services.cardRegistry,
                services.manaSolver,
                services.costHandler,
                services.costCalculator,
                services.effectExecutorRegistry,
                services.manaAbilitySideEffectExecutor,
                services.costPaymentService
            )
        }
    }
}
