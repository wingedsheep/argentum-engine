package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.TectonicFiend
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Tectonic Fiend (TSP #181) — "Echo {4}{R}{R}. This creature attacks each combat if able."
 *
 * Echo itself is proved in `EchoTest`; this pins the card's wiring: the attack requirement, and
 * the echo owed at the next upkeep (paid keeps it, declined sacrifices it).
 */
class TectonicFiendScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(TectonicFiend))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /**
     * Cast the Fiend from [player]'s hand — still summoning sick, so it has no attack to make
     * this turn — then advance to [player]'s next upkeep, with the echo trigger on the stack.
     */
    fun GameTestDriver.fiendBeforeNextUpkeepOf(player: EntityId): EntityId {
        val fiend = putCardInHand(player, "Tectonic Fiend")
        giveMana(player, Color.RED, 6)
        castSpell(player, fiend)
        bothPass()
        (fiend in state.getBattlefield()) shouldBe true
        passPriorityUntil(Step.PRECOMBAT_MAIN, getOpponent(player))
        passPriorityUntil(Step.UPKEEP, player)
        return fiend
    }

    test("it attacks each combat if able") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val fiend = d.putCreatureOnBattlefield(me, "Tectonic Fiend")
        d.removeSummoningSickness(fiend)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        withClue("declaring no attackers is illegal") {
            d.declareAttackers(me, emptyMap()).error shouldNotBe null
        }
        d.declareAttackers(me, listOf(fiend), defendingPlayer = opp).error shouldBe null
    }

    test("the echo is owed at the next upkeep; paying keeps it") {
        val d = driver()
        val me = d.activePlayer!!
        val fiend = d.fiendBeforeNextUpkeepOf(me)
        d.stackSize shouldBe 1
        d.giveMana(me, Color.RED, 6)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
        d.submitYesNo(me, true)
        (fiend in d.state.getBattlefield()) shouldBe true
    }

    test("declining the echo sacrifices it") {
        val d = driver()
        val me = d.activePlayer!!
        val fiend = d.fiendBeforeNextUpkeepOf(me)
        d.giveMana(me, Color.RED, 6)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, false)
        (fiend in d.state.getBattlefield()) shouldBe false
    }
})
