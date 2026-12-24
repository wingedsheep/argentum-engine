package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MagusOfTheWillScenarioTest : ScenarioTestBase() {
    init {
        test("the player grant survives exiling the Magus and exiles cards destined for the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magus of the Will")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Llanowar Elves")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Magus of the Will")!!,
                cardRegistry.getCard("Magus of the Will")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            val land = game.findCardsInGraveyard(1, "Forest").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.castSpellFromGraveyard(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            val elves = game.findPermanent("Llanowar Elves")!!
            game.castSpell(1, "Lightning Bolt", elves).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id).contains(elves) shouldBe true
            game.isInGraveyard(1, "Lightning Bolt") shouldBe false
        }
    }
}
