package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarchFromVelisVelScenarioTest : ScenarioTestBase() {

    init {
        test("a Gate copies the creature while an ordinary land stays a land") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "March from Velis Vel")
                .withCardOnBattlefield(1, "Planar Nexus")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "March from Velis Vel", bears).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOfFirst { it.equals("Gate", true) })).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.findPermanents("Grizzly Bears").size shouldBe 2
            game.state.projectedState.isCreature(game.findPermanent("Island")!!) shouldBe false
        }
    }
}
