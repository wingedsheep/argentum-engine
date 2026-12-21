package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.BasaltGargoyle
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Basalt Gargoyle (TSP #145) — "Flying. Echo {2}{R}. {R}: This creature gets +0/+1 until end of turn."
 *
 * Echo itself is proved in `EchoTest`; this pins the card's wiring: the echo owed at the next
 * upkeep, and the toughness pump that stacks per activation and wears off at end of turn.
 */
class BasaltGargoyleScenarioTest : FunSpec({

    val pump = BasaltGargoyle.activatedAbilities.single().id

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(BasaltGargoyle))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("{R} gives +0/+1 per activation until end of turn") {
        val d = driver()
        val me = d.activePlayer!!
        val gargoyle = d.putCreatureOnBattlefield(me, "Basalt Gargoyle")
        d.state.projectedState.hasKeyword(gargoyle, Keyword.FLYING) shouldBe true

        d.giveMana(me, Color.RED, 2)
        repeat(2) {
            d.submitSuccess(ActivateAbility(playerId = me, sourceId = gargoyle, abilityId = pump))
            d.bothPass()
        }
        d.state.projectedState.getPower(gargoyle) shouldBe 3
        d.state.projectedState.getToughness(gargoyle) shouldBe 4

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.state.projectedState.getToughness(gargoyle) shouldBe 2
    }

    test("the echo is owed at the next upkeep; declining sacrifices it") {
        val d = driver()
        val me = d.activePlayer!!
        val gargoyle = d.putCardInHand(me, "Basalt Gargoyle")
        d.giveMana(me, Color.RED, 3)
        d.castSpell(me, gargoyle)
        d.bothPass()
        (gargoyle in d.state.getBattlefield()) shouldBe true

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveMana(me, Color.RED, 3)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, false)
        (gargoyle in d.state.getBattlefield()) shouldBe false
    }
})
