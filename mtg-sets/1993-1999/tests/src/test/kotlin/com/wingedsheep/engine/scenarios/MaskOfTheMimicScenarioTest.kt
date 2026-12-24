package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class MaskOfTheMimicScenarioTest : ScenarioTestBase() {
    init {
        test("The library selection offers only the named creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Mask of the Mimic")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Serra Angel")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Mask of the Mimic").single(),
                listOf(ChosenTarget.Permanent(bear)),
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.resolveStack()
            val offered = (game.getPendingDecision() as SelectCardsDecision).options
            offered.size shouldBe 1
            game.selectCards(offered).error shouldBe null
            game.resolveStack()
            game.findPermanents("Grizzly Bears").size shouldBe 2
        }
    }
}
