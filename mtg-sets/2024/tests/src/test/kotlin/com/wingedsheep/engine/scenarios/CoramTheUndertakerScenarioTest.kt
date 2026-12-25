package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CoramTheUndertakerScenarioTest : ScenarioTestBase() {

    init {
        test("attack mills both players and changes the greatest creature power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Coram, the Undertaker")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInLibrary(2, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val coram = game.findPermanent("Coram, the Undertaker")!!
            game.state.projectedState.getPower(coram) shouldBe 2
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Coram, the Undertaker" to 2)).error shouldBe null

            game.resolveStack()
            game.isInGraveyard(1, "Island") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.state.projectedState.getPower(coram) shouldBe 3
        }
    }
}
