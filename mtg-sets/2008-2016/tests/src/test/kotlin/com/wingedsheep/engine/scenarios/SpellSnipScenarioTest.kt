package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.SpellSnip
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Spell Snip (Shards of Alara) — {2}{U} Instant.
 *
 * "Counter target spell unless its controller pays {1}. Cycling {2}"
 */
class SpellSnipScenarioTest : FunSpec({

    /** Player 1 casts Grizzly Bears (one Forest left open); player 2 Snips it and Snip resolves. */
    fun snipTheBears(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + SpellSnip)
        driver.initMirrorMatch(deck = Deck.of("Island" to 20, "Forest" to 20), startingLife = 20)
        val player1 = driver.activePlayer!!
        val player2 = driver.getOpponent(player1)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        driver.putPermanentOnBattlefield(player1, "Forest")
        val bears = driver.putCardInHand(player1, "Grizzly Bears")
        driver.giveMana(player1, Color.GREEN, 2)
        driver.castSpell(player1, bears).error shouldBe null
        val bearsOnStack = driver.getTopOfStack()!!
        driver.passPriority(player1)

        val snip = driver.putCardInHand(player2, "Spell Snip")
        driver.giveMana(player2, Color.BLUE, 3)
        driver.castSpellWithTargets(player2, snip, listOf(ChosenTarget.Spell(bearsOnStack))).error shouldBe null
        driver.bothPass()
        return driver to player1
    }

    test("declining to pay {1} lets Spell Snip counter the spell") {
        val (driver, player1) = snipTheBears()
        val question = driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        question.playerId shouldBe player1
        driver.submitYesNo(player1, false)

        driver.getGraveyardCardNames(player1) shouldContain "Grizzly Bears"
        driver.findPermanent(player1, "Grizzly Bears") shouldBe null
    }

    test("paying {1} lets the spell resolve") {
        val (driver, player1) = snipTheBears()
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(player1, true)
        val payment = driver.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
        payment.requiredCost shouldBe "{1}"
        driver.submitManaAutoPayOrDecline(player1, true)

        driver.bothPass() // Grizzly Bears resolves
        driver.findPermanent(player1, "Grizzly Bears") shouldNotBe null
    }
})
