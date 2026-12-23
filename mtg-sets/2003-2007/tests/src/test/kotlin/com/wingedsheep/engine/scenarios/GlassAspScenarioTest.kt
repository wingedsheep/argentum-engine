package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.StopDelayedTrigger
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class GlassAspScenarioTest : ScenarioTestBase() {

    /** Player 1 attacks player 2 with [asps] unblocked Glass Asps; stops once the damage triggers have resolved. */
    private fun afterCombat(asps: Int, forests: Int): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withActivePlayer(1)
        repeat(asps) { builder.withCardOnBattlefield(1, "Glass Asp") }
        repeat(forests) { builder.withCardOnBattlefield(2, "Forest") }
        repeat(5) {
            builder.withCardInLibrary(1, "Mountain")
            builder.withCardInLibrary(2, "Forest")
        }
        val game = builder.build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        val attackers = game.findAllPermanents("Glass Asp")
        attackers.size shouldBe asps
        game.execute(DeclareAttackers(game.player1Id, attackers.associateWith { game.player2Id })).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
        game.resolveStack()
        game.getLifeTotal(2) shouldBe 20 - 2 * asps
        game.state.delayedTriggers.size shouldBe asps
        return game
    }

    private fun TestGame.offers(player: Int) = getLegalActions(player).filter { it.action is StopDelayedTrigger }

    init {
        test("unpaid, the damaged player loses 2 life at their next draw step and can no longer pay") {
            val game = afterCombat(asps = 1, forests = 2)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            withClue("nothing happens before the draw step") { game.getLifeTotal(2) shouldBe 18 }

            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.state.activePlayerId shouldBe game.player2Id
            withClue("the step has begun, so the payment is gone") { game.offers(2).size shouldBe 0 }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 20
            game.state.delayedTriggers.size shouldBe 0
        }

        test("the damaged player alone may pay {2} before that step, without using the stack") {
            val game = afterCombat(asps = 1, forests = 2)
            withClue("the Asp's controller isn't the payer") { game.offers(1).size shouldBe 0 }

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.priorityPlayerId shouldBe game.player2Id
            val offer = game.offers(2).single()
            offer.isAffordable shouldBe true
            game.execute(offer.action).error shouldBe null
            game.state.stack.size shouldBe 0
            withClue("it may be paid only once") { game.offers(2).size shouldBe 0 }

            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
        }

        test("one mana isn't enough") {
            val game = afterCombat(asps = 1, forests = 1)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.offers(2).single().isAffordable shouldBe false
        }

        test("two hits are two debts: paying one leaves the other to land") {
            val game = afterCombat(asps = 2, forests = 2)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            val offers = game.offers(2)
            offers.size shouldBe 2
            game.execute(offers.first().action).error shouldBe null
            game.offers(2).single().isAffordable shouldBe false

            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 14
        }

        test("a blocked Asp leaves no debt") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Glass Asp")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Glass Asp" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Glass Asp"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
            game.state.delayedTriggers.size shouldBe 0
        }
    }
}
