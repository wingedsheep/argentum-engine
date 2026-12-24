package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CustodiSquireScenarioTest : ScenarioTestBase() {
    init {
        test("a tied vote returns both cards and excludes lands from the ballot") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardInHand(1, "Custodi Squire")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Pacifism")
                .withCardInGraveyard(1, "Forest")
                .build()

            game.castSpell(1, "Custodi Squire").error shouldBe null
            game.resolveStack()
            for (choice in listOf("Grizzly Bears", "Pacifism")) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                vote.options.toSet() shouldBe setOf("Grizzly Bears", "Pacifism")
                game.submitDecision(OptionChosenResponse(vote.id, vote.options.indexOf(choice))).error shouldBe null
            }

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Pacifism") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
        }

        test("two objects with the same name can be voted for separately") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardInHand(1, "Custodi Squire")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()

            game.castSpell(1, "Custodi Squire").error shouldBe null
            game.resolveStack()
            repeat(2) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                vote.options.distinct().size shouldBe 2
                game.submitDecision(OptionChosenResponse(vote.id, 0)).error shouldBe null
            }

            game.findCardsInHand(1, "Grizzly Bears").size shouldBe 1
            game.findCardsInGraveyard(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
