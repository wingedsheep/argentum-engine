package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ParadigmShiftScenarioTest : ScenarioTestBase() {
    init {
        test("the resolving spell stays out of the new library") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Paradigm Shift")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Island")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Forest")
                .build()
            game.castSpell(1, "Paradigm Shift").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Island") shouldBe true
            game.isInExile(1, "Mountain") shouldBe true
            game.findCardsInLibrary(1, "Swamp").size shouldBe 1
            game.findCardsInLibrary(1, "Forest").size shouldBe 1
            game.isInGraveyard(1, "Paradigm Shift") shouldBe true
        }
    }
}
