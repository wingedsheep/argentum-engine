package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DackFaydenHelpingHandScenarioTest : ScenarioTestBase() {

    init {
        test("the revealed creature is goaded permanently by the player who gives it away") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Dack Fayden, Helping Hand")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Dack Fayden, Helping Hand").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player2Id
            game.state.getEntity(bears)!!.get<GoadedComponent>()!!.permanentGoaders shouldBe setOf(game.player1Id)
            game.librarySize(1) shouldBe 1
        }
    }
}
