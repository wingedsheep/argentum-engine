package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KharnTheBetrayerScenarioTest : ScenarioTestBase() {
    init {
        test("preventing lethal damage gives the opponent control and the former controller draws two") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Khârn the Betrayer")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val kharn = game.findPermanent("Khârn the Betrayer")!!
            game.castSpell(1, "Lightning Bolt", kharn).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(kharn) shouldBe game.player2Id
            game.state.getHand(game.player1Id).size shouldBe 2
        }
    }
}
