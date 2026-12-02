package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Jor Kadeen, the Prevailer — {3}{R}{W} 5/4 first strike.
 *
 * Metalcraft — Creatures you control get +3/+0 as long as you control three or more artifacts.
 */
class JorKadeenThePrevailerScenarioTest : ScenarioTestBase() {

    init {
        test("with three artifacts your creatures, Jor Kadeen included, get +3/+0 until one leaves") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Jor Kadeen, the Prevailer")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardInHand(1, "Shatter")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val jor = game.findPermanent("Jor Kadeen, the Prevailer")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val lions = game.findPermanent("Savannah Lions")!!
            val thopters = game.findPermanents("Ornithopter")

            val before = game.state.projectedState
            before.hasKeyword(jor, Keyword.FIRST_STRIKE) shouldBe true
            before.getPower(jor) shouldBe 8
            before.getToughness(jor) shouldBe 4
            before.getPower(bears) shouldBe 5
            before.getToughness(bears) shouldBe 2
            before.hasKeyword(bears, Keyword.FIRST_STRIKE) shouldBe false
            before.getPower(thopters[0]) shouldBe 3
            before.getPower(lions) shouldBe 1

            game.castSpell(1, "Shatter", thopters[0]).error shouldBe null
            game.resolveStack()

            game.findPermanents("Ornithopter").size shouldBe 2
            val after = game.state.projectedState
            after.getPower(jor) shouldBe 5
            after.getPower(bears) shouldBe 2
            after.getPower(thopters[1]) shouldBe 0
        }

        test("an opponent's artifacts don't count") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Jor Kadeen, the Prevailer")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Ornithopter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state.projectedState.getPower(game.findPermanent("Jor Kadeen, the Prevailer")!!) shouldBe 5
        }
    }
}
