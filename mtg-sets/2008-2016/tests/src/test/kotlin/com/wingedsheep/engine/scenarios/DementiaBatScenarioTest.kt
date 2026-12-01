package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Dementia Bat (NPH #55) — {4}{B} Creature — Phyrexian Bat, 2/2.
 *
 *   Flying
 *   {4}{B}, Sacrifice this creature: Target player discards two cards.
 */
class DementiaBatScenarioTest : ScenarioTestBase() {
    init {
        context("Dementia Bat") {
            test("sacrificing it makes the target player discard two cards of their choice") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Dementia Bat")
                    .withLandsOnBattlefield(1, "Swamp", 5)
                    .withCardInHand(2, "Grizzly Bears")
                    .withCardInHand(2, "Hill Giant")
                    .withCardInHand(2, "Forest")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bat = game.findPermanent("Dementia Bat")!!
                val abilityId = cardRegistry.getCard("Dementia Bat")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(game.player1Id, bat, abilityId, targets = listOf(ChosenTarget.Player(game.player2Id)))
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                withClue("the Bat is sacrificed as a cost") { game.isInGraveyard(1, "Dementia Bat") shouldBe true }
                game.resolveStack()

                withClue("the target player chooses which two to discard") {
                    game.getPendingDecision()?.playerId shouldBe game.player2Id
                }
                val chosen = game.findCardsInHand(2, "Grizzly Bears") + game.findCardsInHand(2, "Hill Giant")
                game.selectCards(chosen).error shouldBe null
                game.resolveStack()

                game.handSize(2) shouldBe 1
                game.isInHand(2, "Forest") shouldBe true
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
        }
    }
}
