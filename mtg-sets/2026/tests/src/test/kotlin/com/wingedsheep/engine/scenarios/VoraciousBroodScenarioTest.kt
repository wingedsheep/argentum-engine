package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VoraciousBroodScenarioTest : ScenarioTestBase() {

    init {
        test("counts both creatures in one mill and ignores the land") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Voracious Brood")
                .withCardInHand(1, "Tome Scour")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(3) { withCardInLibrary(1, "Forest") } }
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Walking Corpse")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val brood = game.findPermanent("Voracious Brood")!!
            game.castSpellTargetingPlayer(1, "Tome Scour", 1).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(brood) shouldBe 3
        }

        test("enters with counters only for creature cards in your own graveyard") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Voracious Brood")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(2, "Walking Corpse")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Voracious Brood").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Voracious Brood")!!) shouldBe 2
        }
    }
}
