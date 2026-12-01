package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Death-Hood Cobra (NPH #108) — {1}{G} Creature — Phyrexian Snake, 2/2.
 *
 *   {1}{G}: This creature gains reach until end of turn.
 *   {1}{G}: This creature gains deathtouch until end of turn.
 */
class DeathHoodCobraScenarioTest : ScenarioTestBase() {
    init {
        context("Death-Hood Cobra") {
            test("each ability grants its own keyword") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Death-Hood Cobra")
                    .withLandsOnBattlefield(1, "Forest", 4)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val cobra = game.findPermanent("Death-Hood Cobra")!!
                val abilities = cardRegistry.getCard("Death-Hood Cobra")!!.activatedAbilities

                val reach = game.execute(ActivateAbility(game.player1Id, cobra, abilities[0].id))
                withClue("reach activation should succeed: ${reach.error}") { reach.error shouldBe null }
                game.resolveStack()
                withClue("first ability grants reach only") {
                    game.state.projectedState.hasKeyword(cobra, Keyword.REACH) shouldBe true
                    game.state.projectedState.hasKeyword(cobra, Keyword.DEATHTOUCH) shouldBe false
                }

                val deathtouch = game.execute(ActivateAbility(game.player1Id, cobra, abilities[1].id))
                withClue("deathtouch activation should succeed: ${deathtouch.error}") { deathtouch.error shouldBe null }
                game.resolveStack()
                game.state.projectedState.hasKeyword(cobra, Keyword.DEATHTOUCH) shouldBe true
            }
        }
    }
}
