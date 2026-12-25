package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.CanopyGargantuan
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CanopyGargantuanScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + CanopyGargantuan)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("each other creature gains counters based on its own toughness") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val dragon = d.putCreatureOnBattlefield(me, CanopyGargantuan.name)
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val spider = d.putCreatureOnBattlefield(me, "Giant Spider")
        val enemy = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        d.passPriorityUntil(Step.UPKEEP, me)
        d.bothPass()
        val projected = d.state.projectedState
        projected.getPower(bear) shouldBe 4
        projected.getPower(spider) shouldBe 6
        projected.getPower(dragon) shouldBe 7
        projected.getPower(enemy) shouldBe 2
    }
})
