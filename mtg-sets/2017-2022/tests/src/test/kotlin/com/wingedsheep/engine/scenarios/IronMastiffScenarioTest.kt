package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DieRolledEvent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.IronMastiff
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.GameRng
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class IronMastiffScenarioTest : FunSpec({
    test("two attacked players produce two dice but only the highest contributes damage") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + IronMastiff)
        val players = d.initMultiplayer(List(3) { Deck.of("Island" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val (first, second) = players.filter { it != me }
        val mastiff = d.putCreatureOnBattlefield(me, IronMastiff.name)
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.removeSummoningSickness(mastiff)
        d.removeSummoningSickness(bear)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, mapOf(mastiff to first, bear to second)).error shouldBe null
        val before = players.associateWith { d.getLifeTotal(it) }
        d.replaceState(d.state.copy(rng = GameRng.seeded(124)))
        val dice = players.flatMap { d.passPriority(d.state.priorityPlayerId!!).events.filterIsInstance<DieRolledEvent>() }
        dice.size shouldBe 2
        val kept = dice.single { !it.ignored }.result
        kept shouldBe dice.maxOf { it.result }
        d.getLifeTotal(me) shouldBe before.getValue(me) - (if (kept <= 9) 4 else 0)
        d.getLifeTotal(first) shouldBe before.getValue(first) - (if (kept >= 10) 4 else 0)
        d.getLifeTotal(second) shouldBe before.getValue(second) - (if (kept == 20) 4 else 0)
    }
})
