package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NissaWorldsoulSpeakerScenarioTest : ScenarioTestBase() {

    init {
        test("landfall funds the alternative cost of an artifact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nissa, Worldsoul Speaker")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 6)))
            }

            val land = game.findCardsInHand(1, "Forest").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.resolveStack()
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 8

            val artifact = game.findCardsInHand(1, "Ornithopter").single()
            game.execute(
                CastSpell(game.player1Id, artifact, useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED)
            ).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ornithopter") shouldBe true
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 0
        }
    }
}
