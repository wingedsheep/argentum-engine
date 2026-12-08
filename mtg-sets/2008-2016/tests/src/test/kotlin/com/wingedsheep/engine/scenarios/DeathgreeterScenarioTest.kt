package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.Deathgreeter
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Deathgreeter (Shards of Alara) — {B} Creature — Human Shaman 1/1.
 *
 * "Whenever another creature dies, you may gain 1 life."
 */
class DeathgreeterScenarioTest : FunSpec({

    /** Puts Deathgreeter on your side, Bolts an opposing Grizzly Bears, and resolves up to the may. */
    fun killABear(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + Deathgreeter)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        driver.putCreatureOnBattlefield(me, "Deathgreeter")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(bears)).outcome shouldBe Outcome.Done
        driver.bothPass() // Bolt resolves; the Bears die -> trigger goes on the stack
        driver.bothPass() // the trigger resolves -> may
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        return driver to me
    }

    test("another creature dying lets you gain 1 life") {
        val (driver, me) = killABear()
        driver.submitYesNo(me, true)
        driver.getLifeTotal(me) shouldBe 21
    }

    test("declining the may gains nothing") {
        val (driver, me) = killABear()
        driver.submitYesNo(me, false)
        driver.getLifeTotal(me) shouldBe 20
    }
})
