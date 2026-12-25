package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShadowKinScenarioTest : ScenarioTestBase() {
    init {
        test("the upkeep mills both libraries and lets Shadow Kin copy an opponent’s card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Shadow Kin")
                .apply { repeat(3) { withCardInLibrary(1, "Island") } }
                .withCardInLibrary(2, "Craw Wurm")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .withPriorityPlayer(2)
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            val kin = game.findPermanent("Shadow Kin")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val wurm = game.findCardsInGraveyard(2, "Craw Wurm").single()
            game.selectCards(listOf(wurm)).error shouldBe null
            game.resolveStack()
            game.graveyardSize(1) shouldBe 3
            game.graveyardSize(2) shouldBe 2
            game.isInExile(2, "Craw Wurm") shouldBe true
            game.state.projectedState.getPower(kin) shouldBe 6
            game.state.projectedState.hasSubtype(kin, "Wurm") shouldBe true
        }
    }
}
