package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BalduvianHydraScenarioTest : ScenarioTestBase() {
    init {
        test("removing a power counter prevents one point of damage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Balduvian Hydra")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withCardInHand(1, "Flare")
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Balduvian Hydra").single(), xValue = 2
            )).error shouldBe null
            game.resolveStack()
            val hydra = game.findPermanent("Balduvian Hydra")!!
            game.state.projectedState.getPower(hydra) shouldBe 2
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Balduvian Hydra")!!,
                cardRegistry.getCard("Balduvian Hydra")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Flare", hydra).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Balduvian Hydra") shouldBe true
            game.state.projectedState.getPower(hydra) shouldBe 1
        }
    }
}
