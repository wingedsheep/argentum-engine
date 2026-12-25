package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MassimoTheMagicianScenarioTest : ScenarioTestBase() {

    init {
        test("a new creature can exile a one mana spell but not a two mana spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Massimo, the Magician")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Divine Offering")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.findCardsInGraveyard(1, "Shock").single())).error shouldBe null
                game.resolveStack()
            }

            game.isInExile(1, "Shock") shouldBe true
            game.isInGraveyard(1, "Divine Offering") shouldBe true
        }
    }
}
