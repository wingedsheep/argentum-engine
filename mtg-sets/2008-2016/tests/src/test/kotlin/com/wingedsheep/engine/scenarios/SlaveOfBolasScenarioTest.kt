package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.mechanics.layers.StateProjector
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.SlaveOfBolas
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Slave of Bolas (Alara Reborn #136) — {3}{U/R}{B} Sorcery.
 *
 * "Gain control of target creature. Untap that creature. It gains haste until end of turn.
 * Sacrifice it at the beginning of the next end step."
 *
 * The sacrifice lives on a delayed trigger that must carry the spell's target into the end step,
 * and the stolen creature goes to its owner's graveyard.
 */
class SlaveOfBolasScenarioTest : FunSpec({

    val projector = StateProjector()

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + SlaveOfBolas)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("steals and untaps the creature with haste, then sacrifices it at the next end step") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        val courser = driver.putCreatureOnBattlefield(opp, "Centaur Courser")
        driver.tapPermanent(courser)

        driver.giveMana(me, Color.BLUE, 1)
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveColorlessMana(me, 3)
        val spell = driver.putCardInHand(me, "Slave of Bolas")
        driver.castSpell(me, spell, targets = listOf(courser)).error shouldBe null
        driver.bothPass()

        val projected = projector.project(driver.state)
        projected.getController(courser) shouldBe me
        projected.hasKeyword(courser, Keyword.HASTE) shouldBe true
        driver.isTapped(courser) shouldBe false

        driver.passPriorityUntil(Step.END)
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.findPermanent(me, "Centaur Courser") shouldBe null
        driver.findPermanent(opp, "Centaur Courser") shouldBe null
        driver.getGraveyardCardNames(opp) shouldContain "Centaur Courser"
    }
})
