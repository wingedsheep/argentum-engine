package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.references.Player
import kotlin.reflect.KClass

/**
 * Executor for AnyPlayerMayPayEffect.
 *
 * Handles "any player may [cost]." with two branching outcomes:
 *  - As soon as any player pays, [AnyPlayerMayPayEffect.consequence] runs and no further players
 *    are asked ("any player may sacrifice…; if a player does, …" — Prowling Pangolin).
 *  - If no player pays, [AnyPlayerMayPayEffect.consequenceIfNonePaid] runs instead
 *    ("…unless any player pays N life" — Aether Rift).
 *
 * Players are asked in APNAP order; players who can't pay are skipped. Supported costs are
 * [CostAtom.Sacrifice] and [CostAtom.TapPermanents] (card selection — "any opponent may tap an
 * untapped creature they control", Reservoir Kraken) and [CostAtom.PayLife] (yes/no); a null cost is a free
 * choice, a plain yes/no on the effect's prompt (Sin Prodder). The surrounding pipeline's
 * stored collections are threaded into whichever consequence fires so it can reference cards
 * gathered earlier in the same resolution.
 */
class AnyPlayerMayPayExecutor(
    private val decisionHandler: DecisionHandler = DecisionHandler(),
    private val executeEffect: ((GameState, Effect, EffectContext) -> EffectResult)? = null,
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<AnyPlayerMayPayEffect> {

    override val effectType: KClass<AnyPlayerMayPayEffect> = AnyPlayerMayPayEffect::class

    override fun execute(
        state: GameState,
        effect: AnyPlayerMayPayEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.error(state, "No source for any player may pay effect")

        // Get players in APNAP order (CR 101.4), skipping anyone who has left the game
        if (state.activePlayerId == null) {
            return EffectResult.error(state, "No active player")
        }
        val apnapOrder = state.apnapOrder
        val excluded = effect.except?.let { context.resolvePlayerTarget(EffectTarget.PlayerRef(it), state) }

        // Scope to the players the effect offers the choice to ("any opponent may…" vs
        // "any player may…"), preserving APNAP order. Opponents are relative to the controller.
        val eligible = when (effect.eligiblePlayers) {
            Player.Each, Player.ActivePlayerFirst -> apnapOrder
            Player.EachStartingWithYou -> state.turnOrderStartingWith(context.controllerId)
            Player.EachStartingWithNextOpponent -> state.turnOrderStartingWithNextOpponent(context.controllerId)
            Player.EachOpponent -> state.getOpponents(context.controllerId).toSet()
                .let { opponents -> apnapOrder.filter { it in opponents } }
            Player.EachOtherPlayer -> apnapOrder.filter { it != context.controllerId }
            Player.EachTeammate -> state.getTeammates(context.controllerId).toSet()
                .let { teammates -> apnapOrder.filter { it in teammates } }
            Player.You -> apnapOrder.filter { it == context.controllerId }
            else -> apnapOrder
        }.let { if (excluded == null) it else it - excluded }

        // Offer a mana payment by chaining the normal source-selection prompts.
        // Each decline (including unaffordability) advances to the next player in
        // APNAP order. A payment ends the chain without asking the remaining players.
        val cost = effect.manaCostOfSpell?.let { target ->
            // Read the spell, not the price its caster paid (kicker, taxes, reductions, etc.).
            // A missing or face-down spell has no payable cost. A printed {0} is payable.
            val id = context.resolveTarget(target, state)
            val spell = id?.let { state.getEntity(it)?.get<SpellOnStackComponent>() }
            val mana = if (id != null && spell != null && !spell.castFaceDown) {
                predicateEvaluator.manaCostOf(state, id)?.withXAs(spell.xValue ?: 0)
            } else null
            if (mana == null) return runConsequence(state, effect.consequenceIfNonePaid, context)
            Costs.pay.Mana(mana)
        } ?: effect.cost
        if (cost is PayCost.Atom && cost.atom is CostAtom.Mana) {
            val offers = eligible.foldRight(effect.consequenceIfNonePaid ?: Effects.Nothing) { player, next ->
                Effects.PayOrSuffer(
                    cost = cost,
                    suffer = next,
                    player = EffectTarget.SpecificEntity(player),
                    consequenceDescription = effect.consequenceDescription ?: effect.consequenceIfNonePaid?.description,
                    onPaid = effect.consequence
                )
            }
            return runConsequence(state, offers, context)
        }

        val sourceContainer = state.getEntity(sourceId)
            ?: return EffectResult.error(state, "Source entity not found")
        val sourceCard = sourceContainer.get<CardComponent>()
            ?: return EffectResult.error(state, "Source has no card component")
        return askNextPlayer(state, effect, context, sourceId, sourceCard.name, eligible, 0)
    }

    /**
     * Ask the next player in APNAP order if they want to pay the cost.
     * Skips players who can't pay. If no one is left to ask, runs the "none paid" consequence.
     */
    private fun askNextPlayer(
        state: GameState,
        effect: AnyPlayerMayPayEffect,
        context: EffectContext,
        sourceId: EntityId,
        sourceName: String,
        playerOrder: List<EntityId>,
        currentIndex: Int
    ): EffectResult {
        // Find the next player who can pay
        var index = currentIndex
        while (index < playerOrder.size) {
            val playerId = playerOrder[index]
            if (canPlayerPay(state, playerId, effect.cost, sourceId)) {
                break
            }
            index++
        }

        // No more players can pay - run the "none paid" branch (e.g., reanimate the card).
        if (index >= playerOrder.size) {
            return runConsequence(state, effect.consequenceIfNonePaid, context)
        }

        val playerId = playerOrder[index]
        if (effect.cost == null) {
            return askPlayerToChoose(state, effect, context, sourceId, sourceName, playerId, playerOrder, index)
        }
        return when (val atom = (effect.cost as? PayCost.Atom)?.atom) {
            is CostAtom.Sacrifice -> askPlayerToSelect(
                state, effect, context, atom, atom.count, atom.filter,
                findValidPermanentsOnBattlefield(state, playerId, atom, sourceId),
                sourceId, sourceName, playerId, playerOrder, index
            )
            is CostAtom.TapPermanents -> askPlayerToSelect(
                state, effect, context, atom, atom.count, atom.filter,
                tapCandidates(state, playerId, effect.cost, sourceId),
                sourceId, sourceName, playerId, playerOrder, index
            )
            is CostAtom.PayLife -> askPlayerToPayLife(
                state, effect, context, atom, sourceId, sourceName,
                playerId, playerOrder, index
            )
            else -> EffectResult.error(state, "Unsupported cost type for AnyPlayerMayPay: ${effect.cost?.let { it::class.simpleName }}")
        }
    }

    private fun canPlayerPay(
        state: GameState,
        playerId: EntityId,
        cost: PayCost?,
        sourceId: EntityId
    ): Boolean {
        // A free choice costs nothing, so every eligible player can accept it.
        if (cost == null) return true
        return when (val atom = (cost as? PayCost.Atom)?.atom) {
            is CostAtom.Sacrifice -> {
                val validPermanents = findValidPermanentsOnBattlefield(state, playerId, atom, sourceId)
                validPermanents.size >= atom.count
            }
            is CostAtom.TapPermanents -> tapCandidates(state, playerId, cost, sourceId).size >= atom.count
            // CR 119.4: a player may pay life only if their life total is at least the amount.
            is CostAtom.PayLife -> {
                CostAtomAmounts.canPayLife( // CR 810.9a / 119.8
                    state, playerId, CostAtomAmounts.life(state, atom, playerId, predicateEvaluator, sourceId), LifePaymentPurpose.OTHER
                )
            }
            else -> false
        }
    }

    /** Offer a permanent-selection cost (sacrifice / tap) to [playerId] over [validPermanents]. */
    private fun askPlayerToSelect(
        state: GameState,
        effect: AnyPlayerMayPayEffect,
        context: EffectContext,
        cost: CostAtom,
        count: Int,
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        validPermanents: List<EntityId>,
        sourceId: EntityId,
        sourceName: String,
        playerId: EntityId,
        playerOrder: List<EntityId>,
        currentIndex: Int
    ): EffectResult {
        val prompt = AnyPlayerMayPayPrompt.selection(cost, sourceName, effect.consequence, effect.consequenceIfNonePaid)

        val continuation = anyPlayerMayPayContinuation(
            effect, context,

            currentPlayerId = playerId,
            remainingPlayers = playerOrder.drop(currentIndex + 1),
            sourceId = sourceId,
            sourceName = sourceName,
            requiredCount = count,
            filter = filter
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = playerId,
            sourceId = sourceId,
            sourceName = sourceName,
            prompt = prompt,
            options = validPermanents,
            minSelections = 0,
            maxSelections = count,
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

    private fun askPlayerToPayLife(
        state: GameState,
        effect: AnyPlayerMayPayEffect,
        context: EffectContext,
        cost: CostAtom.PayLife,
        sourceId: EntityId,
        sourceName: String,
        playerId: EntityId,
        playerOrder: List<EntityId>,
        currentIndex: Int
    ): EffectResult {
        val life = CostAtomAmounts.life(state, cost, playerId, predicateEvaluator, sourceId)
        val prompt = effect.prompt ?: "Pay $life life to prevent $sourceName's effect?"

        val decision = { decisionId: String -> YesNoDecision(
            id = decisionId,
            playerId = playerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            yesText = "Pay $life life",
            noText = "Don't pay"
        ) }

        val continuation = anyPlayerMayPayContinuation(
            effect, context,

            currentPlayerId = playerId,
            remainingPlayers = playerOrder.drop(currentIndex + 1),
            sourceId = sourceId,
            sourceName = sourceName,
            requiredCount = life,
            filter = com.wingedsheep.sdk.scripting.GameObjectFilter.Any
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation, emptyList()))
    }

    /** Offer a free choice (null cost) to [playerId]: a plain yes/no on the effect's prompt. */
    private fun askPlayerToChoose(
        state: GameState,
        effect: AnyPlayerMayPayEffect,
        context: EffectContext,
        sourceId: EntityId,
        sourceName: String,
        playerId: EntityId,
        playerOrder: List<EntityId>,
        currentIndex: Int
    ): EffectResult {
        val continuation = anyPlayerMayPayContinuation(
            effect, context,
            currentPlayerId = playerId,
            remainingPlayers = playerOrder.drop(currentIndex + 1),
            sourceId = sourceId,
            sourceName = sourceName,
            requiredCount = 0,
            filter = com.wingedsheep.sdk.scripting.GameObjectFilter.Any
        )
        val decision = AnyPlayerMayPayPrompt.freeChoice(effect.prompt.orEmpty(), playerId, sourceId, sourceName)
        return EffectResult.from(state.suspendForDecision(decision, continuation, emptyList()))
    }

    private fun anyPlayerMayPayContinuation(
        effect: AnyPlayerMayPayEffect,
        context: EffectContext,
        currentPlayerId: EntityId,
        remainingPlayers: List<EntityId>,
        sourceId: EntityId,
        sourceName: String,
        requiredCount: Int,
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter
    ): AnyPlayerMayPayContinuation = AnyPlayerMayPayContinuation(
            programOrigin = context.programOrigin,
        resolvingTriggeredAbility = context.resolvingTriggeredAbility,
        currentPlayerId = currentPlayerId,
        remainingPlayers = remainingPlayers,
        sourceId = sourceId,
        sourceName = sourceName,
        controllerId = context.controllerId,
        cost = effect.cost,
        consequence = effect.consequence,
        consequenceIfNonePaid = effect.consequenceIfNonePaid,
        prompt = effect.prompt,
        storePayerAs = effect.storePayerAs,
        requiredCount = requiredCount,
        filter = filter,
        storedCollections = context.pipeline.storedCollections,
        triggeringEntityId = context.triggeringEntityId,
        triggeringPlayerId = context.triggeringPlayerId,
        objectReferences = context.objectReferences
    )

    /**
     * Run one of the two consequence branches (may be null = nothing). Carries the pipeline's
     * stored collections so the effect can reference cards gathered earlier this resolution.
     */
    private fun runConsequence(state: GameState, consequence: Effect?, context: EffectContext): EffectResult {
        if (consequence == null) return EffectResult.success(state)
        val executor = executeEffect ?: return EffectResult.success(state)
        return executor(state, consequence, context)
    }

    /**
     * The permanents [playerId] may sacrifice to pay a [CostAtom.Sacrifice] whose source is
     * [sourceId] — the same source-relative rule the resumer applies when it asks the *next* player
     * (see `SacrificeAndPayContinuationResumer.askNextPlayerForAnyPlayerMayPay`): the atom's own
     * `excludeSelf` decides whether the source is in the pool, and nothing else does.
     */
    private fun findValidPermanentsOnBattlefield(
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
            predicateEvaluator = predicateEvaluator
        )

    /**
     * The untapped permanents [playerId] may tap to pay a [CostAtom.TapPermanents] [cost] — the one
     * pool the cost-payment service uses everywhere else, so the resumer's next-player prompt and
     * this first prompt can't disagree.
     */
    private fun tapCandidates(state: GameState, playerId: EntityId, cost: PayCost?, sourceId: EntityId): List<EntityId> =
        cost?.let { CostPaymentService.selectionCandidates(state, playerId, it, sourceId, predicateEvaluator) }.orEmpty()
}
