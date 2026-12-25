package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FlashPhotographyScenarioTest : ScenarioTestBase() {
    init {
        test("During combat the copy spell can target your permanent but cannot target an opposing permanent") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Flash Photography")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            (game.castSpell(1, "Flash Photography", giant).error != null) shouldBe true
            game.castSpell(1, "Flash Photography", bear).error shouldBe null
            game.resolveStack()
            game.findPermanents("Grizzly Bears").size shouldBe 2
        }
    }
}
