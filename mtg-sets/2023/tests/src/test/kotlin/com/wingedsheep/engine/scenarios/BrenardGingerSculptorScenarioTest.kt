package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BrenardGingerSculptorScenarioTest : ScenarioTestBase() {

    init {
        test("exiling a fallen creature makes a buffed artifact Food Golem copy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Brenard, Ginger Sculptor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val original = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Murder", original).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            val copy = game.state.getBattlefield().single { game.state.projectedState.hasSubtype(it, "Food") }
            game.state.projectedState.hasSubtype(copy, "Golem") shouldBe true
            game.state.projectedState.hasSubtype(copy, "Bear") shouldBe true
            game.state.projectedState.hasKeyword(copy, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.getPower(copy) shouldBe 3
        }
    }
}
