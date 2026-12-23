package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AnZerrinRuinsScenarioTest : ScenarioTestBase() {
    init {
        test("the chosen subtype stays tapped on either side") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "An-Zerrin Ruins")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(1, "Anaba Bodyguard", tapped = true)
                .withCardOnBattlefield(2, "Anaba Shaman", tapped = true)
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withCardInLibrary(2, "Island")
                .build()
            game.castSpell(1, "An-Zerrin Ruins").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf("Minotaur"))).error shouldBe null
            game.resolveStack()
            fun tapped(name: String) = game.state.getEntity(game.findPermanent(name)!!)!!.has<TappedComponent>()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            tapped("Anaba Shaman") shouldBe true
            tapped("Grizzly Bears") shouldBe false
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            tapped("Anaba Bodyguard") shouldBe true
        }
    }
}
