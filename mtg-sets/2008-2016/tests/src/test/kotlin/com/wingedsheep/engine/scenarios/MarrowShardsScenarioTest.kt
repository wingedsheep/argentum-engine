package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Marrow Shards (NPH #15) — {W/P} Instant.
 *
 *   ({W/P} can be paid with either {W} or 2 life.)
 *   Marrow Shards deals 1 damage to each attacking creature.
 */
class MarrowShardsScenarioTest : ScenarioTestBase() {
    init {
        context("Marrow Shards") {
            test("paid with 2 life, it kills each attacking X/1 and spares non-attackers") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Savannah Lions", summoningSickness = false)
                    .withCardOnBattlefield(1, "Llanowar Elves", summoningSickness = false)
                    .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                    .withCardOnBattlefield(2, "Llanowar Elves")
                    .withCardInHand(2, "Marrow Shards")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()

                game.declareAttackers(mapOf("Savannah Lions" to 2, "Grizzly Bears" to 2)).error shouldBe null
                game.passPriority()
                withClue("defender gets priority in declare attackers") {
                    game.state.priorityPlayerId shouldBe game.player2Id
                }

                val shards = game.findCardsInHand(2, "Marrow Shards").single()
                val result = game.execute(
                    CastSpell(
                        playerId = game.player2Id,
                        cardId = shards,
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.WHITE)
                        )
                    )
                )
                withClue("cast should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 18
                withClue("attacking Lions die, attacking Bears survive with 1 damage") {
                    game.isInGraveyard(1, "Savannah Lions") shouldBe true
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                }
                withClue("non-attacking Elves on both sides survive") {
                    game.findAllPermanents("Llanowar Elves").size shouldBe 2
                }
            }
        }
    }
}
