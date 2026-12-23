package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SoldeviExcavationsScenarioTest : ScenarioTestBase() {

    init {
        test("only an untapped Island can be sacrificed, before the land enters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Island", tapped = true)
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Soldevi Excavations").build()
            val land = game.findCardsInHand(1, "Soldevi Excavations").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.isOnBattlefield("Soldevi Excavations") shouldBe false
            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.minSelections shouldBe 1
            decision.options.size shouldBe 1
            game.selectCards(decision.options).error shouldBe null
            game.isInGraveyard(1, "Island") shouldBe true
            game.isOnBattlefield("Soldevi Excavations") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
        }

        test("a failed entry consumes the land drop without triggering landfall") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Island", tapped = true)
                .withCardOnBattlefield(1, "Lotus Cobra")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Soldevi Excavations").build()
            val land = game.findCardsInHand(1, "Soldevi Excavations").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.isInGraveyard(1, "Soldevi Excavations") shouldBe true
            game.state.stack.isEmpty() shouldBe true
            val forest = game.findCardsInHand(1, "Forest").single()
            game.execute(PlayLand(game.player1Id, forest)).error.let { it != null } shouldBe true
        }
    }
}
