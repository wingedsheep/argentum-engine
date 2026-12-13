package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Regression coverage for relational single-player loops with no referent. */
class ForEachRelationalPlayerTest : FunSpec({

    test("a new loop replaces an old aggregate, even when nobody is eligible") {
        val controller = EntityId("controller")
        val other = EntityId("opponent")
        val oldCard = EntityId("old")
        val newCard = EntityId("new")
        val executor = ForEachExecutor(
            { state, _, _ -> EffectResult(state = state, updatedCollections = mapOf("pick" to listOf(newCard))) },
            PredicateEvaluator(cardRegistry = null)
        )
        val effect = (Effects.ForEachPlayer(Player.EachOpponent, listOf(Effects.DrawCards(1))) as ForEachEffect)
            .copy(collectCollections = mapOf("pick" to "all"))
        val base = EffectContext(sourceId = null, controllerId = controller, targets = emptyList())
        val context = base.copy(pipeline = base.pipeline.copy(storedCollections = mapOf("all" to listOf(oldCard))))
        val alone = GameState(turnOrder = listOf(controller))
        executor.execute(alone, effect, context).updatedCollections["all"] shouldBe emptyList()
        val table = GameState(turnOrder = listOf(controller, other))
        executor.execute(table, effect, context).updatedCollections["all"] shouldBe listOf(newCard)
    }

    test("an unresolved ControllerOf reference iterates nobody rather than every active player") {
        var executions = 0
        val executor = ForEachExecutor(
            { state, _, _ ->
                executions += 1
                EffectResult.success(state)
            },
            PredicateEvaluator(cardRegistry = null)
        )
        val player1 = EntityId("player-1")
        val player2 = EntityId("player-2")
        val state = GameState(turnOrder = listOf(player1, player2))
        val effect = Effects.ForEachPlayer(
            Player.ControllerOf("optional target creature"),
            listOf(Effects.DrawCards(1)),
        ) as ForEachEffect

        val result = executor.execute(
            state,
            effect,
            EffectContext(sourceId = null, controllerId = player1, targets = emptyList()),
        )

        result.error shouldBe null
        executions shouldBe 0
        result.state shouldBe state
    }
})
