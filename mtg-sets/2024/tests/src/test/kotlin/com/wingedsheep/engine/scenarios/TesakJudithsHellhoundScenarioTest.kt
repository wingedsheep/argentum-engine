package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TesakJudithsHellhoundScenarioTest : ScenarioTestBase() {

    init {
        test("a Dog granted unleash can enter with a counter and has haste") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tesak, Judith's Hellhound")
                .withCardInHand(1, "Isamaru, Hound of Konda")
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Isamaru, Hound of Konda").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val dog = game.findPermanent("Isamaru, Hound of Konda")!!
            game.state.projectedState.getPower(dog) shouldBe 3
            game.state.projectedState.hasKeyword(dog, Keyword.HASTE) shouldBe true
        }
    }
}
