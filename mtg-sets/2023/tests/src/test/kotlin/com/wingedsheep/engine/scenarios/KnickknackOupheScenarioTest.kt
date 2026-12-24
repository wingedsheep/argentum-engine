package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KnickknackOupheScenarioTest : ScenarioTestBase() {

    init {
        test("the chosen X sets both the number of counters and the revealed cards") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Knickknack Ouphe")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInLibrary(1, "Holy Strength")
                .withCardInLibrary(1, "Giant Inheritance")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Knickknack Ouphe", 2).error shouldBe null
            game.resolveStack()
            val ouphe = game.findPermanent("Knickknack Ouphe")!!
            game.state.projectedState.getPower(ouphe) shouldBe 3
            game.selectCards(game.findCardsInLibrary(1, "Holy Strength")).error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(ouphe)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(ouphe) shouldBe 4
            game.librarySize(1) shouldBe 1
        }
    }
}
