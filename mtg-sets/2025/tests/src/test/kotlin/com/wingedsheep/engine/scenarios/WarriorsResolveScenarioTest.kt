package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WarriorsResolveScenarioTest : ScenarioTestBase() {
    init {
        test("Training rewards only the weaker attacker and unlocks the end-step draw") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Warrior's Resolve")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.handSize(1) shouldBe 1
        }
    }
}
