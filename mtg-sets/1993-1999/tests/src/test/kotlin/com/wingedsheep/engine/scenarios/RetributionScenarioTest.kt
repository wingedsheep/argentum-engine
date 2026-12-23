package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RetributionScenarioTest : ScenarioTestBase() {
    init {
        fun setup() = scenario().withPlayers()
            .withCardInHand(1, "Retribution")
            .withCardInHand(1, "Lightning Bolt")
            .withLandsOnBattlefield(1, "Mountain", 5)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardOnBattlefield(2, "Hill Giant")
            .build()

        fun TestGame.cast() {
            val creatures = listOf("Grizzly Bears", "Hill Giant").map { ChosenTarget.Permanent(findPermanent(it)!!) }
            execute(CastSpell(player1Id, findCardsInHand(1, "Retribution").single(), creatures)).error shouldBe null
        }

        test("the opponent chooses what to sacrifice and the other creature gets the counter") {
            val game = setup()
            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.cast()
            game.resolveStack()
            (game.getPendingDecision() as SelectCardsDecision).playerId shouldBe game.player2Id
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.state.projectedState.getPower(giant) shouldBe 2
            game.state.projectedState.getToughness(giant) shouldBe 2
        }

        test("if a target dies in response the only remaining legal target must be sacrificed") {
            val game = setup()
            game.cast()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
