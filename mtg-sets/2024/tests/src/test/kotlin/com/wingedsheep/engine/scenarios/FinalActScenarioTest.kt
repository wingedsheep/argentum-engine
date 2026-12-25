package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FinalActScenarioTest : ScenarioTestBase() {

    init {
        test("creatures destroyed by the first mode are exiled by the fourth") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Final Act")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInGraveyard(2, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spell = game.findCardsInHand(1, "Final Act").single()
            val modes = listOf(0, 3)
            game.execute(CastSpell(game.player1Id, spell, chosenModes = modes, modeTargetsOrdered = modes.map { emptyList() })).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
            game.isInExile(2, "Island") shouldBe true
            game.isInGraveyard(1, "Final Act") shouldBe true
        }
    }
}
