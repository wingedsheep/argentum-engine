package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hovermyr (NPH #138) — {2} Artifact Creature — Myr, 1/2.
 *
 *   Flying, vigilance
 */
class HovermyrScenarioTest : ScenarioTestBase() {
    init {
        context("Hovermyr") {
            test("has flying and attacks without tapping") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Hovermyr")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()
                val myr = game.findPermanent("Hovermyr")!!
                game.state.projectedState.hasKeyword(myr, Keyword.FLYING) shouldBe true

                game.declareAttackers(mapOf("Hovermyr" to 2)).error shouldBe null
                withClue("vigilance: attacking doesn't tap it") {
                    game.state.getEntity(myr)!!.has<TappedComponent>() shouldBe false
                }
            }
        }
    }
}
