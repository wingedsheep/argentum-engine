package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * "Suspend X—{X}{3}{U}. X can't be 0." (Aeon Chronicler): the AI binds X on the suspend action itself,
 * one candidate per payable X, like a targetless X spell.
 */
class SuspendXAiTest : ScenarioTestBase() {

    init {
        test("a suspend X offer expands to one action per payable X, biggest first, never 0") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Aeon Chronicler")
                .withLandsOnBattlefield(1, "Island", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val offer = LegalActionEnumerator.create(cardRegistry).enumerate(game.state, game.player1Id)
                .single { it.action is SuspendCardFromHand }

            XCostSelection.expandToX(game.state, offer)
                .map { (it.action as SuspendCardFromHand).xValue } shouldBe listOf(3, 2, 1)
            (XCostSelection.bindBestX(game.state, offer).action as SuspendCardFromHand).xValue shouldBe 3
        }
    }
}
