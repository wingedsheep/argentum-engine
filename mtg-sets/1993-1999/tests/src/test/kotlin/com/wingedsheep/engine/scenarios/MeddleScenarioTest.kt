package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MeddleScenarioTest : ScenarioTestBase() {
    init {
        test("an any-target burn spell can only move from one creature to another") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(1, "Mountain")
                .withCardOnBattlefield(1, "Gray Ogre")
                .withCardInHand(2, "Meddle")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val ogre = game.findPermanent("Gray Ogre")!!
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(2, "Meddle", "Lightning Bolt").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as SelectCardsDecision).options shouldBe listOf(ogre)
            game.selectCards(listOf(ogre))
            game.resolveStack()
            game.findPermanent("Grizzly Bears") shouldBe bears
            game.isInGraveyard(1, "Gray Ogre") shouldBe true
        }
    }
}
