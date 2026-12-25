package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HazezonShaperOfSandScenarioTest : ScenarioTestBase() {

    init {
        test("only the Desert can be played from the graveyard and it makes two Warriors") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hazezon, Shaper of Sand")
                .withCardInGraveyard(1, "Desert")
                .withCardInGraveyard(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val desert = game.findCardsInGraveyard(1, "Desert").single()
            val forest = game.findCardsInGraveyard(1, "Forest").single()
            val lands = game.getLegalActions(1).map { it.action }.filterIsInstance<PlayLand>()
            lands.any { it.cardId == forest } shouldBe false
            game.execute(lands.single { it.cardId == desert }).error shouldBe null
            game.resolveStack()
            game.state.getBattlefield().count { game.state.projectedState.hasSubtype(it, "Sand") } shouldBe 2
        }
    }
}
