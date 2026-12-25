package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LoveOnTheBattlefieldScenarioTest : ScenarioTestBase() {

    init {
        test("the pair gains first strike and only the attacker that connects earns a counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Love on the Battlefield")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Ornithopter")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.hasKeyword(bears, Keyword.FIRST_STRIKE) shouldBe true
            game.state.projectedState.hasKeyword(giant, Keyword.FIRST_STRIKE) shouldBe true
            game.handSize(1) shouldBe 1
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Ornithopter" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 17
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 4
        }

        test("three attackers do not get first strike or a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Love on the Battlefield")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Craw Wurm")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2, "Craw Wurm" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FIRST_STRIKE) shouldBe false
            game.handSize(1) shouldBe 0
        }
    }
}
