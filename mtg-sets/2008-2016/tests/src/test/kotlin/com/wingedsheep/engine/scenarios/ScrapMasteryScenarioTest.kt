package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ScrapMasteryScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrificed artifacts stay in the graveyard and each owner gets their own cards back") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Mind Stone")
                .withCardInHand(1, "Scrap Mastery")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInGraveyard(2, "Juggernaut")
                .build()
            game.castSpell(1, "Scrap Mastery").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Sol Ring") shouldBe true
            game.isInGraveyard(2, "Mind Stone") shouldBe true
            game.state.projectedState.getController(game.findPermanent("Ornithopter")!!) shouldBe game.player1Id
            game.state.projectedState.getController(game.findPermanent("Juggernaut")!!) shouldBe game.player2Id
        }
    }
}
