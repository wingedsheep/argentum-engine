package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NissaLeylineTamerScenarioTest : ScenarioTestBase() {

    init {
        test("the first land draws then finds a creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nissa, Leyline Tamer")
                .withCardInHand(1, "Plains")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val plains = game.findCardsInHand(1, "Plains").single()
            game.execute(PlayLand(game.player1Id, plains)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
