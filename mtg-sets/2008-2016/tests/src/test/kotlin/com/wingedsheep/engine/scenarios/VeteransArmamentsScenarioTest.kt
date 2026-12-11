package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.VeteransArmaments
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Veteran's Armaments (MOR #146) — Equipped creature has "Whenever this creature attacks or blocks, it
 * gets +1/+1 until end of turn for each attacking creature."
 *
 * Pins both halves of the granted "attacks or blocks" trigger and that the count is every attacking
 * creature — on a block, the opponent's attackers.
 */
class VeteransArmamentsScenarioTest : FunSpec({

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (pendingDecision == null && stackSize > 0 && guard++ < 20) {
            passPriority(state.priorityPlayerId!!)
        }
    }

    fun GameTestDriver.equip(equipment: EntityId, host: EntityId) {
        var s = state.updateEntity(equipment) { it.with(AttachedToComponent(host)) }
        s = s.updateEntity(host) { it.with(AttachmentsComponent(listOf(equipment))) }
        replaceState(s)
    }

    fun newGame(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(VeteransArmaments))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 30), startingLife = 20)
        return driver
    }

    test("equipped attacker gets +1/+1 for each attacking creature") {
        val driver = newGame()
        val p1 = driver.activePlayer!!
        val opponent = driver.getOpponent(p1)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val armaments = driver.putPermanentOnBattlefield(p1, "Veteran's Armaments")
        val courser = driver.putCreatureOnBattlefield(p1, "Centaur Courser") // 3/3
        val lions = driver.putCreatureOnBattlefield(p1, "Savannah Lions")
        listOf(courser, lions).forEach(driver::removeSummoningSickness)
        driver.equip(armaments, courser)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(p1, listOf(courser, lions), opponent).error shouldBe null
        driver.resolveStack()

        withClue("Two attackers: Courser is 3/3 + 2/+2") {
            driver.state.projectedState.getPower(courser) shouldBe 5
            driver.state.projectedState.getToughness(courser) shouldBe 5
        }
        driver.state.projectedState.getPower(lions) shouldBe 1
    }

    test("equipped blocker counts the opponent's attacking creatures") {
        val driver = newGame()
        val p1 = driver.activePlayer!!
        val opponent = driver.getOpponent(p1)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val attackers = List(3) { driver.putCreatureOnBattlefield(p1, "Savannah Lions") }
        attackers.forEach(driver::removeSummoningSickness)
        val armaments = driver.putPermanentOnBattlefield(opponent, "Veteran's Armaments")
        val blocker = driver.putCreatureOnBattlefield(opponent, "Centaur Courser") // 3/3
        driver.equip(armaments, blocker)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(p1, attackers, opponent).error shouldBe null
        driver.resolveStack()
        withClue("The blocker hasn't blocked yet, so nothing pumps it on attack") {
            driver.state.projectedState.getPower(blocker) shouldBe 3
        }

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(attackers.first()))).error shouldBe null
        driver.resolveStack()

        withClue("Three attacking Lions: Courser is 3/3 + 3/+3") {
            driver.state.projectedState.getPower(blocker) shouldBe 6
            driver.state.projectedState.getToughness(blocker) shouldBe 6
        }
    }
})
