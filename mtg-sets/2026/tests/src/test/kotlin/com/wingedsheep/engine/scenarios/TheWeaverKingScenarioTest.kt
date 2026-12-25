package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheWeaverKingScenarioTest : ScenarioTestBase() {

    init {
        test("only a creature milled this turn is eligible") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Weaver King")
                .withCardInGraveyard(2, "Hill Giant")
                .apply { repeat(2) { withCardInLibrary(2, "Island") } }
                .withCardInLibrary(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("The Weaver King" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
