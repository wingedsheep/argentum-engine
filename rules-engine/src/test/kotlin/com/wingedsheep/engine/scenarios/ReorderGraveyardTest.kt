package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ReorderGraveyardEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/**
 * [ReorderGraveyardEffect] — "reorder your graveyard as you choose" (Fossil Find). The player orders
 * every card already in their graveyard; nothing moves zones. Graveyard order is only tracked when a
 * card in the game reads it, so the question is asked only then.
 */
class ReorderGraveyardTest : ScenarioTestBase() {
    init {
        fun threeCardGraveyard() = scenario().withPlayers("Owner", "Opponent")
            .withCardInGraveyard(1, "Swamp").withCardInGraveyard(1, "Grizzly Bears").withCardInGraveyard(1, "Island")
            .build()

        fun reorder(game: ScenarioTestBase.TestGame, effect: com.wingedsheep.sdk.scripting.effects.Effect = ReorderGraveyardEffect(),
                    context: EffectContext = EffectContext(controllerId = game.player1Id, sourceId = null)) =
            services.effectExecutorRegistry.execute(game.state, effect, context)

        test("a game that doesn't track graveyard order resolves with no question and the order unchanged") {
            val game = threeCardGraveyard()
            val before = game.state.getGraveyard(game.player1Id)
            val result = reorder(game)
            result.outcome shouldBe Outcome.Done
            result.state.pendingDecision shouldBe null
            result.state.getGraveyard(game.player1Id) shouldBe before
        }

        test("the owner orders the whole graveyard, top first, and no card changes zones") {
            val game = threeCardGraveyard()
            game.state = game.state.copy(preserveGraveyardOrder = true)
            val oldestFirst = game.state.getGraveyard(game.player1Id)
            val refs = oldestFirst.map { game.state.objectRef(it) }
            val result = reorder(game)
            (result.outcome is Outcome.Paused) shouldBe true
            result.events.filterIsInstance<ZoneChangeEvent>() shouldBe emptyList()
            game.state = result.state
            val question = game.state.pendingDecision as OrderObjectsDecision
            question.playerId shouldBe game.player1Id
            question.objects shouldBe oldestFirst.reversed()
            question.prompt shouldBe "Reorder your graveyard as you choose (top card first)"
            question.firstLabel shouldBe "TOP OF GRAVEYARD"
            question.lastLabel shouldBe "BOTTOM OF GRAVEYARD"

            val (swamp, bears, island) = oldestFirst
            val topFirst = listOf(swamp, island, bears)
            val answered = game.submitDecision(OrderedResponse(question.id, topFirst))
            answered.error shouldBe null
            answered.events.filterIsInstance<GraveyardOrderedEvent>().single().topFirst shouldBe topFirst
            game.state.getGraveyard(game.player1Id) shouldBe topFirst.reversed()
            oldestFirst.map { game.state.objectRef(it) } shouldBe refs
        }

        test("an answer that leaves a card out is rejected") {
            val game = threeCardGraveyard()
            game.state = game.state.copy(preserveGraveyardOrder = true)
            game.state = reorder(game).state
            val question = game.state.pendingDecision as OrderObjectsDecision
            (game.submitDecision(OrderedResponse(question.id, question.objects.drop(1))).error != null) shouldBe true
        }

        test("one card, or only copies of one card, leaves nothing to order") {
            val single = scenario().withPlayers("Owner", "Opponent").withCardInGraveyard(1, "Swamp").build()
            single.state = single.state.copy(preserveGraveyardOrder = true)
            reorder(single).state.pendingDecision shouldBe null

            val copies = scenario().withPlayers("Owner", "Opponent")
                .withCardInGraveyard(1, "Grizzly Bears").withCardInGraveyard(1, "Grizzly Bears").build()
            copies.state = copies.state.copy(preserveGraveyardOrder = true)
            reorder(copies).state.pendingDecision shouldBe null
        }

        test("a targeted player is asked about their own graveyard") {
            val game = scenario().withPlayers("Owner", "Opponent")
                .withCardInGraveyard(2, "Swamp").withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(1, "Island").withCardInGraveyard(1, "Forest").build()
            game.state = game.state.copy(preserveGraveyardOrder = true)
            val result = reorder(game, ReorderGraveyardEffect(EffectTarget.ContextTarget(0)),
                EffectContext(controllerId = game.player1Id, sourceId = null,
                    targets = listOf(ChosenTarget.Player(game.player2Id))))
            val question = result.state.pendingDecision as OrderObjectsDecision
            question.playerId shouldBe game.player2Id
            question.objects shouldBe game.state.getGraveyard(game.player2Id).reversed()
        }

        test("the instructions after the reorder run once it is answered") {
            val game = threeCardGraveyard()
            game.state = game.state.copy(preserveGraveyardOrder = true)
            game.state = reorder(game, CompositeEffect(listOf(ReorderGraveyardEffect(), Effects.GainLife(3)))).state
            game.getLifeTotal(1) shouldBe 20
            val question = game.state.pendingDecision as OrderObjectsDecision
            game.submitDecision(OrderedResponse(question.id, question.objects)).error shouldBe null
            game.getLifeTotal(1) shouldBe 23
        }
    }
}
