package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Verdant Embrace — enchanted creature gets +3/+3 and has "At the beginning of each upkeep, create a
 * 1/1 green Saproling creature token." The granted trigger is the creature's, so the creature's
 * controller makes the token — even on the opponent's upkeep, and even when the opponent owns the Aura.
 */
class VerdantEmbraceScenarioTest : ScenarioTestBase() {
    init {
        test("+3/+3, and the enchanted creature's controller gets a Saproling on every upkeep") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(2, "Verdant Embrace", "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 5
            game.state.projectedState.getToughness(bears) shouldBe 5

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val saprolings = game.findPermanents("Saproling Token")
            saprolings.size shouldBe 1
            game.state.projectedState.getController(saprolings.single()) shouldBe game.player1Id
        }
    }
}
