package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SongbirdsBlessingScenarioTest : ScenarioTestBase() {

    init {
        test("declining the revealed Aura puts it in hand while the other cards stay in the library") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Songbirds' Blessing", "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Holy Strength")
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.skipSelection().error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Holy Strength") shouldBe true
            game.librarySize(1) shouldBe 2
        }
    }
}
