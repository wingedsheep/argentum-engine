package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InfernalDenizenScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent chooses a creature to take when its upkeep cannot be met") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Infernal Denizen")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Infernal Denizen")!!)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.getController(bears) shouldBe game.player2Id
        }
    }
}
