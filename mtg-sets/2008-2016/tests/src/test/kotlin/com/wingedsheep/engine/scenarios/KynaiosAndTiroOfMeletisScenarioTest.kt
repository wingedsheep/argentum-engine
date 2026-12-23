package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KynaiosAndTiroOfMeletisScenarioTest : ScenarioTestBase() {
    init {
        test("the newly drawn land can be chosen and an opponent who passes draws a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kynaios and Tiro of Meletis")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val land = game.findCardsInHand(1, "Forest").single()
            game.selectCards(listOf(land)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Forest") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
        }
    }
}
