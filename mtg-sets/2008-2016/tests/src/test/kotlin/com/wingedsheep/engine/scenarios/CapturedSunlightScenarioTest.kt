package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.CapturedSunlight
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Captured Sunlight (Alara Reborn #66) — {2}{G}{W} Sorcery.
 *
 * "Cascade. You gain 4 life."
 */
class CapturedSunlightScenarioTest : FunSpec({

    test("it cascades into a cheaper spell, then you gain 4 life") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + CapturedSunlight)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        // Cascade walks from the top: a land, then Grizzly Bears (MV 2 < 4) as the hit.
        driver.putCardOnTopOfLibrary(me, "Grizzly Bears")
        driver.putCardOnTopOfLibrary(me, "Forest")

        val sunlight = driver.putCardInHand(me, "Captured Sunlight")
        driver.giveMana(me, Color.GREEN, 1)
        driver.giveMana(me, Color.WHITE, 1)
        driver.giveColorlessMana(me, 2)
        driver.castSpell(me, sunlight).outcome shouldBe Outcome.Done
        driver.bothPass() // cascade trigger resolves -> finds Grizzly Bears -> may-cast pause

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true)
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.findPermanent(me, "Grizzly Bears") shouldNotBe null
        driver.getLifeTotal(me) shouldBe 24
    }
})
