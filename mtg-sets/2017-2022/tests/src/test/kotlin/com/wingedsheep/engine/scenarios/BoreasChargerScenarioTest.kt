package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.LibrarySearchedEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BoreasChargerScenarioTest : ScenarioTestBase() {
    init {
        test("searching for two Plains puts one onto the battlefield, keeps the other and reports one search") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Boreas Charger")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(2, "Forest", 5)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .build()
            val plains = game.findCardsInLibrary(1, "Plains")
            game.castSpell(1, "Murder", game.findPermanent("Boreas Charger")!!).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            val events = game.selectCards(plains).events.toMutableList()
            if (game.getPendingDecision() is SelectCardsDecision) events += game.selectCards(plains.take(1)).events
            events += game.resolveStack().flatMap { it.events }
            events.filterIsInstance<LibrarySearchedEvent>().size shouldBe 1
            game.state.getEntity(game.findPermanent("Plains")!!)!!.has<TappedComponent>() shouldBe true
            game.isInHand(1, "Plains") shouldBe true
        }
    }
}
