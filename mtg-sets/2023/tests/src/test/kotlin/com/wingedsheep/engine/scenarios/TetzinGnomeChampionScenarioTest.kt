package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TetzinGnomeChampionScenarioTest : ScenarioTestBase() {

    init {
        test("a second double faced artifact mills three and lets its controller keep an artifact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tetzin, Gnome Champion")
                .withCardInHand(1, "Eye of Ojer Taq")
                .withLandsOnBattlefield(1, "Island", 3)
                .apply { repeat(1) { withCardInLibrary(1, "Sol Ring") } }
                .apply { repeat(2) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Eye of Ojer Taq").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val ring = game.findCardsInGraveyard(1, "Sol Ring").single()
            game.selectCards(listOf(ring)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Sol Ring") shouldBe true
            game.findCardsInGraveyard(1, "Forest").size shouldBe 2
        }
    }
}
