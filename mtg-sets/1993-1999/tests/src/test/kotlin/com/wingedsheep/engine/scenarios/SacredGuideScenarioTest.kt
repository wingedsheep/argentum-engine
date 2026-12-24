package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SacredGuideScenarioTest : ScenarioTestBase() {
    init {
        test("exiles only the revealed cards preceding the first white card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sacred Guide")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Serra Angel")
                .withCardInLibrary(1, "Swamp")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Sacred Guide")!!,
                cardRegistry.getCard("Sacred Guide")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Island") shouldBe true
            game.isInHand(1, "Serra Angel") shouldBe true
            game.state.getLibrary(game.player1Id).size shouldBe 1
        }
    }
}
