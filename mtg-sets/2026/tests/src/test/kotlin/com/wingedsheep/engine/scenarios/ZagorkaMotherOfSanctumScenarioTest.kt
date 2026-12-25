package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ZagorkaMotherOfSanctumScenarioTest : ScenarioTestBase() {

    init {
        test("only the player who accepts creates a tapped land") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Zagorka, Mother of Sanctum")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            val land = game.findPermanents("Sanctum").single()
            game.state.projectedState.getController(land) shouldBe game.player2Id
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
        }
    }
}
