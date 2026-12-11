package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Elvish Berserker (EXO #110).
 *
 * {G} Creature — Elf Berserker 1/1
 * "Whenever this creature becomes blocked, it gets +1/+1 until end of turn for each creature
 * blocking it."
 *
 * The bonus counts every blocker (not rampage's "beyond the first"), and nothing happens when it
 * goes unblocked.
 */
class ElvishBerserkerScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        return driver
    }

    test("double-blocked, it gets +2/+2") {
        val driver = createDriver()
        val attacker = driver.player1
        val defender = driver.player2
        val berserker = driver.putCreatureOnBattlefield(attacker, "Elvish Berserker")
        driver.removeSummoningSickness(berserker)
        val bears = driver.putCreatureOnBattlefield(defender, "Grizzly Bears")
        val giant = driver.putCreatureOnBattlefield(defender, "Hill Giant")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(attacker, listOf(berserker), defender)
        driver.bothPass()
        driver.declareBlockers(defender, mapOf(bears to listOf(berserker), giant to listOf(berserker)))

        driver.stackSize shouldBe 1
        driver.bothPass()

        driver.state.projectedState.getPower(berserker) shouldBe 3
        driver.state.projectedState.getToughness(berserker) shouldBe 3
    }

    test("single-blocked, it gets +1/+1") {
        val driver = createDriver()
        val attacker = driver.player1
        val defender = driver.player2
        val berserker = driver.putCreatureOnBattlefield(attacker, "Elvish Berserker")
        driver.removeSummoningSickness(berserker)
        val bears = driver.putCreatureOnBattlefield(defender, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(attacker, listOf(berserker), defender)
        driver.bothPass()
        driver.declareBlockers(defender, mapOf(bears to listOf(berserker)))

        driver.stackSize shouldBe 1
        driver.bothPass()

        driver.state.projectedState.getPower(berserker) shouldBe 2
        driver.state.projectedState.getToughness(berserker) shouldBe 2
    }

    test("unblocked, it triggers nothing") {
        val driver = createDriver()
        val attacker = driver.player1
        val defender = driver.player2
        val berserker = driver.putCreatureOnBattlefield(attacker, "Elvish Berserker")
        driver.removeSummoningSickness(berserker)
        driver.putCreatureOnBattlefield(defender, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(attacker, listOf(berserker), defender)
        driver.bothPass()
        driver.declareBlockers(defender, emptyMap())

        driver.stackSize shouldBe 0
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(defender) shouldBe 19
    }
})
