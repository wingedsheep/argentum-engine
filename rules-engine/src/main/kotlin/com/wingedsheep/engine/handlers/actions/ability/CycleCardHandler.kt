package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.mechanics.mana.ManaAbilityLifeCost
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.CostPaymentChoices
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.drawing.DrawCardsExecutor
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.mechanics.CyclingGrants
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ReplacementEffectProcessor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CardsCycledThisGameComponent
import com.wingedsheep.engine.state.components.player.CycledThisTurnComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.PreventCycling
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.costs.CostAtom
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition

/**
 * Handler for the CycleCard action.
 *
 * Cycling allows a player to pay a cost, discard the card,
 * and draw a new card. It's an activated ability from hand.
 */
class CycleCardHandler(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val manaSolver: ManaSolver,
    private val manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
    private val effectExecutor: ((GameState, Effect, EffectContext) -> EffectResult)?,
    private val replacementProcessor: ReplacementEffectProcessor,
    private val costHandler: CostHandler,
    private val castPermissionUtils: com.wingedsheep.engine.legalactions.utils.CastPermissionUtils? = null
) : ActionHandler<CycleCard> {
    private val amountEvaluator = zones.predicateEvaluator.amounts
    override val actionType: KClass<CycleCard> = CycleCard::class

    override fun validate(state: GameState, action: CycleCard): String? {
        if (!state.hasPriority(action.playerId)) {
            return "You don't have priority"
        }

        // Check if cycling is prevented by any permanent on the battlefield (e.g., Stabilizer)
        if (isCyclingPrevented(state)) {
            return "Cycling is prevented"
        }

        // Cycling is an activated ability of the card in hand (CR 702.29a): an any-zone
        // "players can't activate abilities" (Yuriko, Blade of the Mighty) or a name lock on
        // "sources" (Pithing Needle) forbids it.
        if (castPermissionUtils?.isActivationForbidden(state, action.cardId, action.playerId) == true) {
            return "An effect prevents you from activating that ability right now"
        }

        val container = state.getEntity(action.cardId)
            ?: return "Card not found: ${action.cardId}"

        val cardComponent = container.get<CardComponent>()
            ?: return "Not a card: ${action.cardId}"

        val handZone = ZoneKey(action.playerId, Zone.HAND)
        if (action.cardId !in state.getZone(handZone)) {
            return "Card is not in your hand"
        }

        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return "Card definition not found"

        val cyclingAbility = cyclingOption(state, action, cardDef)
            ?: return "This card doesn't have cycling"

        // The action is client-supplied: a negative X would underflow the cost substitution.
        if (action.xValue != null && action.xValue < 0) {
            return "X can't be negative"
        }

        // Affordability is judged against X=0 when the player hasn't announced X yet — the
        // handler raises the choice, and X=0 is always a legal announcement (CR 107.3a).
        val effectiveCost = reduced(state, action, baseCost(state, action, cyclingAbility.cost, action.xValue))

        if (action.paymentStrategy is PaymentStrategy.Explicit) {
            for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                val sourceContainer = state.getEntity(sourceId)
                    ?: return "Mana source not found: $sourceId"
                if (sourceContainer.has<TappedComponent>()) {
                    return "Mana source is already tapped: $sourceId"
                }
            }
        } else if (!manaSolver.canPay(state, action.playerId, effectiveCost)) {
            return "Not enough mana to cycle this card"
        }

        return nonManaCost(state, action, cyclingAbility)?.let { nonManaCostError(state, action, it) }
    }

    override fun execute(state: GameState, action: CycleCard): ExecutionResult {
        val container = state.getEntity(action.cardId)
            ?: return ExecutionResult.error(state, "Card not found")

        val cardComponent = container.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Not a card")

        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return ExecutionResult.error(state, "Card definition not found")

        val cyclingAbility = cyclingOption(state, action, cardDef)
            ?: return ExecutionResult.error(state, "This card doesn't have cycling")

        // ---------------------------------------------------------------------
        // {X} cycling cost — announce X (CR 107.3a).
        //
        // Cycling is an activated ability (CR 702.29a), so its `{X}` is chosen as the ability is
        // activated. The legal-actions submission path sends a bare CycleCard with no xValue; pause
        // for the choice and re-enter with it bound. The engine-direct path (xValue pre-filled,
        // as scenario tests and the AI use) skips this. Mirrors the mana-X pause in
        // ActivateAbilityHandler.
        // ---------------------------------------------------------------------
        if (cyclingAbility.cost.hasX && action.xValue == null) {
            val fixedMana = cyclingAbility.cost.withXAs(0).cmc
            val maxX = ((manaSolver.getAvailableManaCount(state, action.playerId) - fixedMana) /
                cyclingAbility.cost.xCount.coerceAtLeast(1)).coerceAtLeast(0)
            val continuation = com.wingedsheep.engine.core.CycleCardChooseXContinuation(
                action = action
            )
            return state.suspendForDecision(
                question = { decisionId ->
                    com.wingedsheep.engine.core.ChooseNumberDecision(
                        id = decisionId,
                        playerId = action.playerId,
                        prompt = if (castPermissionUtils?.hasFreeCycling(state, action.playerId) == true) {
                            "Choose X for cycling ${cardComponent.name} (0-$maxX; X = 0 cycles it for {0})"
                        } else {
                            "Choose X for cycling ${cardComponent.name} (0-$maxX)"
                        },
                        context = com.wingedsheep.engine.core.DecisionContext(
                            sourceId = action.cardId,
                            sourceName = cardComponent.name,
                            phase = com.wingedsheep.engine.core.DecisionPhase.CASTING
                        ),
                        minValue = 0,
                        maxValue = maxX
                    )
                },
                answer = continuation
            )
        }

        // A "Cycling—Sacrifice a land" cost (Edge of Autumn) submitted without naming the permanents:
        // ask when there is a real choice; a forced pick is made by CostHandler.
        val nonManaCost = nonManaCost(state, action, cyclingAbility)
        if (nonManaCost is CostAtom.Sacrifice && action.costPayment?.sacrificedPermanents.isNullOrEmpty()) {
            val candidates = costHandler.findSacrificeCostCandidates(
                state, action.playerId, nonManaCost.filter, action.cardId
            )
            if (candidates.size > nonManaCost.count || nonManaCost.distinctNames) {
                return state.suspendForDecision(
                    question = { decisionId ->
                        com.wingedsheep.engine.core.SelectCardsDecision(
                            id = decisionId,
                            playerId = action.playerId,
                            prompt = "${nonManaCost.description.replaceFirstChar { it.uppercase() }} to cycle ${cardComponent.name}",
                            context = com.wingedsheep.engine.core.DecisionContext(
                                sourceId = action.cardId,
                                sourceName = cardComponent.name,
                                phase = com.wingedsheep.engine.core.DecisionPhase.CASTING
                            ),
                            options = candidates,
                            minSelections = nonManaCost.count,
                            maxSelections = nonManaCost.count
                        )
                    },
                    answer = com.wingedsheep.engine.core.CycleCardSacrificeContinuation(
                        action = action, candidates = candidates, count = nonManaCost.count
                    )
                )
            }
        }

        // X is settled from here on. Substituting it into the cost leaves an ordinary X-free cost,
        // so every payment path below (pool, auto-tap, explicit taps) works unchanged.
        val announcedX = action.xValue?.takeIf { cyclingAbility.cost.hasX }
        val cyclingCost = reduced(state, action, baseCost(state, action, cyclingAbility.cost, announcedX))

        var currentState = state
        val events = mutableListOf<GameEvent>()
        val ownerId = cardComponent.ownerId ?: action.playerId

        // Pay the cycling cost - use floating mana first, then tap lands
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

        val partialResult = pool.payPartial(cyclingCost)
        val poolAfterPayment = partialResult.newPool
        val remainingCost = partialResult.remainingCost
        val manaSpentFromPool = partialResult.manaSpent

        var whiteSpent = manaSpentFromPool.white
        var blueSpent = manaSpentFromPool.blue
        var blackSpent = manaSpentFromPool.black
        var redSpent = manaSpentFromPool.red
        var greenSpent = manaSpentFromPool.green
        var colorlessSpent = manaSpentFromPool.colorless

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

        // Tap lands for remaining cost
        if (!remainingCost.isEmpty()) {
            if (action.paymentStrategy is PaymentStrategy.Explicit) {
                // Tap specified sources explicitly
                val credited = manaSolver.creditExplicitSources(currentState, action.playerId, action.paymentStrategy.manaAbilitiesToActivate, remainingCost)
                for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                    val (tappedState, tapEvents) = ManaAbilityLifeCost.tapForManaPayingLife(zones, currentState, sourceId, action.playerId, credited[sourceId])
                    currentState = tappedState
                    events.addAll(tapEvents)
                }
            } else {
                val solution = manaSolver.solve(currentState, action.playerId, remainingCost, 0)
                    ?: return ExecutionResult.error(state, "Not enough mana to cycle")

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
        }

        events.add(
            ManaSpentEvent(
                playerId = action.playerId,
                reason = "Cycle ${cardComponent.name}",
                white = whiteSpent,
                blue = blueSpent,
                black = blackSpent,
                red = redSpent,
                green = greenSpent,
                colorless = colorlessSpent
            )
        )

        // The non-mana half of the cost — life (Street Wraith) or a sacrifice (Edge of Autumn). After
        // the mana, so a land tapped for a cost increase can still be the one sacrificed (mana
        // abilities are activated before costs are paid, CR 601.2g via CR 602.2b).
        if (nonManaCost != null) {
            val paid = costHandler.payAbilityCost(
                currentState, AbilityCost.Atom(nonManaCost), action.cardId, action.playerId, ManaPool(),
                CostPaymentChoices(sacrificeChoices = action.costPayment?.sacrificedPermanents ?: emptyList())
            )
            if (!paid.success) return ExecutionResult.error(state, paid.error ?: "Cannot pay the cycling cost")
            currentState = paid.newState!!
            events.addAll(paid.events)
        }

        // Discard the card to pay the cycling cost (CR 702.29a: "Cycling [cost]" means
        // "[Cost], Discard this card: Draw a card."), through the shared discard path so that
        // "whenever you discard" payoffs see it (Magmakin Artillerist) *and* a card-intrinsic
        // discard replacement applies — cycling a madness card exiles it and offers the madness
        // cast (CR 702.35a), which is the classic Fiery Temper line. The discard event and the
        // zone change land before CardCycledEvent, so a card that triggers on both (CR 702.29d)
        // sees them in the order they happened.
        val discardResult = zones.discardCards(currentState, action.playerId, listOf(action.cardId), asCyclingCost = true)
        currentState = discardResult.state
        events.addAll(discardResult.events)

        // "Cycled a card named X N times this game" (Yidaro, Wandering Monster) — counted before
        // the event so a "when you cycle" trigger already sees this cycle. "For the first time each
        // turn" (Valiant Rescuer) is read before this cycle marks the player.
        val firstCycleThisTurn = currentState.getEntity(action.playerId)?.has<CycledThisTurnComponent>() != true
        currentState = currentState.updateEntity(action.playerId) { player ->
            player.with((player.get<CardsCycledThisGameComponent>() ?: CardsCycledThisGameComponent()).record(cardComponent.name))
                .with(CycledThisTurnComponent)
        }

        // Emit cycling event (for cycling triggers like Astral Slide)
        events.add(CardCycledEvent(action.playerId, action.cardId, cardComponent.name, announcedX, firstThisTurn = firstCycleThisTurn))

        currentState = currentState.tick()

        // Draw a card using DrawCardsExecutor (checks replacement shields).
        // Cycling is "Discard this card: Draw a card" (CR 702.29a). The announcement-site
        // modifier (CR 121.2a) fires via executeDraws → checkDrawAmount before the per-card loop.
        val drawExecutor = DrawCardsExecutor(
            cardRegistry = cardRegistry,
            effectExecutor = effectExecutor,
            replacementProcessor = replacementProcessor,
            amountEvaluator = amountEvaluator
        )
        // The draw carries the cycled card, so "if a cycling ability of a nonland card would cause
        // you to draw" (Unpredictable Cyclone) can match it and refer to "the cycled card".
        val drawResult = drawExecutor.executeDraws(currentState, action.playerId, 1, cycledCardId = action.cardId)
        if (drawResult.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(
                drawResult.state,
                events + drawResult.events
            )
        }
        currentState = drawResult.newState
        events.addAll(drawResult.events)

        // Cycling doesn't change priority
        return ExecutionResult.success(currentState, events)
    }

    /** The printed or granted cycling ability [action] names (`CycleCard.grantedBy`). */
    private fun cyclingOption(
        state: GameState,
        action: CycleCard,
        cardDef: CardDefinition
    ): KeywordAbility.Cycling? = CyclingGrants.plainCyclingOptions(
        state, action.cardId, cardDef,
        CyclingGrants.handGrants(state, action.playerId, cardRegistry, zones.predicateEvaluator),
        zones.predicateEvaluator
    ).firstOrNull { it.grantedBy == action.grantedBy }?.ability

    /**
     * The printed cycling cost with X bound, or {0} under a free-cycling grant (New Perspectives) —
     * see [CastPermissionUtils.cyclingBaseCost].
     */
    private fun baseCost(state: GameState, action: CycleCard, printed: ManaCost, xValue: Int?): ManaCost =
        castPermissionUtils?.cyclingBaseCost(printed, xValue, state, action.playerId)
            ?: printed.withXAs(xValue ?: 0)

    /**
     * [cost] after the board's activated-ability cost reductions — cycling is an activated ability
     * of the card in hand (CR 702.29a), so Zirda's "abilities you activate" reaches it. Applied to
     * the X-substituted cost: the total is locked in once X is announced (CR 601.2f via 602.2b).
     */
    private fun reduced(state: GameState, action: CycleCard, cost: ManaCost): ManaCost =
        castPermissionUtils?.applyActivatedAbilityCostReduction(cost, state, action.cardId, action.playerId)
            ?: cost

    /** The life or sacrifice this cycle owes besides mana; null when none, or under a free-cycling grant. */
    private fun nonManaCost(state: GameState, action: CycleCard, option: KeywordAbility.Cycling): CostAtom? =
        if (castPermissionUtils == null) option.nonManaCost
        else castPermissionUtils.cyclingNonManaCost(option.nonManaCost, state, action.playerId)

    /** Why [cost] can't be paid as [action] submits it, or null. The submitted permanents are client-supplied. */
    private fun nonManaCostError(state: GameState, action: CycleCard, cost: CostAtom): String? {
        if (!costHandler.canPayAbilityCost(state, AbilityCost.Atom(cost), action.cardId, action.playerId, ManaPool())) {
            return "You can't ${cost.description} to cycle this card"
        }
        val chosen = action.costPayment?.sacrificedPermanents.orEmpty()
        if (cost !is CostAtom.Sacrifice || chosen.isEmpty()) return null
        val candidates = costHandler.findSacrificeCostCandidates(state, action.playerId, cost.filter, action.cardId)
        return if (chosen.size == cost.count && chosen.toSet().size == chosen.size && candidates.containsAll(chosen)) null
        else "Those permanents can't pay this card's cycling cost"
    }

    private fun isCyclingPrevented(state: GameState): Boolean {
        for (entityId in state.getBattlefield()) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            if (cardDef.script.staticAbilities.any { it is PreventCycling }) {
                return true
            }
        }
        return false
    }

    companion object {
        fun create(services: EngineServices): CycleCardHandler {
            return CycleCardHandler(
                services.zones,
                services.cardRegistry,
                services.manaSolver,
                services.manaAbilitySideEffectExecutor,
                services.effectExecutorRegistry::execute,
                services.replacementEffectProcessor,
                services.costHandler,
                services.castPermissionUtils
            )
        }
    }
}
