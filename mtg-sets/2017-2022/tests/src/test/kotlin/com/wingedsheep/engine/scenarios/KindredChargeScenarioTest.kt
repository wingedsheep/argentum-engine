package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KindredChargeScenarioTest : ScenarioTestBase() {
    init {
        test("copies gain haste and leave at the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardInHand(1, "Kindred Charge")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .build()
            val original = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Kindred Charge").error shouldBe null
            game.resolveStack()

            val choice = game.state.pendingDecision as ChooseOptionDecision
            val index = choice.options.indexOfFirst { it.equals("Bear", ignoreCase = true) }
            game.submitDecision(OptionChosenResponse(choice.id, index)).error shouldBe null
            game.resolveStack()

            val token = game.findPermanents("Grizzly Bears").single { it != original }
            game.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
            game.findPermanents("Llanowar Elves").size shouldBe 1
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Grizzly Bears") shouldBe listOf(original)
        }
    }
}
