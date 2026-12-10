package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Lurebound Scarecrow (SHM) — "As this creature enters, choose a color. When you control no
 * permanents of the chosen color, sacrifice this creature."
 *
 * Covers the state trigger reading the color recorded as it entered: it stays while you control
 * a permanent of that color, is sacrificed when you don't (the colorless Scarecrow and colorless
 * lands don't count), and — per the 2008-05-01 ruling — never triggers when no color was chosen.
 */
class LureboundScarecrowScenarioTest : ScenarioTestBase() {

    private fun castScarecrowChoosing(color: Color): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Lurebound Scarecrow")
            .withLandsOnBattlefield(1, "Plains", 3)
            .withCardOnBattlefield(1, "Glory Seeker") // the only colored permanent: white
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        val cast = game.castSpell(1, "Lurebound Scarecrow")
        withClue("Casting Lurebound Scarecrow should succeed: ${cast.error}") {
            cast.error shouldBe null
        }
        game.resolveStack()
        val decision = game.state.pendingDecision
        withClue("Lurebound Scarecrow should ask for a color as it enters") {
            (decision is ChooseColorDecision) shouldBe true
        }
        game.submitDecision(ColorChosenResponse(decision!!.id, color))
        game.resolveStack()
        return game
    }

    init {
        context("Lurebound Scarecrow — sacrifice when you control no permanents of the chosen color") {

            test("stays while you control a permanent of the chosen color") {
                val game = castScarecrowChoosing(Color.WHITE)

                val scarecrow = game.findPermanent("Lurebound Scarecrow")!!
                game.state.getEntity(scarecrow)!!.chosenColor() shouldBe Color.WHITE

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("Glory Seeker is white, so the state trigger never fires") {
                    game.isOnBattlefield("Lurebound Scarecrow") shouldBe true
                }
            }

            test("is sacrificed when you control no permanent of the chosen color") {
                val game = castScarecrowChoosing(Color.GREEN)

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("No green permanents (the Scarecrow and Plains are colorless) — sacrificed") {
                    game.isOnBattlefield("Lurebound Scarecrow") shouldBe false
                    game.isInGraveyard(1, "Lurebound Scarecrow") shouldBe true
                }
            }

            test("never triggers when no color was chosen") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    // Put directly onto the battlefield: no as-it-enters choice was ever made.
                    .withCardOnBattlefield(1, "Lurebound Scarecrow")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("With no chosen color the trigger condition is undefined and never fires") {
                    game.isOnBattlefield("Lurebound Scarecrow") shouldBe true
                }
            }
        }
    }
}
