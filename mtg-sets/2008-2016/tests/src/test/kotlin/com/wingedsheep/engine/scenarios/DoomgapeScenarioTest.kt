package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Doomgape (EVE #120).
 *
 *   At the beginning of your upkeep, sacrifice a creature. You gain life equal to that creature's
 *   toughness.
 *
 * The life gain reads the *chosen* creature's toughness (not its power) from the sacrifice
 * snapshot after it has left the battlefield, and Doomgape must eat itself when it is your only
 * creature.
 */
class DoomgapeScenarioTest : ScenarioTestBase() {

    init {
        context("Doomgape") {

            fun board(vararg others: String): TestGame {
                var builder = scenario()
                    .withPlayers("Doomgape", "Opponent")
                    .withCardOnBattlefield(1, "Doomgape")
                    .withCardInLibrary(1, "Swamp")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(2)
                    .inPhase(Phase.ENDING, Step.END)
                others.forEach { builder = builder.withCardOnBattlefield(1, it) }
                return builder.build()
            }

            test("you choose the creature and gain life equal to its toughness") {
                val game = board("Craw Wurm")
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()

                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<SelectCardsDecision>()
                val wurm = decision.options.first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == "Craw Wurm"
                }
                game.selectCards(listOf(wurm))
                game.resolveStack()

                game.findCardsInGraveyard(1, "Craw Wurm").size shouldBe 1
                game.isOnBattlefield("Doomgape") shouldBe true
                // Craw Wurm is 6/4: toughness, not power.
                game.getLifeTotal(1) shouldBe 24
            }

            test("with no other creature, Doomgape sacrifices itself and you gain 10") {
                val game = board()
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()

                game.findCardsInGraveyard(1, "Doomgape").size shouldBe 1
                game.getLifeTotal(1) shouldBe 30
            }
        }
    }
}
