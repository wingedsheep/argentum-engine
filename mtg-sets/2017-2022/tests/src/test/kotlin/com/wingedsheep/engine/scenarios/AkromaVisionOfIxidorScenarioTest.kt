package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AkromaVisionOfIxidorScenarioTest : ScenarioTestBase() {
    init {
        test("counts each applicable ability on other creatures at the start of opposing combat") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Akroma, Vision of Ixidor")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardOnBattlefield(1, "The Prismatic Piper")
                .withCardOnBattlefield(2, "Air Elemental")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val board = game.state.projectedState
            board.getPower(game.findPermanent("Serra Angel")!!) shouldBe 6
            board.getPower(game.findPermanent("The Prismatic Piper")!!) shouldBe 4
            board.getPower(game.findPermanent("Akroma, Vision of Ixidor")!!) shouldBe 6
            board.getPower(game.findPermanent("Air Elemental")!!) shouldBe 4
        }

        test("qualified hexproof and protection each count once for the combat bonus") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Akroma, Vision of Ixidor")
                .withCardOnBattlefield(1, "Knight of Grace")
                .withCardOnBattlefield(1, "Mirran Crusader")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val board = game.state.projectedState
            val knight = game.findPermanent("Knight of Grace")!!
            board.hasKeyword(knight, "HEXPROOF_FROM_BLACK") shouldBe true
            board.hasKeyword(knight, Keyword.HEXPROOF) shouldBe false
            board.getPower(knight) shouldBe 4 // First strike and hexproof from black.
            board.getPower(game.findPermanent("Mirran Crusader")!!) shouldBe 4 // Double strike and two protections.
        }
    }
}
