package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Soul Reap (EVE #44) — {1}{B} Sorcery.
 *
 *   Destroy target nongreen creature. Its controller loses 3 life if you've cast another black
 *   spell this turn.
 *
 * The point of the test is "another": Soul Reap's own cast must not satisfy the life-loss rider,
 * and the rider hits the destroyed creature's controller, not the caster.
 */
class SoulReapScenarioTest : ScenarioTestBase() {

    init {
        test("Soul Reap alone destroys the creature without the life loss") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Soul Reap")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(2, "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val lions = game.findPermanent("Savannah Lions")!!
            game.castSpell(1, "Soul Reap", lions).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            withClue("no other black spell this turn, so no life is lost") {
                game.getLifeTotal(2) shouldBe 20
                game.getLifeTotal(1) shouldBe 20
            }
        }

        test("after another black spell, the creature's controller loses 3 life") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Typhoid Rats")
                .withCardInHand(1, "Soul Reap")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(2, "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Typhoid Rats").error shouldBe null
            game.resolveStack()

            val lions = game.findPermanent("Savannah Lions")!!
            game.castSpell(1, "Soul Reap", lions).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            withClue("Typhoid Rats was another black spell, so the Lions' controller loses 3") {
                game.getLifeTotal(2) shouldBe 17
                game.getLifeTotal(1) shouldBe 20
            }
        }

        test("cannot target a green creature") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Soul Reap")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            (game.castSpell(1, "Soul Reap", bears).error != null) shouldBe true
        }
    }
}
