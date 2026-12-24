package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SandScoutScenarioTest : ScenarioTestBase() {
    init {
        test("A player behind on lands can fetch a Desert tapped") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Sand Scout")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Mountain")
                .withCardInLibrary(1, "Desert")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sand Scout").error shouldBe null
            game.resolveStack()

            val desert = game.findCardsInLibrary(1, "Desert").singleOrNull()
            if (desert != null) game.selectCards(listOf(desert))
            game.resolveStack()
            val land = game.findPermanent("Desert")!!
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
        }
    }
}
