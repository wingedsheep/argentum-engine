package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EldraziConfluenceScenarioTest : ScenarioTestBase() {

    init {
        test("repeat the Scion mode three times") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Eldrazi Confluence")
                .withLandsOnBattlefield(1, "Wastes", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spell = game.findCardsInHand(1, "Eldrazi Confluence").single()
            val modes = listOf(2, 2, 2)
            game.execute(CastSpell(game.player1Id, spell, chosenModes = modes, modeTargetsOrdered = modes.map { emptyList() })).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.findPermanents("Eldrazi Scion Token").size shouldBe 3
        }
    }
}
