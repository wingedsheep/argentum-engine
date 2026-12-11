package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.usg.cards.ChimericStaff
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Chimeric Staff (USG #288) — Artifact.
 *
 * "{X}: This artifact becomes an X/X Construct artifact creature until end of turn."
 *
 * Pins the X-sized animation, its end-of-turn expiry, and that X = 0 makes a 0/0 that dies.
 */
class ChimericStaffScenarioTest : FunSpec({
    fun createDriver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all)
        it.registerCard(ChimericStaff)
        it.initMirrorMatch(deck = Deck.of("Forest" to 40))
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    val animateId = ChimericStaff.activatedAbilities[0].id

    test("X = 3 makes it a 3/3 Construct artifact creature until end of turn") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val opponent = driver.getOpponent(player)
        val staff = driver.putPermanentOnBattlefield(player, "Chimeric Staff")

        driver.giveColorlessMana(player, 3)
        driver.submitSuccess(ActivateAbility(player, staff, animateId, xValue = 3))
        driver.bothPass()

        val projected = driver.state.projectedState
        projected.hasType(staff, "ARTIFACT") shouldBe true
        projected.hasType(staff, "CREATURE") shouldBe true
        projected.hasSubtype(staff, "Construct") shouldBe true
        projected.getPower(staff) shouldBe 3
        projected.getToughness(staff) shouldBe 3

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        driver.state.projectedState.hasType(staff, "CREATURE") shouldBe false
        driver.state.projectedState.hasType(staff, "ARTIFACT") shouldBe true
    }

    test("X = 0 makes it a 0/0 that is put into the graveyard") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val staff = driver.putPermanentOnBattlefield(player, "Chimeric Staff")

        driver.submitSuccess(ActivateAbility(player, staff, animateId, xValue = 0))
        driver.bothPass()

        driver.getGraveyardCardNames(player) shouldContain "Chimeric Staff"
    }
})
