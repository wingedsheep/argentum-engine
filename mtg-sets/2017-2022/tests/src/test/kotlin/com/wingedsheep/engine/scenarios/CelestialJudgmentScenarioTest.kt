package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class CelestialJudgmentScenarioTest : ScenarioTestBase() {
    init {
        test("each power needs a survivor, including power granted by counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Celestial Judgment")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Runeclaw Bear")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val bear = game.findPermanent("Runeclaw Bear")!!
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }
            game.castSpell(1, "Celestial Judgment").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.minSelections shouldBe 2
            decision.cardInfo?.get(bears)?.power shouldBe 3
            game.selectCards(listOf(bears, bear)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Runeclaw Bear") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
