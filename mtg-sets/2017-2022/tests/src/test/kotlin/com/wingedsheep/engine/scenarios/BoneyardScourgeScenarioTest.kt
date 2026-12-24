package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BoneyardScourgeScenarioTest : ScenarioTestBase() {
    init {
        test("another Dragon dying lets it come back for {1}{B}") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Boneyard Scourge")
                .withCardOnBattlefield(1, "Shivan Dragon")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .build()
            game.castSpell(1, "Murder", game.findPermanent("Shivan Dragon")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Boneyard Scourge") shouldBe true
        }

        test("dying together with the other Dragon doesn't trigger it, as it wasn't in the graveyard yet") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Boneyard Scourge")
                .withCardOnBattlefield(1, "Shivan Dragon")
                .withCardInHand(1, "Damnation")
                .withLandsOnBattlefield(1, "Swamp", 8)
                .build()
            game.castSpell(1, "Damnation").error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Boneyard Scourge") shouldBe true
        }
    }
}
