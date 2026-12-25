package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GlacialPlatingScenarioTest : ScenarioTestBase() {
    init {
        fun upkeep(land: String) = scenario().withPlayers()
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardAttachedTo(1, "Glacial Plating", "Grizzly Bears")
            .withLandsOnBattlefield(1, land, 2)
            .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
            .withActivePlayer(2)
            .inPhase(Phase.ENDING, Step.END)
            .build().apply {
                val aura = findPermanent("Glacial Plating")!!
                state = state.updateEntity(aura) { it.with(CountersComponent().withAdded(CounterType.AGE, 1)) }
                passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                resolveStack()
            }

        test("paying {S}{S} keeps it, and the creature gets +3/+3 for each of the two age counters") {
            val game = upkeep("Snow-Covered Plains")
            game.answerYesNo(true).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 8
            game.state.projectedState.getToughness(bears) shouldBe 8
        }

        test("without snow mana it is sacrificed and the bonus ends") {
            val game = upkeep("Plains")
            game.isInGraveyard(1, "Glacial Plating") shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
