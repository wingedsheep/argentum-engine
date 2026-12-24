package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VishgrazTheDoomhiveScenarioTest : ScenarioTestBase() {

    init {
        test("only opposing poison increases power and three Mites enter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Vishgraz, the Doomhive")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 3)))
            }

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 2)))
            }
            game.castSpell(1, "Vishgraz, the Doomhive").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Vishgraz, the Doomhive")!!) shouldBe 6
            game.state.getBattlefield().count { game.state.projectedState.hasSubtype(it, "Mite") } shouldBe 3
        }
    }
}
