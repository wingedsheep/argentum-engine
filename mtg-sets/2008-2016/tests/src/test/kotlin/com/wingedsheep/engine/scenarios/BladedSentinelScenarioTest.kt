package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Bladed Sentinel (MBS #98) — {4} Artifact Creature — Construct, 2/4.
 *
 * "{W}: This creature gains vigilance until end of turn."
 */
class BladedSentinelScenarioTest : ScenarioTestBase() {

    init {
        context("Bladed Sentinel") {
            test("paying {W} grants it vigilance") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Bladed Sentinel")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sentinel = game.findPermanent("Bladed Sentinel")!!
                game.state.projectedState.hasKeyword(sentinel, Keyword.VIGILANCE) shouldBe false

                val ability = cardRegistry.getCard("Bladed Sentinel")!!.activatedAbilities.first().id
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = sentinel, abilityId = ability)
                ).error shouldBe null
                game.resolveStack()

                withClue("Bladed Sentinel has vigilance until end of turn") {
                    game.state.projectedState.hasKeyword(sentinel, Keyword.VIGILANCE) shouldBe true
                }
            }
        }
    }
}
