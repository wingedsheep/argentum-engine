package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ThrillingEncoreScenarioTest : ScenarioTestBase() {

    init {
        test("returns only creatures that died this turn and takes control of opposing creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Thrilling Encore")
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Swamp", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Thrilling Encore").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player1Id
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Ornithopter") shouldBe true
        }
    }
}
