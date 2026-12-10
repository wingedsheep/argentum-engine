package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Fossil Find (SHM #206) — {R/G} Sorcery.
 * "Return a card at random from your graveyard to your hand, then reorder your graveyard as you choose."
 */
class FossilFindScenarioTest : ScenarioTestBase() {

    init {
        fun board() = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Fossil Find")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withCardInGraveyard(1, "Swamp").withCardInGraveyard(1, "Grizzly Bears").withCardInGraveyard(1, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("returns one graveyard card to hand; with order untracked there is nothing to answer") {
            val game = board()
            val graveyard = game.state.getGraveyard(game.player1Id)
            game.castSpell(1, "Fossil Find").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            val returned = game.state.getHand(game.player1Id).filter { it in graveyard }
            returned.size shouldBe 1
            game.state.getGraveyard(game.player1Id).filter { it in graveyard } shouldContainExactlyInAnyOrder (graveyard - returned.single())
            game.isInGraveyard(1, "Fossil Find") shouldBe true
        }

        test("when graveyard order is tracked, the caster reorders the cards left behind") {
            val game = board()
            game.state = game.state.copy(preserveGraveyardOrder = true)
            val graveyard = game.state.getGraveyard(game.player1Id)
            game.castSpell(1, "Fossil Find").error shouldBe null
            game.resolveStack()
            val question = game.state.pendingDecision as OrderObjectsDecision
            val returned = game.state.getHand(game.player1Id).single { it in graveyard }
            withClue("the question covers exactly the cards still in the graveyard, top first") {
                question.playerId shouldBe game.player1Id
                question.objects shouldBe (graveyard - returned).reversed()
            }
            val topFirst = question.objects.reversed()
            game.submitDecision(OrderedResponse(question.id, topFirst)).error shouldBe null
            game.resolveStack()
            withClue("the chosen order stands beneath Fossil Find, which went to the graveyard last") {
                game.state.getGraveyard(game.player1Id).filter { it in graveyard } shouldBe topFirst.reversed()
                game.isInGraveyard(1, "Fossil Find") shouldBe true
            }
        }

        test("an empty graveyard returns nothing and asks nothing") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Fossil Find")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.state = game.state.copy(preserveGraveyardOrder = true)
            game.castSpell(1, "Fossil Find").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            game.state.getHand(game.player1Id).size shouldBe 0
            game.isInGraveyard(1, "Fossil Find") shouldBe true
        }
    }
}
