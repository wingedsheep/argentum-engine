package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class LoreseekersStoneScenarioTest : ScenarioTestBase() {
    init {
        test("the surcharge counts cards at activation and never asks for X") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Loreseeker's Stone")
                .withCardInHand(1, "Island")
                .withCardInHand(1, "Mountain")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Loreseeker's Stone")!!,
                cardRegistry.getCard("Loreseeker's Stone")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.getPendingDecision() shouldBe null
            game.state.getHand(game.player1Id).size shouldBe 5
            game.findAllPermanents("Forest").count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 5
        }

        test("insufficient mana for the surcharge prevents activation") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Loreseeker's Stone")
                .withCardInHand(1, "Island")
                .withCardInHand(1, "Mountain")
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Loreseeker's Stone")!!,
                cardRegistry.getCard("Loreseeker's Stone")!!.activatedAbilities[0].id
            )).error shouldNotBe null
        }
    }
}
