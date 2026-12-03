package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hellkite Igniter (MBS #65) — {5}{R}{R} Creature — Dragon, 5/5.
 *
 * "Flying, haste
 *  {1}{R}: This creature gets +X/+0 until end of turn, where X is the number of artifacts you control."
 */
class HellkiteIgniterScenarioTest : ScenarioTestBase() {

    init {
        context("Hellkite Igniter") {
            test("pumps power by the number of artifacts you control, not the opponent's") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Hellkite Igniter")
                    .withCardOnBattlefield(1, "Memnite")
                    .withCardOnBattlefield(1, "Ornithopter")
                    .withCardOnBattlefield(1, "Darksteel Relic")
                    .withCardOnBattlefield(2, "Memnite")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val hellkite = game.findPermanent("Hellkite Igniter")!!
                val ability = cardRegistry.getCard("Hellkite Igniter")!!.activatedAbilities.first().id

                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = hellkite, abilityId = ability)
                ).error shouldBe null
                game.resolveStack()

                withClue("three artifacts you control: +3/+0") {
                    game.state.projectedState.getPower(hellkite) shouldBe 8
                    game.state.projectedState.getToughness(hellkite) shouldBe 5
                }
            }
        }
    }
}
