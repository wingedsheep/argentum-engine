package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class SuffocationScenarioTest : ScenarioTestBase() {
    init {
        test("an earlier red spell enables casting but the latest matching source determines the recipient") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Suffocation")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInLibrary(1, "Plains")
                .build()
            game.castSpell(1, "Suffocation").error shouldNotBe null
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.passPriority()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Suffocation").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 14
            game.getLifeTotal(2) shouldBe 16
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Plains") shouldBe true
        }
    }
}
