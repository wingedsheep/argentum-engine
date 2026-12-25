package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KrugeGenesisSeekerScenarioTest : ScenarioTestBase() {
    init {
        test("only attacking Klingons get both points of the bonus") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kruge, Genesis Seeker")
                .withCardOnBattlefield(1, "Chancellor Gorkon")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Kruge, Genesis Seeker" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()

            val board = game.state.projectedState
            val kruge = game.findPermanent("Kruge, Genesis Seeker")!!
            board.getPower(kruge) shouldBe 3
            board.getToughness(kruge) shouldBe 3
            board.getPower(game.findPermanent("Chancellor Gorkon")!!) shouldBe 5
            board.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
