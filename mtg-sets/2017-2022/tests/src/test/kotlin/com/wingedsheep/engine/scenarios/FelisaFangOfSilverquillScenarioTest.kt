package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FelisaFangOfSilverquillScenarioTest : ScenarioTestBase() {
    init {
        test("a creature that died with counters leaves that many tapped Inklings, and one without leaves none") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Felisa, Fang of Silverquill")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardsInHand(1, "Murder", 2)
                .withLandsOnBattlefield(1, "Swamp", 6)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 2).withAdded(CounterType.CHARGE, 1))
            }
            game.castSpell(1, "Murder", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.findPermanents("Inkling Token").size shouldBe 0
            game.castSpell(1, "Murder", bears).error shouldBe null
            game.resolveStack()
            game.findPermanents("Inkling Token").size shouldBe 3
        }

        test("mentor puts a counter on a smaller attacker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Felisa, Fang of Silverquill")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            game.declareAttackers(mapOf("Felisa, Fang of Silverquill" to 2, "Grizzly Bears" to 2)).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
        }
    }
}
