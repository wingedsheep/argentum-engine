package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ImpulsivityScenarioTest : ScenarioTestBase() {

    init {
        test("casts an opposing graveyard spell for free and exiles it on resolution") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Impulsivity")
                .withCardInGraveyard(2, "Divination")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Impulsivity").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val spell = game.findCardsInGraveyard(2, "Divination").single()
            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(spell)).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(spell)).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.state.getExile(game.player2Id).contains(spell) shouldBe true
        }
    }
}
