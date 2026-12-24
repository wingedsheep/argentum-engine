package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.matchers.shouldBe

class AlmsCollectorScenarioTest : ScenarioTestBase() {
    init {
        test("a single draw instruction for two cards becomes one draw each") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Alms Collector")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 1
            game.state.activeReplacementChain shouldBe null
        }

        test("a single draw remains with the drawing player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Alms Collector")
                .withCardInHand(1, "Reach Through Mists")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Reach Through Mists").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 0
        }

        test("a third player neither draws nor loses a draw") {
            val driver = GameTestDriver()
            driver.registerCards(TestCards.all + listOf("Alms Collector", "Divination").map { cardRegistry.getCard(it)!! })
            val (me, second, third) = driver.initMultiplayer(decks = List(3) { Deck.of("Island" to 40) })
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            driver.putCreatureOnBattlefield(second, "Alms Collector")
            val spell = driver.putCardInHand(me, "Divination")
            val before = listOf(me, second, third).map { driver.getHandSize(it) }
            driver.giveMana(me, Color.BLUE, 3)
            driver.castSpell(me, spell).error shouldBe null
            repeat(3) { driver.passPriority(driver.state.priorityPlayerId!!) }

            // Divination left my hand and gave me one card.
            listOf(me, second, third).map { driver.getHandSize(it) } shouldBe listOf(before[0], before[1] + 1, before[2])
        }
    }
}
