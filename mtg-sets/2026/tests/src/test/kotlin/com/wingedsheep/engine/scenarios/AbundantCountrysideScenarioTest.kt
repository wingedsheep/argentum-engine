package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AbundantCountrysideScenarioTest : ScenarioTestBase() {

    init {
        test("colored mana pays for a creature but cannot cast a burn spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Abundant Countryside")
                .withCardInHand(1, "Llanowar Elves")
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spells = game.getLegalActions(1).mapNotNull { it.action as? CastSpell }
            spells.any { it.cardId == game.findCardsInHand(1, "Lightning Bolt").single() } shouldBe false
            game.castSpell(1, "Llanowar Elves").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}
