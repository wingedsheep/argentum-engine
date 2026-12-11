package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.BoldwyrHeavyweights
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Boldwyr Heavyweights (MOR #85) — "When this creature enters, each opponent may search their
 * library for a creature card and put it onto the battlefield."
 *
 * Pins that the *opponent* decides, searches their *own* library, and gets the creature under
 * their control; and that declining leaves their library untouched.
 */
class BoldwyrHeavyweightsScenarioTest : FunSpec({

    fun newGame(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(BoldwyrHeavyweights))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 30, "Grizzly Bears" to 10), startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.bears(player: EntityId): Int =
        getPermanents(player).count { getCardName(it) == "Grizzly Bears" }

    fun GameTestDriver.castHeavyweights(caster: EntityId) {
        val giant = putCardInHand(caster, "Boldwyr Heavyweights")
        giveMana(caster, Color.RED, 4)
        castSpell(caster, giant)
        var guard = 0
        while (pendingDecision == null && guard++ < 10) {
            passPriority(state.priorityPlayerId!!)
        }
    }

    test("the opponent accepts and puts a creature from their own library onto their battlefield") {
        val driver = newGame()
        val caster = driver.player1
        val opponent = driver.player2
        val casterLibrary = driver.state.getLibrary(caster).size
        val opponentLibrary = driver.state.getLibrary(opponent).size
        driver.castHeavyweights(caster)

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe opponent
        driver.submitYesNo(opponent, true)

        val search = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        search.playerId shouldBe opponent
        driver.submitCardSelection(opponent, listOf(search.options.first()))

        withClue("The opponent got the creature; the caster's library and board are untouched") {
            driver.bears(opponent) shouldBe 1
            driver.state.getLibrary(opponent).size shouldBe opponentLibrary - 1
            driver.bears(caster) shouldBe 0
            driver.state.getLibrary(caster).size shouldBe casterLibrary
            driver.pendingDecision shouldBe null
        }
    }

    test("the opponent declines: no search, no creature") {
        val driver = newGame()
        val opponent = driver.player2
        val opponentLibrary = driver.state.getLibrary(opponent).size
        driver.castHeavyweights(driver.player1)

        driver.submitYesNo(opponent, false)

        withClue("Nothing entered and the opponent's library is unchanged") {
            driver.pendingDecision shouldBe null
            driver.bears(opponent) shouldBe 0
            driver.state.getLibrary(opponent).size shouldBe opponentLibrary
        }
    }
})
