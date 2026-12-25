package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CuratorBeastieScenarioTest : ScenarioTestBase() {
    init {
        test("the face-down creature enters colorless with two extra counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Curator Beastie")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .build()
            val bear = game.findCardsInLibrary(1, "Grizzly Bears").single()
            game.castSpell(1, "Curator Beastie").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 4
            game.isInGraveyard(1, "Forest") shouldBe true
        }
    }
}
