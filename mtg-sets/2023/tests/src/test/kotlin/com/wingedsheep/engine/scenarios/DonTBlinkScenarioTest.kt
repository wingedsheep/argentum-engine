package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class DonTBlinkScenarioTest : ScenarioTestBase() {
    init {
        test("only creatures entering from exile are shuffled away") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Don't Blink")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInExile(2, "Grizzly Bears")
                .withCardInExile(2, "Sol Ring")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Don't Blink").error shouldBe null
            game.resolveStack()

            val cards = game.state.getZone(game.player2Id, Zone.EXILE)
            for (id in cards) game.state = game.zones.moveToZone(game.state, id, Zone.BATTLEFIELD).state
            game.findCardsInLibrary(2, "Grizzly Bears").size shouldBe 1
            game.isOnBattlefield("Sol Ring") shouldBe true
        }
    }
}
