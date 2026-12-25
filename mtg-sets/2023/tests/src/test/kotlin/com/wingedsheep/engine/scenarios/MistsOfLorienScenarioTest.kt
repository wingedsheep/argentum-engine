package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MistsOfLorienScenarioTest : ScenarioTestBase() {

    init {
        test("only nonlands sharing the mana value are bounced") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Mists of Lórien")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Mists of Lórien", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Walking Corpse") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
