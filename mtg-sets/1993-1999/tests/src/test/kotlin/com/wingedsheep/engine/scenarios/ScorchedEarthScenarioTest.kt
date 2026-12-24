package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class ScorchedEarthScenarioTest : ScenarioTestBase() {
    init {
        test("requires exactly X land discards and X distinct lands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withCardInHand(1, "Scorched Earth")
                .withCardInHand(1, "Swamp")
                .withCardInHand(1, "Plains")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()
            val targets = listOf("Forest", "Island").map { ChosenTarget.Permanent(game.findPermanent(it)!!) }
            val cost = game.findCardsInHand(1, "Swamp") + game.findCardsInHand(1, "Plains")
            val cast = CastSpell(
                game.player1Id, game.findCardsInHand(1, "Scorched Earth").single(), targets, xValue = 2,
                additionalCostPayment = AdditionalCostPayment(discardedCards = cost)
            )
            game.execute(cast.copy(targets = targets.take(1))).error shouldNotBe null
            game.execute(cast.copy(additionalCostPayment = AdditionalCostPayment(
                discardedCards = cost.take(1) + game.findCardsInHand(1, "Grizzly Bears")
            ))).error shouldNotBe null
            game.execute(cast).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Forest") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
            game.isInGraveyard(1, "Plains") shouldBe true
            game.isInGraveyard(1, "Swamp") shouldBe true
        }
    }
}
