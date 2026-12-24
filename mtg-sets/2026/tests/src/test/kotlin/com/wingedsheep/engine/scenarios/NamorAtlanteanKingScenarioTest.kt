package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NamorAtlanteanKingScenarioTest : ScenarioTestBase() {

    init {
        test("buffs only the other attackers when the defender has more life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Namor, Atlantean King")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLifeTotal(2, 21)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Namor, Atlantean King" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Namor, Atlantean King")!!) shouldBe 2
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
        }

        test("an equal life total does not qualify") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Namor, Atlantean King")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Namor, Atlantean King" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Namor, Atlantean King")!!) shouldBe 2
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
