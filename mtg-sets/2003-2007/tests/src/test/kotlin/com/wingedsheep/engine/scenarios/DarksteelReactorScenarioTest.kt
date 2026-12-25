package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.dst.cards.Coretapper
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DarksteelReactorScenarioTest : ScenarioTestBase() {
    init {
        test("crossing twenty counters outside upkeep produces a win trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Darksteel Reactor")
                .withCardOnBattlefield(1, "Coretapper")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val reactor = game.findPermanent("Darksteel Reactor")!!
            game.state = game.state.updateEntity(reactor) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 19)))
            }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Coretapper")!!, Coretapper.activatedAbilities.last().id,
                targets = listOf(ChosenTarget.Permanent(reactor))
            )).error shouldBe null
            game.state.gameOver shouldBe false
            game.resolveStack()
            game.state.winnerId shouldBe game.player1Id
        }
    }
}
