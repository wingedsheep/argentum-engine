package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.CreateTokenCopyRemainingContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateRandomCreatureTokenWithManaValueEffect
import kotlin.reflect.KClass

/**
 * Executor for [CreateRandomCreatureTokenWithManaValueEffect] — the Momir Basic avatar payoff.
 *
 * Composes three atomic steps: gather the candidate creatures, select one at random with the
 * game's seeded RNG, and mint a token copy of it.
 *
 *  1. **Gather** — read the set-scoped eligible-creature pool from the active
 *     [Format.MomirBasic.eligibleCreatureNames] and filter to creatures whose mana value equals
 *     the resolved [CreateRandomCreatureTokenWithManaValueEffect.manaValue]. The list is *filtered*
 *     (not re-collected from the registry, whose map order is unspecified) and re-sorted by name so
 *     the candidate order is deterministic regardless of how the pool was supplied — a precondition
 *     for replay-stable RNG.
 *
 *     Creatures with genuinely **no mana cost** ([CardDefinition.hasNoManaCost]) are dropped, and
 *     dropped here rather than only at the pool's source: the pool is opaque data supplied from
 *     outside the engine, so this is the only place the exclusion can be guaranteed. A card with
 *     no mana cost has mana value 0 (CR 202.1b — no mana cost is an *unpayable* cost, CR 118.6),
 *     which silently lands it in the X=0 bucket even though it is not a card anybody could ever
 *     cast: in practice these are the meld results (CR 701.42) such as
 *     Hanweir, the Writhing Township, which exist in the corpus but are never real deck cards.
 *     "{0}" is a *printed*, payable cost and stays eligible (Ornithopter, Memnite).
 *  2. **Select** — `GameRng.pick` over the sorted candidates, threading the advanced RNG back onto
 *     the state. If no creature has that mana value, nothing happens (the activation cost was still
 *     paid — CR: an effect that can't do anything does nothing).
 *  3. **Mint** — [TokenFromDefinition.mint] puts a token copy of the chosen definition onto the
 *     controller's battlefield.
 */
class CreateRandomCreatureTokenWithManaValueExecutor(
    private val amountEvaluator: DynamicAmountEvaluator,
    private val staticAbilityHandler: StaticAbilityHandler? = null,
    private val cardRegistry: CardRegistry
) : EffectExecutor<CreateRandomCreatureTokenWithManaValueEffect> {

    override val effectType: KClass<CreateRandomCreatureTokenWithManaValueEffect> =
        CreateRandomCreatureTokenWithManaValueEffect::class

    override fun execute(
        state: GameState,
        effect: CreateRandomCreatureTokenWithManaValueEffect,
        context: EffectContext
    ): EffectResult {
        val manaValue = amountEvaluator.evaluate(state, effect.manaValue, context)

        // The candidate pool is the active Momir/Vanguard format's set-scoped creature list.
        // Outside that format there is no pool, so the effect does nothing.
        val pool = (state.format as? Format.MomirBasic)?.eligibleCreatureNames ?: emptyList()

        val candidates = pool
            .mapNotNull { cardRegistry.getCard(it) }
            .filter { it.isCreature && !it.hasNoManaCost && it.cmc == manaValue }
            .sortedBy { it.name }

        if (candidates.isEmpty()) {
            // No creature of that mana value — cost already paid, nothing to create (CR 608.2g).
            return EffectResult.success(state)
        }

        val (chosen, stateAfterPick) = state.nextRandom { pick(candidates) }

        // "Created under your control instead" (Crafty Cutpurse, Gather Specimens) before any other
        // token replacement, judged on the creature picked. A question pauses on the state *before*
        // the pick, so the re-run after the answer draws the same creature from the same seed.
        val tokenControllerId = com.wingedsheep.engine.core.CardEntityFactory.create(chosen, ownerId = context.controllerId)
            .get<com.wingedsheep.engine.state.components.identity.CardComponent>()
            ?.let { wouldBe ->
                when (val redirect = TokenCreationReplacementHelper.redirectController(
                    stateAfterPick, context.controllerId, wouldBe, context, effect, amountEvaluator.predicates,
                    pauseState = state,
                )) {
                    is TokenControllerRedirect.Resolved -> redirect.controllerId
                    is TokenControllerRedirect.Ask -> return redirect.result
                }
            } ?: context.controllerId

        // "If one or more tokens would be created under your control, that many … are created
        // instead" (Holo-Engineer). A question about the substitute pauses on the state *before*
        // the pick, so the re-run after the answer draws the same creature from the same seed.
        val prospective = com.wingedsheep.engine.core.CardEntityFactory.create(chosen, ownerId = tokenControllerId)
            .get<com.wingedsheep.engine.state.components.identity.CardComponent>()
        val count = if (prospective == null) 1 else TokenCreationReplacementHelper.applyCountReplacements(
            TokenEntryGroups.boardBefore(state, context), tokenControllerId, 1, prospective, amountEvaluator.predicates
        )
        if (prospective != null) {
            TokenCreationReplacementHelper.substituteIfReplaced(
                stateAfterPick, prospective, tokenControllerId, count, context, effect,
                amountEvaluator.predicates, staticAbilityHandler, cardRegistry,
                pauseState = state,
            )?.let { return it }
        }

        val picked = context.copy(pipeline = context.pipeline.copy(
            chosenValues = context.pipeline.chosenValues + (PICKED_CREATURE to chosen.name)
        ))
        return createTokens(stateAfterPick, effect, picked, tokenControllerId, count)
    }

    /**
     * Create [count] copies of the creature [context] remembers as picked. While one asks a question
     * as it enters, a [CreateTokenCopyRemainingContinuation] beneath it owes the rest, which are then
     * created by re-entering here.
     */
    fun createTokens(
        state: GameState,
        effect: CreateRandomCreatureTokenWithManaValueEffect,
        context: EffectContext,
        controllerId: EntityId,
        count: Int,
    ): EffectResult {
        val picked = context.pipeline.chosenValues[PICKED_CREATURE]?.let { cardRegistry.getCard(it) }
            ?: return EffectResult.success(state)
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (remaining in GameLimits.cappedTokenCount(count, "random creature tokens") - 1 downTo 0) {
            val owing = if (remaining == 0) newState else newState.pushContinuation(
                CreateTokenCopyRemainingContinuation(effect, context, controllerId, remaining)
            )
            val minted = TokenFromDefinition.mint(
                state = owing,
                cardDef = picked,
                controllerId = controllerId,
                cardRegistry = cardRegistry,
                staticAbilityHandler = staticAbilityHandler,
                predicateEvaluator = amountEvaluator.predicates,
                entryGroup = TokenEntryGroups.group(context)
            )
            events += minted.events
            if (minted.outcome !is Outcome.Done) return minted.copy(events = events)
            newState = if (remaining == 0) minted.state else minted.state.popContinuation().second
        }
        return EffectResult.success(newState, events)
    }

    private companion object {
        /** Records the creature picked, so the tokens still owed after a question copy the same one. */
        const val PICKED_CREATURE = "__randomCreaturePicked"
    }
}
