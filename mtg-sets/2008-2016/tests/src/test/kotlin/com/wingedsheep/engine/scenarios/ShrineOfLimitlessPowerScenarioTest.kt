package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Shrine of Limitless Power (NPH #154) — {3} Artifact.
 *
 *   {4}, {T}, Sacrifice this artifact: Target player discards a card for each charge counter on
 *   this artifact.
 *
 * The Shrine is sacrificed as a cost, so the discard count must come from its last-known charge
 * counters.
 */
class ShrineOfLimitlessPowerScenarioTest : ScenarioTestBase() {
    init {
        test("target player discards one card per last-known charge counter") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Shrine of Limitless Power")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Centaur Courser")
                .withCardInHand(2, "Hill Giant")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val shrine = game.findPermanent("Shrine of Limitless Power")!!
            game.state = game.state.updateEntity(shrine) { c ->
                c.with(CountersComponent().withAdded(CounterType.CHARGE, 2))
            }

            val abilityId = cardRegistry.getCard("Shrine of Limitless Power")!!.activatedAbilities.single().id
            val result = game.execute(
                ActivateAbility(game.player1Id, shrine, abilityId, targets = listOf(ChosenTarget.Player(game.player2Id)))
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.isInGraveyard(1, "Shrine of Limitless Power") shouldBe true
            game.resolveStack()

            val discard = game.getPendingDecision()
            withClue("the targeted player chooses two of their three cards to discard") {
                (discard is SelectCardsDecision) shouldBe true
                discard!!.playerId shouldBe game.player2Id
            }
            game.selectCards((discard as SelectCardsDecision).options.take(2)).error shouldBe null
            game.resolveStack()

            withClue("two cards discarded, one left in hand") {
                game.handSize(2) shouldBe 1
                game.graveyardSize(2) shouldBe 2
            }
        }
    }
}
