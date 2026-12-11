package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.VengefulFirebrand
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Vengeful Firebrand (MOR) — {3}{R} Creature — Elemental Warrior, 5/2.
 *
 * - "This creature has haste as long as a Warrior card is in your graveyard."
 * - "{R}: This creature gets +1/+0 until end of turn."
 *
 * Pins the graveyard gate both ways (no Warrior → no haste; a Warrior card in *your* graveyard →
 * haste; a Warrior only in the opponent's graveyard → no haste) and the self pump.
 */
class VengefulFirebrandScenarioTest : FunSpec({

    // A non-creature Warrior card proves the condition checks the subtype on any card, not creatures only.
    val warriorCard = card("Test Warrior Kindred") {
        manaCost = "{R}"
        typeLine = "Kindred Instant — Warrior"
    }
    val shamanCard = card("Test Shaman") {
        manaCost = "{R}"
        typeLine = "Creature — Elemental Shaman"
        power = 1
        toughness = 1
    }

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(VengefulFirebrand, warriorCard, shamanCard))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        return driver
    }

    test("no Warrior card in your graveyard — no haste") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.putCardInGraveyard(me, "Test Shaman")
        val firebrand = driver.putCreatureOnBattlefield(me, "Vengeful Firebrand")

        driver.state.projectedState.hasKeyword(firebrand, Keyword.HASTE) shouldBe false
    }

    test("a Warrior card in your graveyard grants haste") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.putCardInGraveyard(me, "Test Warrior Kindred")
        val firebrand = driver.putCreatureOnBattlefield(me, "Vengeful Firebrand")

        driver.state.projectedState.hasKeyword(firebrand, Keyword.HASTE) shouldBe true
    }

    test("a Warrior card only in the opponent's graveyard does not grant haste") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.putCardInGraveyard(opponent, "Test Warrior Kindred")
        val firebrand = driver.putCreatureOnBattlefield(me, "Vengeful Firebrand")

        driver.state.projectedState.hasKeyword(firebrand, Keyword.HASTE) shouldBe false
    }

    test("{R}: this creature gets +1/+0 until end of turn") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val firebrand = driver.putCreatureOnBattlefield(me, "Vengeful Firebrand")

        driver.giveMana(me, Color.RED, 2)
        val pump = VengefulFirebrand.activatedAbilities[0].id
        repeat(2) {
            driver.submitSuccess(ActivateAbility(playerId = me, sourceId = firebrand, abilityId = pump))
            driver.bothPass()
        }

        driver.state.projectedState.getPower(firebrand) shouldBe 7
        driver.state.projectedState.getToughness(firebrand) shouldBe 2
    }
})
