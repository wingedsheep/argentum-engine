package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.matchers.shouldBe

class FracturedIdentityScenarioTest : ScenarioTestBase() {
    init {
        test("exile the permanent and give the copy to the other seat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Fractured Identity")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            val target = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Fractured Identity", target).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            val copy = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(copy) shouldBe game.player1Id
        }

        test("in a three-player game everyone but the controller gets a copy") {
            val driver = GameTestDriver()
            driver.registerCards(TestCards.all + listOf("Fractured Identity").map { cardRegistry.getCard(it)!! })
            val (me, second, third) = driver.initMultiplayer(decks = List(3) { Deck.of("Island" to 40) })
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val bears = driver.putCreatureOnBattlefield(second, "Grizzly Bears")
            val spell = driver.putCardInHand(me, "Fractured Identity")
            driver.giveMana(me, Color.WHITE, 3)
            driver.giveMana(me, Color.BLUE, 2)
            driver.castSpell(me, spell, listOf(bears)).error shouldBe null
            repeat(3) { driver.passPriority(driver.state.priorityPlayerId!!) }

            driver.getExile(second).contains(bears) shouldBe true
            listOf(me, second, third).map { driver.getCreatures(it).size } shouldBe listOf(1, 0, 1)
        }
    }
}
