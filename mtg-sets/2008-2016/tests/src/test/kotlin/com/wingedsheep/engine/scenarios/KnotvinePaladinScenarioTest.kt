package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Knotvine Paladin (ARB) — whenever it attacks, it gets +1/+1 until end of turn for each untapped
 * creature you control, counted as the trigger resolves (after attackers have tapped).
 */
class KnotvinePaladinScenarioTest : ScenarioTestBase() {
    init {
        test("counts untapped creatures you control at resolution, after attackers tapped") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Knotvine Paladin")
                .withCardOnBattlefield(1, "Serra Angel")      // attacks, vigilance keeps it untapped
                .withCardOnBattlefield(1, "Hill Giant")       // attacks and taps
                .withCardOnBattlefield(1, "Grizzly Bears")    // stays home untapped
                .withCardOnBattlefield(1, "Craw Wurm", tapped = true)
                .withCardOnBattlefield(2, "Llanowar Elves")   // opponent's untapped creature doesn't count
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val paladin = game.findPermanent("Knotvine Paladin")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(
                mapOf("Knotvine Paladin" to 2, "Serra Angel" to 2, "Hill Giant" to 2)
            ).error shouldBe null
            game.resolveStack()

            // Untapped: Serra Angel (vigilance) + the Bears left home = 2. The Paladin itself,
            // the attacking Hill Giant, the tapped Wurm and the opponent's Elves don't count.
            game.state.projectedState.getPower(paladin) shouldBe 4
            game.state.projectedState.getToughness(paladin) shouldBe 4
        }
    }
}
