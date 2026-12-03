package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Dross Ripper (MBS #106) — {4} Artifact Creature — Phyrexian Dog, 3/3.
 *
 * "{2}{B}: This creature gets +1/+1 until end of turn."
 */
class DrossRipperScenarioTest : ScenarioTestBase() {

    init {
        context("Dross Ripper") {
            test("each activation gives it +1/+1") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Dross Ripper")
                    .withLandsOnBattlefield(1, "Swamp", 6)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val ripper = game.findPermanent("Dross Ripper")!!
                val ability = cardRegistry.getCard("Dross Ripper")!!.activatedAbilities.first().id
                repeat(2) {
                    game.execute(
                        ActivateAbility(playerId = game.player1Id, sourceId = ripper, abilityId = ability)
                    ).error shouldBe null
                    game.resolveStack()
                }

                withClue("two activations make it a 5/5") {
                    game.state.projectedState.getPower(ripper) shouldBe 5
                    game.state.projectedState.getToughness(ripper) shouldBe 5
                }
            }
        }
    }
}
