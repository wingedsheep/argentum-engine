package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class ExperimentalLabStaffRoomScenarioTest : ScenarioTestBase() {
    init {
        test("unlocking the Lab puts both kinds of counters on the manifested card") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Experimental Lab // Staff Room")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .build()
            val bear = game.findCardsInLibrary(1, "Grizzly Bears").single()
            game.execute(CastSpell(game.player1Id, game.findCardsInHand(1, "Experimental Lab // Staff Room").single(), faceIndex = 0)).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 4
            game.state.projectedState.hasKeyword(bear, Keyword.TRAMPLE) shouldBe true
        }
    }
}
