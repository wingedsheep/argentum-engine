package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Fumiko the Lowblood: "Fumiko has bushido X, where X is the number of attacking creatures." It is
 * bushido, so whatever counts points of bushido (Takeno, Samurai General) counts X.
 */
class FumikoTheLowbloodScenarioTest : ScenarioTestBase() {
    private fun board(withTakeno: Boolean): TestGame {
        var s = scenario().withPlayers()
            .withCardOnBattlefield(1, "Fumiko the Lowblood", summoningSickness = false)
            .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
            .withCardOnBattlefield(1, "Hill Giant", summoningSickness = false)
            .withCardOnBattlefield(2, "Eager Cadet")
        if (withTakeno) s = s.withCardOnBattlefield(1, "Takeno, Samurai General")
        return s.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
    }

    private fun TestGame.size(): Pair<Int?, Int?> {
        val fumiko = findPermanent("Fumiko the Lowblood")!!
        return state.projectedState.getPower(fumiko) to state.projectedState.getToughness(fumiko)
    }

    private fun TestGame.attackWithThree() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Fumiko the Lowblood" to 2, "Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
    }

    init {
        test("blocked, Fumiko gets +X/+X for the attacking creatures") {
            val game = board(withTakeno = false)
            game.size() shouldBe (3 to 2)
            game.attackWithThree()
            game.size() shouldBe (3 to 2)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Eager Cadet" to listOf("Fumiko the Lowblood"))).error shouldBe null
            game.resolveStack()
            game.size() shouldBe (6 to 5)
        }

        test("Takeno counts each point of bushido X") {
            val game = board(withTakeno = true)
            game.size() shouldBe (3 to 2)
            game.attackWithThree()
            game.size() shouldBe (6 to 5)
        }
    }
}
