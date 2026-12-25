package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CannibalizeScenarioTest : ScenarioTestBase() {
    init {
        test("Exile the chosen member of a pair and grow the survivor") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Cannibalize")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Cannibalize").single(),
                listOf(ChosenTarget.Permanent(bear), ChosenTarget.Permanent(giant))
            )).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            game.state.projectedState.getPower(bear) shouldBe 4
        }
    }
}
