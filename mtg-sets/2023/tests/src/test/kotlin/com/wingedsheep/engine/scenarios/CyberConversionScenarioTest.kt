package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CyberConversionScenarioTest : ScenarioTestBase() {

    init {
        test("a giant becomes a face down 2/2") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Cyber Conversion")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Cyber Conversion", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 2
        }
    }
}
