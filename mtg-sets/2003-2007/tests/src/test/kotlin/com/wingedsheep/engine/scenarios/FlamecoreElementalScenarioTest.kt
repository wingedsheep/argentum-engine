package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.FlamecoreElemental
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Flamecore Elemental (TSP #154) — a 5/4 for {2}{R}{R} with "Echo {2}{R}{R}".
 *
 * Echo itself is proved in `EchoTest`; this pins the card's wiring: the echo is owed at the next
 * upkeep for the full {2}{R}{R}, declining sacrifices it, and paying keeps it for good.
 */
class FlamecoreElementalScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(FlamecoreElemental))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castElemental(): com.wingedsheep.sdk.model.EntityId {
        val me = activePlayer!!
        val elemental = putCardInHand(me, "Flamecore Elemental")
        giveMana(me, Color.RED, 4)
        castSpell(me, elemental)
        bothPass()
        state.projectedState.getPower(elemental) shouldBe 5
        state.projectedState.getToughness(elemental) shouldBe 4
        return elemental
    }

    test("declining the echo sacrifices it") {
        val d = driver()
        val me = d.activePlayer!!
        val elemental = d.castElemental()

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveMana(me, Color.RED, 4)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, false)
        (elemental in d.state.getBattlefield()) shouldBe false
    }

    test("paying the echo keeps it, and it isn't owed again") {
        val d = driver()
        val me = d.activePlayer!!
        val elemental = d.castElemental()

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveMana(me, Color.RED, 4)
        d.bothPass()
        d.submitYesNo(me, true)
        (elemental in d.state.getBattlefield()) shouldBe true

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.stackSize shouldBe 0
    }
})
