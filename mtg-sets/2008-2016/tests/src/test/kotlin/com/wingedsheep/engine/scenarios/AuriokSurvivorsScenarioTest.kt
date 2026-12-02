package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mrd.cards.Bonesplitter
import com.wingedsheep.mtg.sets.definitions.nph.cards.AuriokSurvivors
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Auriok Survivors — "When this creature enters, you may return target Equipment card from your
 * graveyard to the battlefield. If you do, you may attach it to this creature."
 *
 * Two nested optional choices: the return, then (only if it happened) the attach, which reads the
 * same target slot after the card has moved zones.
 */
class AuriokSurvivorsScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + AuriokSurvivors + Bonesplitter)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun castSurvivors(driver: GameTestDriver): Pair<EntityId, EntityId> {
        val you = driver.activePlayer!!
        val sword = driver.putCardInGraveyard(you, "Bonesplitter")
        val survivors = driver.putCardInHand(you, "Auriok Survivors")
        driver.giveMana(you, Color.WHITE, 1)
        driver.giveColorlessMana(you, 5)
        driver.castSpell(you, survivors)
        driver.bothPass() // resolve the creature; its ETB trigger asks for a target
        driver.submitTargetSelection(you, listOf(sword))
        driver.bothPass() // resolve the ETB trigger
        return survivors to sword
    }

    test("returns the Equipment and attaches it to Auriok Survivors") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (survivors, sword) = castSurvivors(driver)

        driver.submitYesNo(you, true) // return it
        driver.submitYesNo(you, true) // attach it

        driver.state.getBattlefield(you).contains(sword) shouldBe true
        driver.state.getEntity(sword)?.get<AttachedToComponent>()?.targetId shouldBe survivors
    }

    test("may return the Equipment without attaching it") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (_, sword) = castSurvivors(driver)

        driver.submitYesNo(you, true) // return it
        driver.submitYesNo(you, false) // leave it unattached

        driver.state.getBattlefield(you).contains(sword) shouldBe true
        driver.state.getEntity(sword)?.get<AttachedToComponent>() shouldBe null
    }

    test("declining the return leaves the Equipment in the graveyard") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (_, sword) = castSurvivors(driver)

        driver.submitYesNo(you, false)

        driver.state.getBattlefield(you).contains(sword) shouldBe false
        driver.state.getGraveyard(you).contains(sword) shouldBe true
        driver.pendingDecision shouldBe null
    }

    test("if Auriok Survivors left the battlefield, the Equipment still returns unattached") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val sword = driver.putCardInGraveyard(you, "Bonesplitter")
        val survivors = driver.putCardInHand(you, "Auriok Survivors")
        driver.giveMana(you, Color.WHITE, 1)
        driver.giveColorlessMana(you, 5)
        driver.castSpell(you, survivors)
        driver.bothPass() // resolve the creature; its ETB trigger asks for a target
        driver.submitTargetSelection(you, listOf(sword))

        // Survivors is removed while its trigger waits on the stack.
        driver.moveToGraveyard(survivors)
        driver.state.getBattlefield(you).contains(survivors) shouldBe false

        driver.bothPass() // resolve the ETB trigger
        driver.submitYesNo(you, true) // return it
        if (driver.pendingDecision != null) driver.submitYesNo(you, true) // try to attach it

        driver.state.getBattlefield(you).contains(sword) shouldBe true
        driver.state.getEntity(sword)?.get<AttachedToComponent>() shouldBe null
        driver.pendingDecision shouldBe null
    }
})
