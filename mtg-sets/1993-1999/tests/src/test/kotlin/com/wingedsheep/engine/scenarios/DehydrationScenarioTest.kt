package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario test for Dehydration (Mercadian Masques #73) — {3}{U} Enchantment — Aura.
 *
 *   Enchant creature
 *   Enchanted creature doesn't untap during its controller's untap step.
 */
class DehydrationScenarioTest : ScenarioTestBase() {

    private fun TestGame.isTapped(id: EntityId): Boolean = state.getEntity(id)!!.has<TappedComponent>()

    init {
        context("Dehydration") {

            test("a tapped enchanted creature stays tapped through its controller's untap step") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Dehydration")
                    .withLandsOnBattlefield(1, "Island", 4)
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                    .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                    .apply {
                        repeat(6) {
                            withCardInLibrary(1, "Island")
                            withCardInLibrary(2, "Island")
                        }
                    }
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!

                val cast = game.castSpell(1, "Dehydration", bears)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isOnBattlefield("Dehydration") shouldBe true
                withClue("the enchanted creature has the doesn't-untap flag") {
                    game.state.projectedState.hasKeyword(bears, AbilityFlag.DOESNT_UNTAP) shouldBe true
                }
                withClue("the unenchanted creature does not") {
                    game.state.projectedState.hasKeyword(giant, AbilityFlag.DOESNT_UNTAP) shouldBe false
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.state.activePlayerId shouldBe game.player2Id

                withClue("the opponent's other tapped creature untapped normally") { game.isTapped(giant) shouldBe false }
                withClue("the enchanted creature stayed tapped") { game.isTapped(bears) shouldBe true }
            }
        }
    }
}
