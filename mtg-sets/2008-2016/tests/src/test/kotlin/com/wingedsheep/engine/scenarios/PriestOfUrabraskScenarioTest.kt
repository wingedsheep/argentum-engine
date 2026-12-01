package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Priest of Urabrask (NPH #90) — {2}{R} Creature — Phyrexian Human Cleric, 2/1.
 *
 *   When this creature enters, add {R}{R}{R}.
 */
class PriestOfUrabraskScenarioTest : ScenarioTestBase() {
    init {
        context("Priest of Urabrask") {
            test("entering adds {R}{R}{R}") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Priest of Urabrask")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Priest of Urabrask")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.red shouldBe 3
            }
        }
    }
}
