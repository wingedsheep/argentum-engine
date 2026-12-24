package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RestoreScenarioTest : ScenarioTestBase() {
    init {
        test("a land from the opposing graveyard enters under the caster's control") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Restore")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(2, "Swamp")
                .build()
            game.castSpellTargetingGraveyardCard(1, "Restore", 2, "Swamp").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Swamp")!!) shouldBe game.player1Id
        }
    }
}
