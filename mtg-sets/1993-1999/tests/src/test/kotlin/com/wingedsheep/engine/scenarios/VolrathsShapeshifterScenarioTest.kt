package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class VolrathsShapeshifterScenarioTest : ScenarioTestBase() {
    init {
        test("A noncreature discarded with the retained ability restores the printed characteristics") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInGraveyard(1, "Serra Angel")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            val id = game.findPermanent("Serra Angel")!!
            game.state.projectedState.getPower(id) shouldBe 4
            game.execute(ActivateAbility(
                game.player1Id, id, cardRegistry.getCard("Volrath's Shapeshifter")!!.activatedAbilities.first().id
            )).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(game.findCardsInHand(1, "Forest"))
                game.resolveStack()
            }
            game.isInGraveyard(1, "Forest") shouldBe true
            game.findPermanent("Volrath's Shapeshifter") shouldBe id
            game.state.projectedState.getPower(id) shouldBe 0
        }

        test("Changing into a creature with an enters ability does not trigger it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Venerable Monk")
                .withLandsOnBattlefield(1, "Island", 5)
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            val id = game.findPermanent("Volrath's Shapeshifter")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Volrath's Shapeshifter")!!,
                cardRegistry.getCard("Volrath's Shapeshifter")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(game.findCardsInHand(1, "Venerable Monk"))
                game.resolveStack()
            }
            game.findPermanent("Venerable Monk") shouldBe id
            game.getLifeTotal(1) shouldBe 20
        }

        test("A destroyed Shapeshifter returns to its printed identity in the graveyard") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.findCardsInGraveyard(1, "Volrath's Shapeshifter").size shouldBe 1
            game.findCardsInGraveyard(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
