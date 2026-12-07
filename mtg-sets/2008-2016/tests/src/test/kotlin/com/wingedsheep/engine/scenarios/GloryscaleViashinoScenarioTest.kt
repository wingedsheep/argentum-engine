package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Gloryscale Viashino (Alara Reborn #120) — {1}{R}{G}{W} Creature — Lizard Soldier 3/3.
 *
 * "Whenever you cast a multicolored spell, this creature gets +3/+3 until end of turn."
 */
class GloryscaleViashinoScenarioTest : ScenarioTestBase() {

    init {
        test("a multicolored spell pumps it +3/+3; a monocolored one doesn't") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Gloryscale Viashino")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Lightning Helix")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val viashino = game.findPermanent("Gloryscale Viashino")!!

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            withClue("Lightning Bolt is monocolored — no trigger") {
                game.state.projectedState.getPower(viashino) shouldBe 3
            }

            game.castSpell(1, "Lightning Helix", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            withClue("Lightning Helix is red and white — +3/+3") {
                game.state.projectedState.getPower(viashino) shouldBe 6
                game.state.projectedState.getToughness(viashino) shouldBe 6
            }
        }
    }
}
