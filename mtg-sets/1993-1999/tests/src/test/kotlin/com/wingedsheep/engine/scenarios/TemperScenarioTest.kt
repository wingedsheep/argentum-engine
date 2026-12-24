package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TemperScenarioTest : ScenarioTestBase() {
    init {
        test("Only prevented damage becomes counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Temper")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Temper").single(),
                listOf(ChosenTarget.Permanent(bear)), xValue = 4
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 5
        }
    }
}
