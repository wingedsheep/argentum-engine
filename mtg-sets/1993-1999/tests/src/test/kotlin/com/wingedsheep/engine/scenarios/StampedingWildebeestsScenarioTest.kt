package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Scenario tests for Stampeding Wildebeests (VIS #121).
 *
 * "At the beginning of your upkeep, return a green creature you control to its owner's hand."
 *
 * The return is chosen on resolution among *green* creatures you control — the Wildebeests
 * included, a non-green creature never — and only your own upkeep fires it.
 */
class StampedingWildebeestsScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        return driver
    }

    test("your upkeep returns the green creature you choose, never a non-green one") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val wildebeests = driver.putCreatureOnBattlefield(me, "Stampeding Wildebeests")
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val giant = driver.putCreatureOnBattlefield(me, "Hill Giant")
        driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        withClue("the opponent's upkeep does not fire it") {
            driver.passPriorityUntil(Step.UPKEEP, activePlayer = opponent)
            driver.stackSize shouldBe 0
        }

        driver.passPriorityUntil(Step.UPKEEP, activePlayer = me)
        driver.stackSize shouldBe 1
        driver.bothPass()

        val decision = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("only your green creatures are offered, the Wildebeests included") {
            decision.options.toSet() shouldBe setOf(wildebeests, bears)
        }
        driver.submitCardSelection(me, listOf(bears)).error shouldBe null
        driver.state.stack.isEmpty() shouldBe true

        driver.getHand(me).map { driver.getCardName(it) } shouldContain "Grizzly Bears"
        val myBattlefield = driver.state.getBattlefield(me)
        myBattlefield shouldContain wildebeests
        myBattlefield shouldContain giant
        myBattlefield.map { driver.getCardName(it) } shouldNotContain "Grizzly Bears"
    }
})
