package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GlissasRetrieverScenarioTest : ScenarioTestBase() {

    init {
        test("the Retriever exiles itself before choosing a card to return") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Glissa's Retriever")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInGraveyard(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 3)))
            }

            val forest = game.findCardsInGraveyard(1, "Forest").single()
            game.castSpell(1, "Murder", game.findPermanent("Glissa's Retriever")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Glissa's Retriever") shouldBe true
            game.selectTargets(listOf(forest)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
