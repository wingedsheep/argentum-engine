package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class BosiumStripScenarioTest : ScenarioTestBase() {
    init {
        test("casting the top spell uncovers the next and exiles each spell after resolution") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bösium Strip")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Lightning Bolt")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Bösium Strip")!!,
                cardRegistry.getCard("Bösium Strip")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            cardRegistry.getCard("Bösium Strip")!!.readsGraveyardOrder shouldBe true
            game.castSpellFromGraveyard(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
            game.castSpellFromGraveyard(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Lightning Bolt") shouldBe true
            game.castSpellFromGraveyard(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Shock") shouldBe true
        }

        test("an ineligible top card hides spells below it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bösium Strip")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Island")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Bösium Strip")!!,
                cardRegistry.getCard("Bösium Strip")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.castSpellFromGraveyard(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
        }
    }
}
