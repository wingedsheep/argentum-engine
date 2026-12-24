package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MutatedCultistScenarioTest : ScenarioTestBase() {

    init {
        test("a targeted opponent loses all energy before the creature enters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Mutated Cultist")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 3)))
            }
            game.castSpell(1, "Mutated Cultist").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.getEntity(game.player2Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 0
            game.isOnBattlefield("Mutated Cultist") shouldBe true
        }
    }
}
