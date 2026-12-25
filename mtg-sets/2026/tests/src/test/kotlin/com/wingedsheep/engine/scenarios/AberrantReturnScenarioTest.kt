package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class AberrantReturnScenarioTest : ScenarioTestBase() {

    init {
        test("returns creatures from different graveyards under one controller") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Aberrant Return")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val giant = game.findCardsInGraveyard(2, "Hill Giant").single()
            val spell = game.findCardsInHand(1, "Aberrant Return").single()
            game.execute(CastSpell(game.player1Id, spell, targets = listOf(
                ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD),
                ChosenTarget.Card(giant, game.player2Id, Zone.GRAVEYARD)
            ))).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 1
            game.state.projectedState.getPower(giant) shouldBe 2
            game.state.projectedState.getController(giant) shouldBe game.player1Id
        }
    }
}
