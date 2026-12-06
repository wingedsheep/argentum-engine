package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Necrotic Plague — {2}{B}{B} Enchantment — Aura. Enchant creature.
 * Enchanted creature has "At the beginning of your upkeep, sacrifice this creature."
 * When enchanted creature dies, its controller chooses target creature one of their opponents
 * controls. Return this card from its owner's graveyard to the battlefield attached to that creature.
 *
 * Rulings pinned: the sacrifice happens on the enchanted creature's controller's upkeep; the dead
 * creature's controller picks the target among their opponents' creatures; the Aura returns under
 * the dies trigger's controller (the Aura's controller); with no legal target it stays in the graveyard.
 */
class NecroticPlagueScenarioTest : ScenarioTestBase() {

    /**
     * Player 1's Necrotic Plague enchants Player 2's Hill Giant. Player 1 is in their end step, so
     * passing reaches Player 2's upkeep, where the granted trigger sacrifices the Giant.
     */
    private fun sacrificeGiant(extra: ScenarioBuilder.() -> ScenarioBuilder = { this }): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardAttachedTo(1, "Necrotic Plague", "Hill Giant")
            .extra()
            .apply { repeat(3) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Swamp") } }
            .withActivePlayer(1)
            .inPhase(Phase.ENDING, Step.END)
            .build()
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.state.activePlayerId shouldBe game.player2Id
        game.resolveStack()
        withClue("the granted upkeep trigger sacrificed the Giant") {
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
        return game
    }

    init {
        context("Necrotic Plague") {
            test("the dead creature's controller targets an opponent's creature; the Aura returns under its controller") {
                val game = sacrificeGiant {
                    withCardOnBattlefield(1, "Grizzly Bears").withCardOnBattlefield(2, "Savannah Lions")
                }
                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseTargetsDecision>()
                withClue("the Giant's controller chooses, not the Aura's controller") {
                    decision.playerId shouldBe game.player2Id
                }
                withClue("only creatures the chooser's opponents control are legal") {
                    decision.legalTargets[0]!! shouldContainExactlyInAnyOrder
                        listOf(game.findPermanent("Grizzly Bears")!!)
                }

                val bears = game.findPermanent("Grizzly Bears")!!
                game.selectTargets(listOf(bears))
                game.resolveStack()

                val plague = game.findPermanent("Necrotic Plague")!!
                game.state.getEntity(plague)?.get<AttachedToComponent>()?.targetId shouldBe bears
                withClue("the trigger's controller returns it under their control") {
                    game.state.projectedState.getController(plague) shouldBe game.player1Id
                }

                // Player 1's next upkeep: the Bears now carry the sacrifice trigger.
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.activePlayerId shouldBe game.player1Id
                game.resolveStack()
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }

            test("with no creature an opponent of the dead creature's controller controls, it stays in the graveyard") {
                val game = sacrificeGiant { withCardOnBattlefield(2, "Savannah Lions") }
                game.hasPendingDecision() shouldBe false
                game.resolveStack()
                game.isInGraveyard(1, "Necrotic Plague") shouldBe true
                game.isOnBattlefield("Savannah Lions") shouldBe true
            }
        }
    }
}
