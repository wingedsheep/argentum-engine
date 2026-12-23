package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class RenewalScenarioTest : ScenarioTestBase() {
    init {
        test("sacrifice is paid up front, then search and draw on the following upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Renewal")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardOnBattlefield(1, "Island")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            val island = game.findPermanent("Island")!!
            game.execute(CastSpell(
                game.player1Id, game.state.getHand(game.player1Id).single(),
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(island))
            )).error shouldBe null
            game.isInGraveyard(1, "Island") shouldBe true
            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Plains")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Plains") shouldBe true
            game.isInHand(1, "Grizzly Bears") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
