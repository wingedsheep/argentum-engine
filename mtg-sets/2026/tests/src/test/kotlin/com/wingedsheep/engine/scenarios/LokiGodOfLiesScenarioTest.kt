package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LokiGodOfLiesScenarioTest : ScenarioTestBase() {

    init {
        test("a spell targeting one enemy creature steals and untaps it before the spell resolves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Loki, God of Lies")
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Giant Growth", bears).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getController(bears) shouldBe game.player1Id
            projected.hasKeyword(bears, Keyword.HASTE) shouldBe true
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
            projected.getPower(bears) shouldBe 5
        }
    }
}
