package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GingerQueenOfSweetsScenarioTest : ScenarioTestBase() {

    init {
        test("entering takes the crown and the next opponent upkeep makes Gingerbrute") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ginger, Queen of Sweets")
                .withLandsOnBattlefield(1, "Plains", 6)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withCardInLibrary(2, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ginger, Queen of Sweets").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.monarch shouldBe game.player1Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val brute = game.findPermanents("Gingerbrute").single()
            game.state.projectedState.hasKeyword(brute, Keyword.HASTE) shouldBe true
            game.state.projectedState.hasSubtype(brute, "Food") shouldBe true
            game.state.getEntity(brute)!!.get<CardComponent>()!!.manaValue shouldBe 1
        }
    }
}
