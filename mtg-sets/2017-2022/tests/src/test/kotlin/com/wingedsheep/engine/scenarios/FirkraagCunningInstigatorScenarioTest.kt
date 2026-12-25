package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.FirkraagCunningInstigator
import com.wingedsheep.mtg.sets.definitions.ktk.cards.ValleyDasher
import com.wingedsheep.mtg.sets.definitions.xln.cards.TroveOfTemptation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FirkraagCunningInstigatorScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(FirkraagCunningInstigator, ValleyDasher, TroveOfTemptation))
        initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a printed attack requirement counts, but a voluntary attacker in the same combat does not") {
        val d = driver()
        val dragon = d.putCreatureOnBattlefield(d.player1, FirkraagCunningInstigator.name)
        val dasher = d.putCreatureOnBattlefield(d.player1, ValleyDasher.name)
        val bear = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.removeSummoningSickness(bear)
        val hand = d.getHandSize(d.player1)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(dasher, bear), d.player2).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.getLifeTotal(d.player2) shouldBe 16
        d.getHandSize(d.player1) shouldBe hand + 1
        d.state.projectedState.getPower(dragon) shouldBe 4
    }

    test("a requirement on the player and a goad applied after declaration do not count") {
        val d = driver()
        val dragon = d.putCreatureOnBattlefield(d.player1, FirkraagCunningInstigator.name)
        d.putPermanentOnBattlefield(d.player2, TroveOfTemptation.name)
        val bear = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.removeSummoningSickness(bear)
        val hand = d.getHandSize(d.player1)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(bear), d.player2).error shouldBe null
        d.addComponent(bear, GoadedComponent(setOf(d.player2)))
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.getLifeTotal(d.player2) shouldBe 18
        d.getHandSize(d.player1) shouldBe hand
        d.state.projectedState.getPower(dragon) shouldBe 3
    }

    test("a third player's attacker counts even if its goad ends before damage") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + FirkraagCunningInstigator)
        val (attacker, defender, observer) = d.initMultiplayer(List(3) { Deck.of("Mountain" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val dragon = d.putCreatureOnBattlefield(observer, FirkraagCunningInstigator.name)
        val bear = d.putCreatureOnBattlefield(attacker, "Grizzly Bears")
        d.removeSummoningSickness(bear)
        d.addComponent(bear, GoadedComponent(setOf(observer)))
        val hand = d.getHandSize(observer)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(attacker, listOf(bear), defender).error shouldBe null
        d.addComponent(bear, GoadedComponent(emptySet()))
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.getLifeTotal(defender) shouldBe 18
        d.getHandSize(observer) shouldBe hand + 1
        d.state.projectedState.getPower(dragon) shouldBe 4
    }
})
