package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DeathGreetersChampionScenarioTest : ScenarioTestBase() {

    init {
        test("backup grants double strike to a different creature for this turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Death-Greeter's Champion")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Death-Greeter's Champion").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe false
        }
    }
}
