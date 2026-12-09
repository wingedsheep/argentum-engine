package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Drain the Well (EVE #121) — {2}{B/G}{B/G} Sorcery.
 *
 *   Destroy target land. You gain 2 life.
 */
class DrainTheWellScenarioTest : ScenarioTestBase() {

    init {
        test("destroys the target land and its caster gains 2 life") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(2, "Forest", 1)
                .withCardInHand(1, "Drain the Well")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val forest = game.findPermanent("Forest")!!
            game.castSpell(1, "Drain the Well", forest).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Forest") shouldBe true
            game.getLifeTotal(1) shouldBe 22
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
