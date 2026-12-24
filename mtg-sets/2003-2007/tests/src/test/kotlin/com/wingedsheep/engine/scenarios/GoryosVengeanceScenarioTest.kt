package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoryosVengeanceScenarioTest : ScenarioTestBase() {
    init {
        test("a reanimated legend gains haste and leaves at the next end step") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Goryo's Vengeance")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInGraveyard(1, "Isamaru, Hound of Konda")
                .build()
            game.castSpellTargetingGraveyardCard(1, "Goryo's Vengeance", 1, "Isamaru, Hound of Konda").error shouldBe null
            game.resolveStack()
            val legend = game.findPermanent("Isamaru, Hound of Konda")!!
            game.state.projectedState.hasKeyword(legend, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInExile(1, "Isamaru, Hound of Konda") shouldBe true
        }
    }
}
