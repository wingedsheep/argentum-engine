package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.pcy.cards.SpiketailHatchling
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Scenario tests for Spiketail Hatchling (Prophecy #49).
 *
 * Oracle: "Flying / Sacrifice this creature: Counter target spell unless its controller pays {1}."
 */
class SpiketailHatchlingScenarioTest : ScenarioTestBase() {

    private val abilityId = SpiketailHatchling.activatedAbilities.first().id

    init {
        context("Spiketail Hatchling — sacrifice: counter target spell unless its controller pays {1}") {

            /** Player 2 casts Grizzly Bears with [forests] Forests; priority passes to player 1. */
            fun bearsOnTheStack(forests: Int): Pair<TestGame, EntityId> {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Spiketail Hatchling")
                    .withCardInHand(2, "Grizzly Bears")
                    .withLandsOnBattlefield(2, "Forest", forests)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(2, "Grizzly Bears").error shouldBe null
                game.autoPayIfAsked()
                val spell = game.state.stack.single { id ->
                    game.state.getEntity(id)?.get<CardComponent>()?.name == "Grizzly Bears"
                }
                game.passPriority().error shouldBe null
                return game to spell
            }

            test("sacrificing it counters a spell whose controller can't pay") {
                val (game, spell) = bearsOnTheStack(forests = 2)

                game.activate(spell).error shouldBe null
                withClue("the sacrifice is the cost, paid on activation") {
                    game.isInGraveyard(1, "Spiketail Hatchling") shouldBe true
                }
                game.resolveStack()
                if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(false)
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }

            test("paying {1} lets the spell resolve") {
                val (game, spell) = bearsOnTheStack(forests = 3)

                game.activate(spell).error shouldBe null
                game.resolveStack()
                val ask = game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                withClue("the spell's controller decides whether to pay") {
                    ask.playerId shouldBe game.player2Id
                }
                game.answerYesNo(true)
                game.autoPayIfAsked()
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }
        }
    }

    private fun TestGame.activate(spell: EntityId) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Spiketail Hatchling")!!,
            abilityId = abilityId,
            targets = listOf(ChosenTarget.Spell(spell))
        )
    )

    private fun TestGame.autoPayIfAsked() {
        while (getPendingDecision() is SelectManaSourcesDecision) {
            submitManaSourcesAutoPay()
        }
    }
}
