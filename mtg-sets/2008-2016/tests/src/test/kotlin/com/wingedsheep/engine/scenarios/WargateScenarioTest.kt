package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.Wargate
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Wargate (Alara Reborn #129) — {X}{G}{W}{U} Sorcery.
 *
 * "Search your library for a permanent card with mana value X or less, put it onto the
 * battlefield, then shuffle."
 */
class WargateScenarioTest : FunSpec({

    test("X=2 offers only permanents with mana value 2 or less and puts the choice onto the battlefield") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + Wargate)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        val bears = driver.putCardOnTopOfLibrary(me, "Grizzly Bears")
        val courser = driver.putCardOnTopOfLibrary(me, "Centaur Courser")
        val bolt = driver.putCardOnTopOfLibrary(me, "Lightning Bolt")

        val wargate = driver.putCardInHand(me, "Wargate")
        driver.giveMana(me, Color.GREEN, 1)
        driver.giveMana(me, Color.WHITE, 1)
        driver.giveMana(me, Color.BLUE, 1)
        driver.giveColorlessMana(me, 2)
        driver.castXSpell(me, wargate, xValue = 2).error shouldBe null
        driver.bothPass()

        val decision = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options shouldContain bears
        decision.options shouldNotContain courser
        decision.options shouldNotContain bolt
        driver.submitCardSelection(me, listOf(bears))
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.findPermanent(me, "Grizzly Bears") shouldNotBe null
    }
})
