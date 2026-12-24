package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DiabolicServitudeScenarioTest : ScenarioTestBase() {
    init {
        test("death of the returned creature exiles it and recovers the enchantment") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Diabolic Servitude")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Diabolic Servitude").error shouldBe null
            game.resolveStack()

            game.selectTargets(game.findCardsInGraveyard(1, "Serra Angel")).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Murder", game.findPermanent("Serra Angel")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Serra Angel") shouldBe true
            game.findCardsInHand(1, "Diabolic Servitude").size shouldBe 1
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("the creature dying together with the enchantment is still exiled") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Diabolic Servitude")
                .withCardInHand(1, "Planar Cleansing")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardInGraveyard(1, "Serra Angel")
                .build()
            game.castSpell(1, "Diabolic Servitude").error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(game.findCardsInGraveyard(1, "Serra Angel")).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Serra Angel") shouldBe true
            game.castSpell(1, "Planar Cleansing").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.keepLibraryOrder()
            game.resolveStack()
            game.isInExile(1, "Serra Angel") shouldBe true
            // Only the creature is the object whose move triggered the ability (CR 400.7e): the
            // enchantment is a new object in the graveyard, which the return can't find.
            game.isInGraveyard(1, "Diabolic Servitude") shouldBe true
        }

        test("the enchantment leaving takes the creature with it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Diabolic Servitude")
                .withCardInHand(1, "Naturalize")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Serra Angel")
                .build()
            game.castSpell(1, "Diabolic Servitude").error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(game.findCardsInGraveyard(1, "Serra Angel")).error shouldBe null
                game.resolveStack()
            }
            game.castSpell(1, "Naturalize", game.findPermanent("Diabolic Servitude")).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Serra Angel") shouldBe true
            game.isInGraveyard(1, "Diabolic Servitude") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
