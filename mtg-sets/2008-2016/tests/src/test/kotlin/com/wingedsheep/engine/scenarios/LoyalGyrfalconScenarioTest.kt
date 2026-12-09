package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Loyal Gyrfalcon (EVE #11) — {3}{W} Creature — Bird 3/3.
 *
 *   Defender, flying
 *   Whenever you cast a white spell, this creature loses defender until end of turn.
 */
class LoyalGyrfalconScenarioTest : ScenarioTestBase() {

    init {
        test("with defender it can't attack") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Loyal Gyrfalcon")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Loyal Gyrfalcon" to 2)).error shouldNotBe null
        }

        test("casting a white spell removes defender so it can attack") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Loyal Gyrfalcon")
                .withCardInHand(1, "Savannah Lions")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val falcon = game.findPermanent("Loyal Gyrfalcon")!!

            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()

            withClue("the white spell's trigger strips defender; flying stays") {
                game.state.projectedState.hasKeyword(falcon, Keyword.DEFENDER) shouldBe false
                game.state.projectedState.hasKeyword(falcon, Keyword.FLYING) shouldBe true
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Loyal Gyrfalcon" to 2)).error shouldBe null
        }

        test("a nonwhite spell doesn't remove defender") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Loyal Gyrfalcon")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val falcon = game.findPermanent("Loyal Gyrfalcon")!!

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(falcon, Keyword.DEFENDER) shouldBe true
        }
    }
}
