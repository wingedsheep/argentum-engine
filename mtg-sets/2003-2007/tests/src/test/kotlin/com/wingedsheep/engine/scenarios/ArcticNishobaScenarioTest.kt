package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArcticNishobaScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificed unpaid, it gains 2 life for each age counter, the new one included") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arctic Nishoba")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
                .withActivePlayer(2)
                .inPhase(Phase.ENDING, Step.END)
                .build()
            val cat = game.findPermanent("Arctic Nishoba")!!
            game.state = game.state.updateEntity(cat) { it.with(CountersComponent().withAdded(CounterType.AGE, 1)) }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Arctic Nishoba") shouldBe true
            game.getLifeTotal(1) shouldBe 24
        }
    }
}
