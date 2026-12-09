package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Soot Imp (EVE #43) — {1}{B}{B} Creature — Imp 1/1.
 *
 *   Flying
 *   Whenever a player casts a nonblack spell, that player loses 1 life.
 */
class SootImpScenarioTest : ScenarioTestBase() {

    init {
        test("an opponent casting a nonblack spell loses 1 life; a black spell costs nothing") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Soot Imp")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Dark Ritual")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withLandsOnBattlefield(2, "Swamp", 1)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ritual = game.castSpell(2, "Dark Ritual")
            withClue("ritual cast: ${ritual.error}") { ritual.error shouldBe null }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20

            val bears = game.castSpell(2, "Grizzly Bears")
            withClue("bears cast: ${bears.error}") { bears.error shouldBe null }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
        }

        test("a black-green hybrid spell is black, so it is not a nonblack spell") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Soot Imp")
                .withCardInHand(2, "Creakwood Liege")
                .withLandsOnBattlefield(2, "Swamp", 4)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpell(2, "Creakwood Liege")
            withClue("cast: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
        }

        test("it hits its own controller too") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Soot Imp")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpell(1, "Grizzly Bears")
            withClue("cast: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
