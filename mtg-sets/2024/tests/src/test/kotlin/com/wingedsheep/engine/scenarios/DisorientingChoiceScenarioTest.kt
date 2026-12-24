package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DisorientingChoiceScenarioTest : ScenarioTestBase() {
    init {
        test("a declined exile lets the caster search for a tapped land") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Disorienting Choice")
                .withCardOnBattlefield(2, "Ornithopter")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            val island = game.findCardsInLibrary(1, "Island").single()
            game.castSpell(1, "Disorienting Choice", game.findPermanent("Ornithopter")).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(island)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ornithopter") shouldBe true
            game.state.getEntity(island)!!.has<TappedComponent>() shouldBe true
        }
    }
}
