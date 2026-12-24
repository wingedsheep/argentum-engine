package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TrenchGorgerScenarioTest : ScenarioTestBase() {
    init {
        fun cast(): TestGame {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Trench Gorger")
                .withLandsOnBattlefield(1, "Island", 8)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Trench Gorger").error shouldBe null
            game.resolveStack()
            return game
        }

        test("declining the search keeps the printed stats") {
            val game = cast()
            game.answerYesNo(false).error shouldBe null
            game.state.projectedState.getPower(game.findPermanent("Trench Gorger")!!) shouldBe 6
            game.librarySize(1) shouldBe 3
        }

        test("choosing zero lands is still a search and sets both stats to zero") {
            val game = cast()
            game.answerYesNo(true).error shouldBe null
            game.selectCards(emptyList()).error shouldBe null
            game.isInGraveyard(1, "Trench Gorger") shouldBe true
        }

        test("the new base stats use the number actually exiled") {
            val game = cast()
            game.answerYesNo(true).error shouldBe null
            game.selectCards(game.findCardsInLibrary(1, "Forest")).error shouldBe null
            game.isInExile(1, "Forest") shouldBe true
            val gorger = game.findPermanent("Trench Gorger")!!
            game.state.projectedState.getPower(gorger) shouldBe 1
            game.state.projectedState.getToughness(gorger) shouldBe 1
        }
    }
}
