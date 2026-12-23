package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ReparationsScenarioTest : ScenarioTestBase() {
    init {
        test("targeting the caster's own creature gives the opponent no draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mountain")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Reparations")
                .withCardInLibrary(2, "Plains")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision() shouldBe null
            game.isInHand(2, "Plains") shouldBe false
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        for (targetPlayer in listOf(true, false)) {
            test("trigger when the opponent targets you or your creature, player = $targetPlayer") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Mountain")
                    .withCardInHand(1, "Lightning Bolt")
                    .withCardOnBattlefield(2, "Reparations")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Plains")
                    .build()
                if (targetPlayer) {
                    game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                } else {
                    game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                }
                game.resolveStack()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()
                game.isInHand(2, "Plains") shouldBe true
            }
        }
    }
}
