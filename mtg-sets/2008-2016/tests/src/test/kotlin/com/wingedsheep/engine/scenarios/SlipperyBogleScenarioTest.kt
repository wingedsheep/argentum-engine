package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Slippery Bogle (EVE #160) — {G/U} Creature — Beast 1/1.
 *
 *   Hexproof
 *
 * The opponent's spells can't target it; its controller's can.
 */
class SlipperyBogleScenarioTest : ScenarioTestBase() {

    init {
        test("the opponent can't target Slippery Bogle") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Slippery Bogle")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInHand(2, "Shock")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            withClue("Shock can't target an opponent's hexproof creature") {
                game.castSpell(2, "Shock", game.findPermanent("Slippery Bogle")!!).error shouldNotBe null
            }
        }

        test("its controller can target Slippery Bogle") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Slippery Bogle")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Giant Growth")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bogle = game.findPermanent("Slippery Bogle")!!
            game.castSpell(1, "Giant Growth", bogle).error shouldBe null
            game.resolveStack()

            withClue("Giant Growth resolved on the Bogle") {
                game.state.projectedState.getPower(bogle) shouldBe 4
            }
        }
    }
}
