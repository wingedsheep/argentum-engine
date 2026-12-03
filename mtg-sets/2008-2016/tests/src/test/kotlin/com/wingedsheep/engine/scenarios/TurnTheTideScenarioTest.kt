package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Turn the Tide (MBS #35) — {1}{U} Instant.
 *
 * "Creatures your opponents control get -2/-0 until end of turn."
 */
class TurnTheTideScenarioTest : ScenarioTestBase() {
    init {
        test("opponents' creatures get -2/-0, yours are untouched") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Turn the Tide")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpell(1, "Turn the Tide")
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.getPower(bears) shouldBe 0
            game.state.projectedState.getToughness(bears) shouldBe 2
            withClue("your own creature is unaffected") {
                game.state.projectedState.getPower(giant) shouldBe 3
            }
        }
    }
}
