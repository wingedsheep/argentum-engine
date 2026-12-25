package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MirkoObsessiveTheoristScenarioTest : ScenarioTestBase() {

    init {
        test("a surveil adds one counter even if the card stays on top") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mirko, Obsessive Theorist")
                .withCardInHand(1, "Ransom Note")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ransom Note").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.skipSelection().error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Mirko, Obsessive Theorist")!!) shouldBe 2
        }
    }
}
