package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class HauntingMiseryScenarioTest : ScenarioTestBase() {
    init {
        test("damage counts creature cards already exiled during casting") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(1, "Haunting Misery")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            val cards = game.state.getGraveyard(game.player1Id)
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Haunting Misery").single(),
                listOf(ChosenTarget.Player(game.player2Id)),
                additionalCostPayment = AdditionalCostPayment(exiledCards = cards)
            )).error shouldBe null
            game.isInExile(1, "Hill Giant") shouldBe true
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
