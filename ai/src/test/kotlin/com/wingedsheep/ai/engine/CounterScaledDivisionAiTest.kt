package com.wingedsheep.ai.engine

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

/** "Deals X damage divided as you choose among any number of target creatures" at each end step (Magmatic Core). */
class CounterScaledDivisionAiTest : ScenarioTestBase() {
    init {
        test("the damage goes to opposing creatures only, split so that it kills both") {
            val game = scenario().withPlayers().withTurnNumber(5)
                .withCardOnBattlefield(1, "Magmatic Core")
                .withCardOnBattlefield(1, "Craw Wurm").withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Grizzly Bears").withCardOnBattlefield(2, "Savannah Lions")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Mountain")
                .withActivePlayer(1).inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN).build()
            game.state = game.state.updateEntity(game.findPermanent("Magmatic Core")!!) {
                it.with(CountersComponent(mapOf(CounterType.AGE to 3)))
            }
            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            var passes = 0
            while (passes < 6 && game.findAllPermanents("Grizzly Bears").isNotEmpty()) {
                val decision = game.getPendingDecision()
                if (decision != null) {
                    game.submitDecision(ai.respondToDecision(game.state, decision)).error.shouldBeNull()
                } else {
                    game.passPriority()
                    passes++
                }
            }
            game.findAllPermanents("Grizzly Bears").size shouldBe 0
            game.findAllPermanents("Savannah Lions").map { game.state.projectedState.getController(it) } shouldBe listOf(game.player1Id)
            game.isOnBattlefield("Craw Wurm") shouldBe true
        }

        test("with more counters than creatures, all the damage counts") {
            val game = scenario().withPlayers().withTurnNumber(5)
                .withCardOnBattlefield(1, "Magmatic Core")
                .withCardOnBattlefield(2, "Hill Giant").withCardOnBattlefield(2, "Craw Wurm")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Mountain")
                .withActivePlayer(1).inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN).build()
            game.state = game.state.updateEntity(game.findPermanent("Magmatic Core")!!) {
                it.with(CountersComponent(mapOf(CounterType.AGE to 7)))
            }
            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            var passes = 0
            while (passes < 6 && game.isOnBattlefield("Craw Wurm")) {
                val decision = game.getPendingDecision()
                if (decision != null) {
                    game.submitDecision(ai.respondToDecision(game.state, decision)).error.shouldBeNull()
                } else {
                    game.passPriority()
                    passes++
                }
            }
            listOf("Hill Giant", "Craw Wurm").map(game::isOnBattlefield) shouldBe listOf(false, false)
        }

        test("with fewer targets than kills on offer, the most valuable ones") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Savannah Lions").withCardOnBattlefield(2, "Raging Goblin")
                .withCardOnBattlefield(2, "Hill Giant").build()
            val (lions, goblin, giant) = listOf("Savannah Lions", "Raging Goblin", "Hill Giant").map { game.findPermanent(it)!! }
            DamageDivision.targets(game.state, listOf(lions, goblin, giant), game.player1Id, null, pool = 4, maxTargets = 2) {
                mapOf(lions to 1.0, goblin to 1.5, giant to 5.0).getValue(it)
            }.toSet() shouldBe setOf(goblin, giant)
        }
    }
}
