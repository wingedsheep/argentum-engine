package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VeiledAscensionScenarioTest : ScenarioTestBase() {

    init {
        test("a disguised creature enters with flying") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Veiled Ascension")
                .withCardInHand(1, "Experiment Twelve")
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hidden = game.findCardsInHand(1, "Experiment Twelve").single()
            game.execute(CastSpell(game.player1Id, hidden, castFaceDown = true)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.isFaceDown(hidden) shouldBe true

            game.state.getEntity(hidden)!!.get<CountersComponent>()!!.getCount(CounterType.FLYING) shouldBe 1
            game.state.projectedState.hasKeyword(hidden, Keyword.FLYING) shouldBe true
        }
    }
}
