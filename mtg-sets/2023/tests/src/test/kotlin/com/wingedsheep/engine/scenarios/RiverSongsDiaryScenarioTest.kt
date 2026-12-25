package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RiverSongsDiaryScenarioTest : ScenarioTestBase() {
    init {
        test("the Diary exiles an opposing instant only after it resolves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "River Song's Diary")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.isInExile(1, "Lightning Bolt") shouldBe true
            game.isInGraveyard(1, "Lightning Bolt") shouldBe false
        }
    }
}
