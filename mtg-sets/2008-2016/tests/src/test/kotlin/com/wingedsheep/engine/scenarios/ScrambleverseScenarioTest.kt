package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scrambleverse — "For each nonland permanent, choose a player at random. Then each player gains
 * control of each permanent for which they were chosen. Untap those permanents."
 *
 * The draws are random, so each seed asserts the invariants: lands never change hands and stay as
 * they were (the caster's Mountains stay tapped), every nonland permanent ends untapped under some
 * player. Across the seeds a creature must both change hands and stay put, so the draw is per
 * permanent and can pick its current controller.
 */
class ScrambleverseScenarioTest : ScenarioTestBase() {

    private val nonland = listOf("Grizzly Bears", "Hill Giant", "Centaur Courser", "Savannah Lions")

    init {
        context("Scrambleverse") {

            test("each nonland permanent goes to a random player and untaps; lands are untouched") {
                var sawMoved = false
                var sawKept = false
                listOf(1L, 7L, 42L, 1234L, 99L).forEach { seed ->
                    val game = scenario()
                        .withRngSeed(seed)
                        .withPlayers("Player1", "Player2")
                        .withCardInHand(1, "Scrambleverse")
                        .withLandsOnBattlefield(1, "Mountain", 8)
                        .withLandsOnBattlefield(2, "Forest", 2)
                        .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                        .withCardOnBattlefield(1, "Hill Giant")
                        .withCardOnBattlefield(2, "Centaur Courser", tapped = true)
                        .withCardOnBattlefield(2, "Savannah Lions")
                        .withActivePlayer(1)
                        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                        .build()

                    val originalController = nonland.associateWith { name ->
                        game.state.projectedState.getController(game.findPermanent(name)!!)
                    }

                    game.castSpell(1, "Scrambleverse").error shouldBe null
                    game.resolveStack()

                    withClue("seed $seed: Scrambleverse resolved to the graveyard") {
                        game.isInGraveyard(1, "Scrambleverse") shouldBe true
                    }
                    withClue("seed $seed: lands keep their controller and tapped state") {
                        game.findPermanents("Mountain").forEach { id ->
                            game.state.projectedState.getController(id) shouldBe game.player1Id
                            game.state.getEntity(id)?.has<TappedComponent>() shouldBe true
                        }
                        game.findPermanents("Forest").forEach { id ->
                            game.state.projectedState.getController(id) shouldBe game.player2Id
                        }
                    }
                    nonland.forEach { name ->
                        val id = game.findPermanent(name)!!
                        val controller = game.state.projectedState.getController(id)
                        withClue("seed $seed: $name is untapped under one of the players") {
                            game.state.getEntity(id)?.has<TappedComponent>() shouldBe false
                            (controller == game.player1Id || controller == game.player2Id) shouldBe true
                        }
                        if (controller == originalController[name]) sawKept = true else sawMoved = true
                    }
                }
                withClue("across seeds, some permanents change hands and some stay with their controller") {
                    sawMoved shouldBe true
                    sawKept shouldBe true
                }
            }
        }
    }
}
