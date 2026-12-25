package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GusthaEbbasdotterScenarioTest : ScenarioTestBase() {

    init {
        test("a spell on the active opponents turn triggers the three card draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Gustha Ebbasdotter")
                .withCardInHand(2, "Shock")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .apply { repeat(5) { withCardInLibrary(2, "Swamp") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passPriority()
            game.castSpellTargetingPlayer(2, "Shock", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val cards = game.getPendingDecision() as SelectCardsDecision
            cards.options.size shouldBe 3
            cards.playerId shouldBe game.player2Id
        }
    }
}
