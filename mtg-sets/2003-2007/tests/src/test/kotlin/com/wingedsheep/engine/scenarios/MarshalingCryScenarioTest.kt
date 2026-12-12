package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Marshaling Cry — Cast once from hand and once more from the graveyard. */
class MarshalingCryScenarioTest : ScenarioTestBase() {

    init {
        test("it pumps only your creatures, and flashback exiles it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Marshaling Cry")
                .withLandsOnBattlefield(1, "Plains", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Marshaling Cry").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 3
            game.state.projectedState.hasKeyword(bears, Keyword.VIGILANCE) shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
            game.castSpellFromGraveyard(1, "Marshaling Cry").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.isInExile(1, "Marshaling Cry") shouldBe true
        }
    }
}
