package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Chasm Drake (M12 #48) — {4}{U} Creature — Drake 3/3.
 *
 *   Flying
 *   Whenever this creature attacks, target creature you control gains flying until end of turn.
 */
class ChasmDrakeScenarioTest : ScenarioTestBase() {
    init {
        test("attacking gives a target creature you control flying") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Chasm Drake")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe false

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Chasm Drake" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.hasPendingDecision() shouldBe true
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
        }
    }
}
