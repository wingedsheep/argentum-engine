package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.BantSojourners
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Bant Sojourners (Alara Reborn #125) — {1}{G}{W}{U} Creature — Human Soldier 2/4.
 *
 * "When you cycle this card and when this creature dies, you may create a 1/1 white Soldier
 * creature token. Cycling {2}{W}"
 */
class BantSojournersScenarioTest : FunSpec({

    fun newDriver() = GameTestDriver().apply {
        registerCards(TestCards.all + BantSojourners)
        initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("cycling it offers a 1/1 white Soldier token") {
        val driver = newDriver()
        val me = driver.activePlayer!!
        val sojourners = driver.putCardInHand(me, "Bant Sojourners")
        driver.giveMana(me, Color.WHITE, 1)
        driver.giveColorlessMana(me, 2)

        driver.submit(CycleCard(playerId = me, cardId = sojourners)).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true)

        driver.getGraveyard(me) shouldContain sojourners
        driver.findPermanent(me, "Soldier Token") shouldNotBe null
    }

    test("when it dies, it offers a 1/1 white Soldier token") {
        val driver = newDriver()
        val me = driver.activePlayer!!
        val sojourners = driver.putCreatureOnBattlefield(me, "Bant Sojourners")

        val blade = driver.putCardInHand(me, "Doom Blade")
        driver.giveMana(me, Color.BLACK, 2)
        driver.castSpell(me, blade, listOf(sojourners)).outcome shouldBe Outcome.Done
        driver.bothPass() // Doom Blade resolves; the dies trigger goes on the stack
        driver.bothPass() // the trigger resolves -> may

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true)

        driver.getGraveyard(me) shouldContain sojourners
        driver.findPermanent(me, "Soldier Token") shouldNotBe null
    }
})
