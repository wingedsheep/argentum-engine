package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CourtOfLocthwainScenarioTest : ScenarioTestBase() {

    init {
        test("a paid cast preserves the shared waiver and one free spell spends it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Court of Locthwain")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(10) { withCardInLibrary(2, "Grizzly Bears") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Court of Locthwain").error shouldBe null
            game.resolveStack()
            game.state.monarch shouldBe game.player1Id
            repeat(3) {
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
            val cards = game.state.getExile(game.player2Id)
            cards.size shouldBe 3
            game.execute(CastSpell(game.player1Id, cards[0])).error shouldBe null
            game.resolveStack()
            game.execute(CastSpell(game.player1Id, cards[1], useWithoutPayingManaCost = true)).error shouldBe null
            game.resolveStack()
            (game.execute(CastSpell(game.player1Id, cards[2], useWithoutPayingManaCost = true)).error != null) shouldBe true
            game.execute(CastSpell(game.player1Id, cards[2])).error shouldBe null
            game.resolveStack()
            game.findPermanents("Grizzly Bears").size shouldBe 3
        }
    }
}
