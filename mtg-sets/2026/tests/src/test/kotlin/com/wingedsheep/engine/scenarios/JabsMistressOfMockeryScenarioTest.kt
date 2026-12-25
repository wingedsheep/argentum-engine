package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JabsMistressOfMockeryScenarioTest : ScenarioTestBase() {

    init {
        test("the trigger of a permanent owned by the opponent fires twice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jabs, Mistress of Mockery")
                .withCardOnBattlefield(1, "Davvol, Evincar of Rath")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val davvol = game.findPermanent("Davvol, Evincar of Rath")!!
            game.state = game.state.updateEntity(davvol) {
                it.with(it.get<CardComponent>()!!.copy(ownerId = game.player2Id))
            }
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 18
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.black shouldBe 2
        }
    }
}
