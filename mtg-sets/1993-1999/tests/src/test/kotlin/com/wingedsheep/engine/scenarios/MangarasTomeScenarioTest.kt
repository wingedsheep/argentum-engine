package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MangarasTomeScenarioTest : ScenarioTestBase() {
    init {
        test("only the next draw takes a card from the hidden pile") {
            val board = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Island", 8)
                .withCardInHand(1, "Mangara's Tome")
                .withCardInHand(1, "Ancestral Recall")
            repeat(5) { board.withCardInLibrary(1, "Forest") }
            repeat(3) { board.withCardInLibrary(1, "Mountain") }
            val game = board.build()
            game.castSpell(1, "Mangara's Tome").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Forest")).error shouldBe null
            game.resolveStack()
            val tome = game.findPermanent("Mangara's Tome")!!
            fun pile() = game.state.getEntity(tome)!!.get<LinkedExileComponent>()!!.exiledIds
            pile().size shouldBe 5
            pile().all { game.state.getEntity(it)!!.has<FaceDownComponent>() } shouldBe true
            game.execute(ActivateAbility(
                game.player1Id,
                tome,
                cardRegistry.getCard("Mangara's Tome")!!.script.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Ancestral Recall", 1).error shouldBe null
            game.resolveStack()
            game.findCardsInHand(1, "Forest").size shouldBe 1
            game.findCardsInHand(1, "Mountain").size shouldBe 2
            pile().size shouldBe 4
        }
    }
}
