package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WintersChillScenarioTest : ScenarioTestBase() {
    init {
        test("a frozen attacker deals combat damage but is destroyed at end of combat without payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(2, "Winter's Chill")
                .withLandsOnBattlefield(2, "Snow-Covered Island", 2)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passPriority().error shouldBe null
            game.castXSpell(2, "Winter's Chill", 1, bears).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 18
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("paying two mana lets the attacker through and paying one stops its damage") {
            for ((payTwo, life) in listOf(true to 18, false to 20)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInHand(2, "Winter's Chill")
                    .withLandsOnBattlefield(2, "Snow-Covered Island", 2)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passPriority().error shouldBe null
                game.castXSpell(2, "Winter's Chill", 1, bears).error shouldBe null
                game.resolveStack()
                game.getPendingDecision()!!.playerId shouldBe game.player1Id
                game.answerYesNo(payTwo).error shouldBe null
                if (!payTwo) game.answerYesNo(true).error shouldBe null
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay().error shouldBe null
                game.resolveStack()
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.getLifeTotal(2) shouldBe life
                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }
        }
    }
}
