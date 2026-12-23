package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoblinSkiPatrolScenarioTest : ScenarioTestBase() {
    init {
        test("the creature's new controller must still sacrifice it at the next end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Goblin Ski Patrol")
                .withLandsOnBattlefield(2, "Snow-Covered Mountain", 2)
                .withCardInHand(1, "Control Magic")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            val goblin = game.findPermanent("Goblin Ski Patrol")!!
            game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, goblin, cardRegistry.getCard("Goblin Ski Patrol")!!.script.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(goblin, Keyword.FLYING) shouldBe true
            game.castSpell(1, "Control Magic", goblin).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(goblin) shouldBe game.player1Id
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(2, "Goblin Ski Patrol") shouldBe true
        }
    }
}
