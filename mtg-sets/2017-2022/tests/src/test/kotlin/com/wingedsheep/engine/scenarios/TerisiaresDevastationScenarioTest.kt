package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TerisiaresDevastationScenarioTest : ScenarioTestBase() {
    init {
        test("new tapped Powerstones count toward the penalty") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Terisiare's Devastation")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Terisiare's Devastation", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            val stones = game.findPermanents("Powerstone")
            stones.size shouldBe 2
            stones.all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
