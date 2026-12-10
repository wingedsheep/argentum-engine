package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Isleback Spawn (SHM #40) — "This creature gets +4/+8 as long as a library has twenty or fewer
 * cards in it."
 *
 * The condition is an existential over every library, evaluated during state projection. The
 * asymmetric boards are the ones where the plausible wrong readings (summing all libraries, or
 * reading only the controller's) give the wrong answer; the 21/21 board pins the fail-closed side.
 */
class IslebackSpawnScenarioTest : ScenarioTestBase() {

    private fun spawnWithLibraries(yourLibrary: Int, theirLibrary: Int): Pair<Int?, Int?> {
        var builder = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Isleback Spawn")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(yourLibrary) { builder = builder.withCardInLibrary(1, "Island") }
        repeat(theirLibrary) { builder = builder.withCardInLibrary(2, "Island") }
        val game = builder.build()

        val spawn = game.findPermanent("Isleback Spawn")!!
        val projected = game.state.projectedState
        return projected.getPower(spawn) to projected.getToughness(spawn)
    }

    init {
        test("both libraries above twenty: no bonus") {
            spawnWithLibraries(yourLibrary = 21, theirLibrary = 21) shouldBe (4 to 8)
        }

        test("an opponent's library at exactly twenty grants +4/+8") {
            spawnWithLibraries(yourLibrary = 21, theirLibrary = 20) shouldBe (8 to 16)
        }

        test("your own library at twenty or fewer grants +4/+8 too") {
            spawnWithLibraries(yourLibrary = 20, theirLibrary = 21) shouldBe (8 to 16)
        }

        test("two qualifying libraries still grant the bonus only once") {
            spawnWithLibraries(yourLibrary = 5, theirLibrary = 5) shouldBe (8 to 16)
        }
    }
}
