package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Evangelize (TSP #16) — {4}{W} Sorcery.
 * "Buyback {2}{W}{W}. Gain control of target creature of an opponent's choice they control."
 */
class EvangelizeScenarioTest : ScenarioTestBase() {

    private fun board(plains: Int): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Evangelize")
        .withLandsOnBattlefield(1, "Plains", plains)
        .withCardOnBattlefield(1, "Glory Seeker")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.evangelize(buyback: Boolean) {
        val card = findCardsInHand(1, "Evangelize").single()
        execute(
            CastSpell(player1Id, card, declaredCostSlot = if (buyback) ChoiceSlot.BOUGHT_BACK else null)
        ).error shouldBe null
        val question = state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        withClue("The opponent picks, among their own creatures") {
            question.playerId shouldBe player2Id
            question.legalTargets.getValue(0) shouldContainExactlyInAnyOrder
                listOf(findPermanent("Grizzly Bears")!!, findPermanent("Hill Giant")!!)
        }
        selectTargets(listOf(findPermanent("Grizzly Bears")!!)).error shouldBe null
        state.priorityPlayerId shouldBe player1Id
        resolveStack()
    }

    init {
        test("the opponent gives up the creature they choose for good") {
            val game = board(plains = 5)
            game.evangelize(buyback = false)

            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
            game.state.projectedState.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player2Id
            game.isInGraveyard(1, "Evangelize") shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            withClue("Still stolen on the opponent's turn") {
                game.state.activePlayerId shouldBe game.player2Id
                game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
            }
        }

        test("bought back, it returns to hand") {
            val game = board(plains = 9)
            game.evangelize(buyback = true)

            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
            game.isInHand(1, "Evangelize") shouldBe true
        }
    }
}
