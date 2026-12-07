package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Bramble Creeper (M10) — 0/3; whenever it attacks, it gets +5/+0 until end of turn. */
class BrambleCreeperScenarioTest : ScenarioTestBase() {
    init {
        test("gets +5/+0 when it attacks") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Bramble Creeper")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val creeper = game.findPermanent("Bramble Creeper")!!
            game.state.projectedState.getPower(creeper) shouldBe 0

            game.declareAttackers(mapOf("Bramble Creeper" to 2)).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(creeper) shouldBe 5
            game.state.projectedState.getToughness(creeper) shouldBe 3
        }
    }
}
