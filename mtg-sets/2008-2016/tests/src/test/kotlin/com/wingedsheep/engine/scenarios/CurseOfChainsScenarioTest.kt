package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Curse of Chains (SHM #139) — {1}{W/U} Enchantment — Aura.
 * "Enchant creature
 *  At the beginning of each upkeep, tap enchanted creature."
 */
class CurseOfChainsScenarioTest : ScenarioTestBase() {

    init {
        fun game(activePlayer: Int, bearsTapped: Boolean): TestGame {
            var builder = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = bearsTapped)
                .withCardAttachedTo(1, "Curse of Chains", "Grizzly Bears")
                .withActivePlayer(activePlayer)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(5) { builder = builder.withCardInLibrary(1, "Island") }
            repeat(5) { builder = builder.withCardInLibrary(2, "Island") }
            return builder.build()
        }

        fun TestGame.bearsTapped() =
            state.getEntity(findPermanent("Grizzly Bears")!!)?.get<TappedComponent>() != null

        test("the enchanted creature untaps in its controller's untap step, then is tapped in that upkeep") {
            val game = game(activePlayer = 1, bearsTapped = true)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.bearsTapped() shouldBe true
        }

        test("it also triggers on the Aura controller's own upkeep") {
            val game = game(activePlayer = 2, bearsTapped = false)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.bearsTapped() shouldBe true
        }
    }
}
