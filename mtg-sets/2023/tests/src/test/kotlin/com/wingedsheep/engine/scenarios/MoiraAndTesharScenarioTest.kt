package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MoiraAndTesharScenarioTest : ScenarioTestBase() {

    init {
        test("a historic spell returns a creature with haste and a bounce exiles it instead") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Moira and Teshar")
                .withCardInHand(1, "Ornithopter")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            game.castSpell(1, "Ornithopter").error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
            game.castSpell(1, "Unsummon", bears).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
        }
    }
}
