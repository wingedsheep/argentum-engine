package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class FirestormScenarioTest : ScenarioTestBase() {
    init {
        test("X discards require exactly X targets and deal X to each") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Firestorm")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Swamp")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val victim = ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)
            val opponent = ChosenTarget.Player(game.player2Id)
            val cost = game.findCardsInHand(1, "Forest") + game.findCardsInHand(1, "Swamp")
            val cast = CastSpell(
                game.player1Id, game.findCardsInHand(1, "Firestorm").single(),
                listOf(victim, opponent), xValue = 2,
                additionalCostPayment = AdditionalCostPayment(discardedCards = cost)
            )
            game.execute(cast.copy(xValue = null, targets = listOf(victim))).error shouldNotBe null
            game.execute(cast.copy(targets = listOf(victim))).error shouldNotBe null
            game.execute(cast.copy(targets = listOf(opponent, opponent))).error shouldNotBe null
            game.execute(cast).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInGraveyard(1, "Swamp") shouldBe true
        }
    }
}
