package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SurveyorsScopeScenarioTest : ScenarioTestBase() {
    init {
        test("counts opponents with two more lands before the search") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Surveyor's Scope")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Swamp")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Surveyor's Scope")!!,
                cardRegistry.getCard("Surveyor's Scope")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.selectCards(game.findCardsInLibrary(1, "Island")).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Surveyor's Scope") shouldBe true
            game.isOnBattlefield("Island") shouldBe true
        }
    }
}
