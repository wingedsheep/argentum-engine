package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TariffScenarioTest : ScenarioTestBase() {
    init {
        test("each player chooses a most expensive creature, and colored mana can save one") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tariff")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardOnBattlefield(2, "Runeclaw Bear")
                .withLandsOnBattlefield(2, "Forest", 2)
                .build()
            game.castSpell(1, "Tariff").error shouldBe null
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player2Id
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) {
                game.submitManaSourcesAutoPay().error shouldBe null
            }
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Runeclaw Bear") shouldBe true
        }

        test("a printed zero mana cost can be paid with no mana available") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tariff")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Ornithopter")
                .build()
            game.castSpell(1, "Tariff").error shouldBe null
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Ornithopter") shouldBe true
        }

        test("a token with no mana cost cannot be kept by paying zero") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sprout")
                .withCardInHand(1, "Tariff")
                .withCardOnBattlefield(1, "Forest")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            val before = game.state.getBattlefield()
            game.castSpell(1, "Sprout").error shouldBe null
            game.resolveStack()
            val token = (game.state.getBattlefield() - before.toSet()).single()
            game.castSpell(1, "Tariff").error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            (token in game.state.getBattlefield()) shouldBe false
        }

        test("a tie lets the player choose before checking whether payment is affordable") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tariff")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Runeclaw Bear")
                .withLandsOnBattlefield(2, "Island", 2)
                .build()
            game.castSpell(1, "Tariff").error shouldBe null
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player2Id
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Runeclaw Bear") shouldBe true
        }

        test("a face-down creature has no mana cost to pay") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tariff")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 2)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) { it.with(FaceDownComponent) }
            game.castSpell(1, "Tariff").error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            (bears in game.state.getBattlefield()) shouldBe false
        }
    }
}
