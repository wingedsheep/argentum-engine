package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Wall of Faith (M10) — 0/5 defender; {W}: +0/+1 until end of turn. */
class WallOfFaithScenarioTest : ScenarioTestBase() {
    init {
        test("{W}: gets +0/+1, once per activation") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Wall of Faith")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val wall = game.findPermanent("Wall of Faith")!!
            val abilityId = cardRegistry.getCard("Wall of Faith")!!.activatedAbilities.single().id
            game.state.projectedState.hasKeyword(wall, Keyword.DEFENDER) shouldBe true

            repeat(2) {
                val result = game.execute(ActivateAbility(game.player1Id, wall, abilityId))
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()
            }

            game.state.projectedState.getPower(wall) shouldBe 0
            game.state.projectedState.getToughness(wall) shouldBe 7
        }
    }
}
