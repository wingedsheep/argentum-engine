package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TeferisRealmScenarioTest : ScenarioTestBase() {
    init {
        test("an Equipment caught by the same artifact choice as its host phases in with the host") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Teferi's Realm")
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardAttachedTo(1, "Bonesplitter", "Ornithopter")
                .withCardInLibrary(2, "Forest")
                .build()
            val host = game.findPermanent("Ornithopter")!!
            val equipment = game.findPermanent("Bonesplitter")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val choice = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Artifact"))).error shouldBe null
            game.resolveStack()
            val marker = game.state.getEntity(equipment)!!.get<PhasedOutComponent>()!!
            marker.indirectHost shouldBe host
            marker.phasedOutByController shouldBe game.player2Id

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getBattlefield().contains(host) shouldBe false
            game.state.getBattlefield().contains(equipment) shouldBe false
        }
    }
}
