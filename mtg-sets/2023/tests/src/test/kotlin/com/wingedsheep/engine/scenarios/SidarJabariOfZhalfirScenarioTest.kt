package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SidarJabariOfZhalfirScenarioTest : ScenarioTestBase() {

    init {
        test("one attack with two Knights triggers eminence in the command zone once") {
            val game = scenario().withPlayers()
                .withCardInCommandZone(1, "Sidar Jabari of Zhalfir")
                .withCardOnBattlefield(1, "White Knight")
                .withCardOnBattlefield(1, "Black Knight")
                .apply { repeat(3) { withCardInLibrary(1, "Swamp") } }
                .withCardInHand(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("White Knight" to 2, "Black Knight" to 2)).error shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.selectCards(listOf(game.findCardsInHand(1, "Forest").single())).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.handSize(1) shouldBe 1
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
