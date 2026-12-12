package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Citanul Woodreaders (PLC #125): draws two cards on entering, only if it was kicked.
 */
class CitanulWoodreadersScenarioTest : ScenarioTestBase() {

    private fun TestGame.cast(kicked: Boolean) {
        val cardId = findCardsInHand(1, "Citanul Woodreaders").single()
        val actions = getLegalActions(1).filter { (it.action as? CastSpell)?.cardId == cardId }
        val chosen = actions.single { it.actionType == if (kicked) "CastWithKicker" else "CastSpell" }
        execute(chosen.action).error shouldBe null
        resolveStack()
    }

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Citanul Woodreaders")
        .withLandsOnBattlefield(1, "Forest", 7)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("kicked, it draws two cards") {
            val game = board()
            game.cast(kicked = true)
            game.isOnBattlefield("Citanul Woodreaders") shouldBe true
            game.handSize(1) shouldBe 2
        }

        test("unkicked, it draws nothing") {
            val game = board()
            game.cast(kicked = false)
            game.isOnBattlefield("Citanul Woodreaders") shouldBe true
            game.handSize(1) shouldBe 0
        }
    }
}
