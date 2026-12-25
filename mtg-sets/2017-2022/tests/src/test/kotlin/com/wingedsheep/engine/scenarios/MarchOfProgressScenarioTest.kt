package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarchOfProgressScenarioTest : ScenarioTestBase() {
    init {
        test("overload copies only your artifact creatures") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "March of Progress")
                .withLandsOnBattlefield(1, "Island", 7)
                .withCardOnBattlefield(1, "Yotian Soldier")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Phyrexian Walker")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellWithOverload(1, "March of Progress").error shouldBe null
            game.resolveStack()
            game.findPermanents("Yotian Soldier").size shouldBe 2
            game.findPermanents("Ornithopter").size shouldBe 2
            game.findPermanents("Grizzly Bears").size shouldBe 1
            game.findPermanents("Phyrexian Walker").size shouldBe 1
        }
    }
}
