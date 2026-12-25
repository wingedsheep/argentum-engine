package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AdaptiveOmnitoolScenarioTest : ScenarioTestBase() {

    init {
        test("equipment scales with artifacts and finds another on attack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Adaptive Omnitool", "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardInLibrary(1, "Sol Ring")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 4
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            val ring = game.findCardsInLibrary(1, "Sol Ring").single()
            game.selectCards(listOf(ring)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Sol Ring") shouldBe true
            game.findCardsInLibrary(1, "Forest").size shouldBe 5
        }
    }
}
