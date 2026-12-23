package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class SewerNemesisScenarioTest : ScenarioTestBase() {
    init {
        test("choosing yourself counts your graveyard and mills on your casts") {

            val game = scenario().withPlayers()
                .withCardInHand(1, "Sewer Nemesis")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Mountain")
                .withCardInLibrary(1, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Sewer Nemesis").error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(choice.id, game.state.turnOrder.indexOf(game.player1Id))).error shouldBe null
            val nemesis = game.findPermanent("Sewer Nemesis")!!
            game.state.projectedState.getPower(nemesis) shouldBe 1
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Island") shouldBe true
            game.state.projectedState.getToughness(nemesis) shouldBe 2
        }
    }
}
