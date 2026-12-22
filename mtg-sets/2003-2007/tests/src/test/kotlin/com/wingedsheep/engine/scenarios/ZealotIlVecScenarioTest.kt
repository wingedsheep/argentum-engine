package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ZealotIlVec
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Zealot il-Vec (TSP #47): "Whenever this creature attacks and isn't blocked, you may have it deal
 * 1 damage to target creature. If you do, prevent all combat damage this creature would deal this
 * turn."
 *
 * The prevention hangs on the choice, not on the 1 damage being dealt, and the ability still deals
 * its damage when the Zealot is gone by the time it resolves.
 */
class ZealotIlVecScenarioTest : FunSpec({

    val testShield = card("Test Zealot Shield") {
        manaCost = "{W}"
        typeLine = "Instant"
        oracleText = "Prevent the next 1 damage that would be dealt to target creature this turn."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.PreventNextDamage(1, t)
        }
    }

    class Board(val driver: GameTestDriver, val me: EntityId, val opponent: EntityId, val zealot: EntityId, val lions: EntityId)

    /** The Zealot attacks unblocked and its trigger, aimed at a 1/1 Lions, is on the stack. */
    fun triggerOnStack(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(ZealotIlVec, testShield))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val zealot = driver.putCreatureOnBattlefield(me, "Zealot il-Vec")
        driver.removeSummoningSickness(zealot)
        val lions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(zealot), opponent).error shouldBe null
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        // Passing into the step stops before the defender declares, so the trigger is not up yet.
        driver.declareNoBlockers(opponent).error shouldBe null

        withClue("the target is chosen on announcement, before the may-choice") {
            driver.submitTargetSelection(me, listOf(lions)).error shouldBe null
        }
        driver.state.stack.size shouldBe 1
        if (driver.state.priorityPlayerId != me) driver.passPriority(opponent)
        return Board(driver, me, opponent, zealot, lions)
    }

    test("accepting deals 1 to the creature and prevents the Zealot's combat damage") {
        val board = triggerOnStack()
        val driver = board.driver

        driver.bothPass()
        driver.submitYesNo(board.me, true).error shouldBe null
        driver.findPermanent(board.opponent, "Savannah Lions") shouldBe null

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(board.opponent) shouldBe 20
    }

    test("declining leaves the creature alone and the Zealot connects") {
        val board = triggerOnStack()
        val driver = board.driver

        driver.bothPass()
        driver.submitYesNo(board.me, false).error shouldBe null
        driver.findPermanent(board.opponent, "Savannah Lions") shouldBe board.lions

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.findPermanent(board.opponent, "Savannah Lions") shouldBe board.lions
        driver.getLifeTotal(board.opponent) shouldBe 19
    }

    test("combat damage is still prevented when the 1 damage was itself prevented") {
        val board = triggerOnStack()
        val driver = board.driver

        val shield = driver.putCardInHand(board.me, "Test Zealot Shield")
        driver.giveMana(board.me, Color.WHITE, 1)
        driver.castSpell(board.me, shield, listOf(board.lions)).error shouldBe null
        driver.bothPass()

        driver.bothPass()
        driver.submitYesNo(board.me, true).error shouldBe null
        withClue("the shield absorbed the damage") {
            driver.findPermanent(board.opponent, "Savannah Lions") shouldBe board.lions
        }

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(board.opponent) shouldBe 20
    }

    test("the damage is still dealt if the Zealot died in response") {
        val board = triggerOnStack()
        val driver = board.driver

        val bolt = driver.putCardInHand(board.me, "Lightning Bolt")
        driver.giveMana(board.me, Color.RED, 1)
        driver.castSpell(board.me, bolt, listOf(board.zealot)).error shouldBe null
        driver.bothPass()
        driver.assertInGraveyard(board.me, "Zealot il-Vec")

        driver.bothPass()
        driver.submitYesNo(board.me, true).error shouldBe null
        driver.findPermanent(board.opponent, "Savannah Lions") shouldBe null

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(board.opponent) shouldBe 20
    }
})
