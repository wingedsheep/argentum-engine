package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EverybodyLivesScenarioTest : ScenarioTestBase() {
    init {
        test("both players and all creatures are protected through the turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Everybody Lives!")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Everybody Lives!").error shouldBe null
            game.resolveStack()

            for (id in listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Hill Giant")!!)) {
                game.state.projectedState.hasKeyword(id, Keyword.HEXPROOF) shouldBe true
                game.state.projectedState.hasKeyword(id, Keyword.INDESTRUCTIBLE) shouldBe true
            }
            game.state.isLifeLossLocked(game.player1Id) shouldBe true
            game.state.isLifeLossLocked(game.player2Id) shouldBe true
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.isLifeLossLocked(game.player2Id) shouldBe false
        }
    }
}
