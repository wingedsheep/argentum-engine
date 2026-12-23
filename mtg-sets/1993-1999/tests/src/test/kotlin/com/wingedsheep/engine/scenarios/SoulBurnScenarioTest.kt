package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SoulBurnScenarioTest : ScenarioTestBase() {
    init {
        test("the toughness before damage caps life gained on an all-black payment") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Soul Burn")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Soul Burn").single(),
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)), xValue = 4
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 22
        }

        test("the black pip in the base cost contributes no life when X is paid in red") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Soul Burn")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Soul Burn").single(),
                targets = listOf(ChosenTarget.Player(game.player2Id)), xValue = 3
            )).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
