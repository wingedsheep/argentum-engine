package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CollisionOfRealmsScenarioTest : ScenarioTestBase() {

    init {
        test("two creature cards yield one replacement and tokens alone yield none") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Collision of Realms")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardOnBattlefield(2, "Walking Corpse", isToken = true)
                .withCardInLibrary(2, "Shivan Dragon")
                .build()
            game.castSpell(1, "Collision of Realms").error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getBattlefieldControlledBy(game.player1Id).count { projected.isCreature(it) } shouldBe 1
            projected.getBattlefieldControlledBy(game.player2Id).count { projected.isCreature(it) } shouldBe 0
            game.librarySize(1) shouldBe 1
            game.findCardsInLibrary(2, "Shivan Dragon").size shouldBe 1
        }
    }
}
