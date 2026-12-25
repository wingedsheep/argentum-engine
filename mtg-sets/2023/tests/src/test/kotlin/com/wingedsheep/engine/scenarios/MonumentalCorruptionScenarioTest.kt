package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MonumentalCorruptionScenarioTest : ScenarioTestBase() {

    init {
        test("the opponent draws and loses life for only the caster’s artifacts") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Monumental Corruption")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Memnite")
                .withCardOnBattlefield(2, "Ornithopter")
                .apply { repeat(3) { withCardInLibrary(2, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Monumental Corruption", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.handSize(2) shouldBe 2
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
