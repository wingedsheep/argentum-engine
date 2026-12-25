package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AborothScenarioTest : ScenarioTestBase() {
    init {
        test("each age counter adds another minus counter to the upkeep payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Aboroth")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val elemental = game.findPermanent("Aboroth")!!
            game.state.projectedState.getPower(elemental) shouldBe 8
            repeat(2) {
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(elemental) shouldBe 6
        }

        test("a positive upkeep cannot be paid when counters are forbidden") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Aboroth")
                .withCardOnBattlefield(1, "Solemnity")
                .build()
            game.state = game.state.updateEntity(game.findPermanent("Aboroth")!!) {
                it.with(CountersComponent(mapOf(CounterType.AGE to 1)))
            }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            game.isInGraveyard(2, "Aboroth") shouldBe true
        }

        test("with no age counters there is nothing to pay, so it can stay") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Aboroth")
                .withCardOnBattlefield(1, "Solemnity")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Aboroth")!!) shouldBe 9
        }

        test("Doubling Season doubles the age counter but not the counters that pay") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Aboroth")
                .withCardOnBattlefield(2, "Doubling Season")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            // Two age counters, so two -1/-1 counters.
            game.state.projectedState.getPower(game.findPermanent("Aboroth")!!) shouldBe 7
        }
    }
}
