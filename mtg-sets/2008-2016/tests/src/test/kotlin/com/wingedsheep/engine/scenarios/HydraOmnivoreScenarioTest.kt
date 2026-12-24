package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class HydraOmnivoreScenarioTest : FunSpec({
    test("a hit damages the other opponent without hitting the defender twice") {
        val d = GameTestDriver().apply { registerCards(TestCards.all) }
        val (caster, first, last) = d.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val hydra = d.putCreatureOnBattlefield(caster, "Hydra Omnivore")
        d.removeSummoningSickness(hydra)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(caster, listOf(hydra), first).error shouldBe null
        d.passPriorityUntil(Step.END_COMBAT)
        d.getLifeTotal(caster) shouldBe 20
        d.getLifeTotal(first) shouldBe 12
        d.getLifeTotal(last) shouldBe 12
    }
})
