package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BlastFurnaceHellkiteScenarioTest : ScenarioTestBase() {
    init {
        test("a noncreature artifact pays the difference during combat") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Blast-Furnace Hellkite")
                .withCardOnBattlefield(1, "Gilded Lotus")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpellWithEmerge(1, "Blast-Furnace Hellkite", "Gilded Lotus").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Gilded Lotus") shouldBe true
            game.isOnBattlefield("Blast-Furnace Hellkite") shouldBe true
        }
    }
}
