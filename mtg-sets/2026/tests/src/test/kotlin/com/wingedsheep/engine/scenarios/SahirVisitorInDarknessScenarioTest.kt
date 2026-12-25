package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SahirVisitorInDarknessScenarioTest : ScenarioTestBase() {

    init {
        test("the upkeep damage gives Sahir a single counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Sahir, Visitor in Darkness")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.state.projectedState.getPower(game.findPermanent("Sahir, Visitor in Darkness")!!) shouldBe 4
        }

        test("damage and direct life loss count together and two damage does not qualify") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Sahir, Visitor in Darkness")
                .withCardOnBattlefield(2, "Davvol, Evincar of Rath")
                .withCardInHand(2, "Shock")
                .withCardInHand(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withLandsOnBattlefield(2, "Forest", 2)
                .apply { repeat(4) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val sahir = game.findPermanent("Sahir, Visitor in Darkness")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            val before = game.librarySize(2)

            game.castSpellTargetingPlayer(2, "Shock", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(sahir) shouldBe 4
            game.librarySize(2) shouldBe before

            game.castSpell(2, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
            game.state.projectedState.getPower(sahir) shouldBe 5
            game.librarySize(2) shouldBe before - 1
        }
    }
}
