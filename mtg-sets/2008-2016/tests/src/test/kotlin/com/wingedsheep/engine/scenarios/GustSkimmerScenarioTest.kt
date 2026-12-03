package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Gust-Skimmer (MBS #108) — {2} Artifact Creature — Insect, 2/1.
 *
 * "{U}: This creature gains flying until end of turn."
 */
class GustSkimmerScenarioTest : ScenarioTestBase() {

    init {
        context("Gust-Skimmer") {
            test("{U} gives it flying") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Gust-Skimmer")
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val skimmer = game.findPermanent("Gust-Skimmer")!!
                val ability = cardRegistry.getCard("Gust-Skimmer")!!.activatedAbilities.first().id

                game.state.projectedState.hasKeyword(skimmer, Keyword.FLYING) shouldBe false
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = skimmer, abilityId = ability)
                ).error shouldBe null
                game.resolveStack()

                withClue("Gust-Skimmer gained flying") {
                    game.state.projectedState.hasKeyword(skimmer, Keyword.FLYING) shouldBe true
                }
            }
        }
    }
}
