package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CounterpointScenarioTest : ScenarioTestBase() {

    init {
        test("a countered spell sets the upper bound on the free cast") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Counterpoint")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 6)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority().error shouldBe null
            game.castSpellTargetingStackSpell(1, "Counterpoint", "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Divination") shouldBe true
            val choice = game.getPendingDecision() as SelectCardsDecision
            choice.options.contains(game.findCardsInGraveyard(1, "Grizzly Bears").single()) shouldBe true
            choice.options.contains(game.findCardsInGraveyard(1, "Hill Giant").single()) shouldBe false
        }
    }
}
