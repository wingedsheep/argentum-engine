package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class WiitigoScenarioTest : ScenarioTestBase() {
    init {
        test("a block on the previous turn counts only up to the next upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Wiitigo")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val wiitigo = game.findPermanent("Wiitigo")!!
            game.state = game.state.updateEntity(wiitigo) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 6)))
            }
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wiitigo" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getPower(wiitigo) shouldBe 7
            repeat(2) {
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
            }
            game.state.projectedState.getPower(wiitigo) shouldBe 6
        }
    }
}
