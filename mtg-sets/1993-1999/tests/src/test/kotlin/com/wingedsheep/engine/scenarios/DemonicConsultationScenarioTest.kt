package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DemonicConsultationScenarioTest : ScenarioTestBase() {
    init {
        test("the first six cards are exiled even if they have the named card among them") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Demonic Consultation")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Island")
                .build()
            game.castSpell(1, "Demonic Consultation").error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Island"))).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.state.getExile(game.player1Id).size shouldBe 8
            game.state.getLibrary(game.player1Id).size shouldBe 0
        }
    }
}
