package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LocalizedDestructionScenarioTest : ScenarioTestBase() {

    init {
        test("paying two energy saves just your two power creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Localized Destruction")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Runeclaw Bear")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 1)))
            }
            game.castSpell(1, "Localized Destruction").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.chooseNumber(2).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Runeclaw Bear") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
