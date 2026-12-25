package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DavvolEvincarOfRathScenarioTest : ScenarioTestBase() {

    init {
        test("a different creature costs a life and adds black mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Davvol, Evincar of Rath")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 19
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.black shouldBe 1
        }
    }
}
