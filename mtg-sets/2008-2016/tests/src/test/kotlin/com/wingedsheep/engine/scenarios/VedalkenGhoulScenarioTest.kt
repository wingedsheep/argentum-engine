package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.VedalkenGhoul
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Vedalken Ghoul (Alara Reborn #32) — {U}{B} Creature — Vedalken Zombie 1/1.
 *
 * "Whenever this creature becomes blocked, defending player loses 4 life."
 */
class VedalkenGhoulScenarioTest : FunSpec({

    fun attackWithGhoul(block: Boolean): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + VedalkenGhoul)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        val ghoul = driver.putCreatureOnBattlefield(attacker, "Vedalken Ghoul")
        driver.removeSummoningSickness(ghoul)
        val blocker = driver.putCreatureOnBattlefield(defender, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(attacker, listOf(ghoul), defender)
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        if (block) driver.declareBlockers(defender, mapOf(blocker to listOf(ghoul)))
        else driver.declareNoBlockers(defender)
        driver.passPriorityUntil(Step.END_COMBAT)
        return driver to defender
    }

    test("defending player loses 4 life when it becomes blocked") {
        val (driver, defender) = attackWithGhoul(block = true)
        driver.getLifeTotal(defender) shouldBe 16
    }

    test("unblocked it just deals its 1 combat damage") {
        val (driver, defender) = attackWithGhoul(block = false)
        driver.getLifeTotal(defender) shouldBe 19
    }
})
