package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class SkyshroudCondorScenarioTest : ScenarioTestBase() {
    init {
        test("requires another spell even when enough mana is available") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ornithopter")
                .withCardInHand(1, "Skyshroud Condor")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            game.castSpell(1, "Skyshroud Condor").error shouldNotBe null
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Skyshroud Condor").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Skyshroud Condor") shouldBe true
        }
    }
}
