package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArcticNishobaScenarioTest : ScenarioTestBase() {
    init {
        fun upkeep() = scenario().withPlayers()
            .withCardOnBattlefield(1, "Arctic Nishoba")
            .withLandsOnBattlefield(1, "Plains", 1)
            .withLandsOnBattlefield(1, "Forest", 1)
            .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
            .withActivePlayer(2)
            .inPhase(Phase.ENDING, Step.END)
            .build().apply {
                val cat = findPermanent("Arctic Nishoba")!!
                state = state.updateEntity(cat) { it.with(CountersComponent().withAdded(CounterType.AGE, 1)) }
                passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                resolveStack()
            }

        test("{G}{W} pays for two age counters") {
            val game = upkeep()
            game.answerYesNo(true).error shouldBe null
            game.isOnBattlefield("Arctic Nishoba") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("sacrificed unpaid, it gains 2 life for each age counter, the new one included") {
            val game = upkeep()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Arctic Nishoba") shouldBe true
            game.getLifeTotal(1) shouldBe 24
        }
    }
}
