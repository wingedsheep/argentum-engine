package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.BazaarTrader
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.shouldBe

/**
 * Bazaar Trader {1}{R} — Creature — Goblin 1/1.
 *
 * "{T}: Target player gains control of target artifact, creature, or land you control."
 *
 * Pins the no-duration control change, and the 2010-03-01 ruling that targeting yourself and a
 * permanent you only hold until end of turn (Act of Treason) keeps it indefinitely.
 */
class BazaarTraderScenarioTest : FunSpec({

    // Act of Treason's control half, at {0}.
    val borrow = card("Trader Borrow") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainControl(target(TargetFilter.Creature), Duration.EndOfTurn) }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(BazaarTrader, borrow))
        initMirrorMatch(deck = Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.controller(id: EntityId) = state.projectedState.getController(id)

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    fun GameTestDriver.trade(player: EntityId, permanent: EntityId) {
        val trader = findPermanent(player1, "Bazaar Trader")!!
        val ability = BazaarTrader.activatedAbilities.first().id
        submit(
            ActivateAbility(
                playerId = player1,
                sourceId = trader,
                abilityId = ability,
                targets = listOf(ChosenTarget.Player(player), ChosenTarget.Permanent(permanent))
            )
        ).outcome shouldBe Outcome.Done
        resolveAll()
    }

    test("the target player keeps the permanent past the end of the turn") {
        val d = driver()
        d.removeSummoningSickness(d.putCreatureOnBattlefield(d.player1, "Bazaar Trader"))
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")

        d.trade(d.player2, courser)
        d.controller(courser) shouldBe d.player2

        d.passPriorityUntil(Step.UPKEEP)
        d.controller(courser) shouldBe d.player2
    }

    test("targeting yourself and a creature taken until end of turn keeps it indefinitely") {
        val d = driver()
        d.removeSummoningSickness(d.putCreatureOnBattlefield(d.player1, "Bazaar Trader"))
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")

        d.castSpell(d.player1, d.putCardInHand(d.player1, "Trader Borrow"), listOf(courser)).outcome shouldBe Outcome.Done
        d.resolveAll()
        d.controller(courser) shouldBe d.player1

        d.trade(d.player1, courser)
        d.passPriorityUntil(Step.UPKEEP)
        d.controller(courser) shouldBe d.player1
    }

    test("without Bazaar Trader the borrowed creature goes back at end of turn") {
        val d = driver()
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")

        d.castSpell(d.player1, d.putCardInHand(d.player1, "Trader Borrow"), listOf(courser)).outcome shouldBe Outcome.Done
        d.resolveAll()
        d.controller(courser) shouldBe d.player1

        d.passPriorityUntil(Step.UPKEEP)
        d.controller(courser) shouldBe d.player2
    }

    test("targeting yourself and a permanent you already own changes nothing") {
        val d = driver()
        d.removeSummoningSickness(d.putCreatureOnBattlefield(d.player1, "Bazaar Trader"))
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.removeSummoningSickness(courser)
        val effectsBefore = d.state.floatingEffects.size

        d.trade(d.player1, courser)
        d.controller(courser) shouldBe d.player1
        d.state.floatingEffects.size shouldBe effectsBefore
        d.state.getEntity(courser)!!.has<SummoningSicknessComponent>().shouldBeFalse()
    }
})
