package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MachineGodsEffigyScenarioTest : ScenarioTestBase() {
    init {
        test("copying an opposing creature yields a noncreature artifact that taps for blue") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Machine God's Effigy")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val effigy = game.findCardsInHand(1, "Machine God's Effigy").single()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Machine God's Effigy").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasType(effigy, "ARTIFACT") shouldBe true
            game.state.projectedState.isCreature(effigy) shouldBe false
            val action = game.getLegalActions(1).first { it.isManaAbility && (it.action as? ActivateAbility)?.sourceId == effigy }
            game.execute(action.action).error shouldBe null
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.blue shouldBe 1
        }
    }
}
