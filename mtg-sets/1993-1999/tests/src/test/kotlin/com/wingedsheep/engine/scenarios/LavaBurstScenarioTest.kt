package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class LavaBurstScenarioTest : ScenarioTestBase() {
    init {
        test("a prevention shield on the creature cannot stop Lava Burst") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Plains")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lava Burst")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Healing Salve")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Healing Salve").single(),
                listOf(ChosenTarget.Permanent(bears)), chosenModes = listOf(1)
            )).error shouldBe null
            game.resolveStack()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Lava Burst").single(),
                listOf(ChosenTarget.Permanent(bears)), xValue = 2
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
