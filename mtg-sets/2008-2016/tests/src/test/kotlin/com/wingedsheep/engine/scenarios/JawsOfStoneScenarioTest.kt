package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Jaws of Stone (SHM #97) — "deals X damage divided as you choose among any number of targets,
 * where X is the number of Mountains you control as you cast this spell."
 *
 * X counts Mountains only (not other lands), is frozen at cast, and is divided among players and
 * permanents alike, each target assigned at least 1.
 */
class JawsOfStoneScenarioTest : ScenarioTestBase() {

    init {
        context("Jaws of Stone") {

            // Six Mountains and a Forest: X = 6.
            fun board() = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Jaws of Stone")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            test("X Mountains' worth of damage is divided between a player and a creature") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.execute(
                    CastSpell(
                        game.player1Id,
                        game.findCardsInHand(1, "Jaws of Stone").single(),
                        listOf(ChosenTarget.Player(game.player2Id), ChosenTarget.Permanent(bears)),
                        damageDistribution = mapOf(game.player2Id to 4, bears to 2)
                    )
                ).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 16
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }

            test("the Forest doesn't count — a division of seven is rejected") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!

                withClue("X is 6 Mountains, not 7 lands") {
                    game.execute(
                        CastSpell(
                            game.player1Id,
                            game.findCardsInHand(1, "Jaws of Stone").single(),
                            listOf(ChosenTarget.Player(game.player2Id), ChosenTarget.Permanent(bears)),
                            damageDistribution = mapOf(game.player2Id to 5, bears to 2)
                        )
                    ).error shouldNotBe null
                }
            }
        }
    }
}
