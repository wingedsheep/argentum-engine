package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MoggCannonScenarioTest : ScenarioTestBase() {
    init {
        test("the delayed trigger destroys the original target after the pump") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mogg Cannon")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Mogg Cannon")!!,
                cardRegistry.getCard("Mogg Cannon")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FLYING) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
