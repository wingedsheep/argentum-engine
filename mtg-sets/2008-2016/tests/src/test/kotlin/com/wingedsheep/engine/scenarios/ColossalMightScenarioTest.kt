package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.ColossalMight
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Colossal Might (Alara Reborn #51) — {R}{G} Instant.
 *
 * "Target creature gets +4/+2 and gains trample until end of turn."
 */
class ColossalMightScenarioTest : FunSpec({

    test("target creature gets +4/+2 and trample") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + ColossalMight)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val might = driver.putCardInHand(me, "Colossal Might")
        driver.giveMana(me, Color.RED, 1)
        driver.giveMana(me, Color.GREEN, 1)
        driver.castSpell(me, might, listOf(bears)).outcome shouldBe Outcome.Done
        driver.bothPass()

        val projected = driver.state.projectedState
        projected.getPower(bears) shouldBe 6
        projected.getToughness(bears) shouldBe 4
        projected.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
    }
})
