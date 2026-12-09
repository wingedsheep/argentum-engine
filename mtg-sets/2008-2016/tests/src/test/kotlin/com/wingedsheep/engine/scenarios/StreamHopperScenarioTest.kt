package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.StreamHopper
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Stream Hopper (EVE #113) — {U/R} Creature — Goblin 1/1.
 *
 *   {U/R}: This creature gains flying until end of turn.
 */
class StreamHopperScenarioTest : ScenarioTestBase() {

    init {
        test("paying {U/R} with a Mountain grants flying") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Stream Hopper")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hopper = game.findPermanent("Stream Hopper")!!
            game.state.projectedState.hasKeyword(hopper, Keyword.FLYING) shouldBe false

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = hopper,
                    abilityId = StreamHopper.activatedAbilities.first().id,
                )
            ).error shouldBe null
            game.resolveStack()

            withClue("Stream Hopper has flying") {
                game.state.projectedState.hasKeyword(hopper, Keyword.FLYING) shouldBe true
            }
        }
    }
}
