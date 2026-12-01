package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Moltensteel Dragon (NPH #88) — {4}{R/P}{R/P} Artifact Creature — Phyrexian Dragon, 4/4.
 *
 *   ({R/P} can be paid with either {R} or 2 life.)
 *   Flying
 *   {R/P}: This creature gets +1/+0 until end of turn.
 */
class MoltensteelDragonScenarioTest : ScenarioTestBase() {
    init {
        context("Moltensteel Dragon") {
            test("cast for four generic mana and 4 life; it flies") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Moltensteel Dragon")
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val dragonCard = game.findCardsInHand(1, "Moltensteel Dragon").single()
                val result = game.execute(
                    CastSpell(
                        playerId = game.player1Id,
                        cardId = dragonCard,
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = game.findAllPermanents("Swamp"),
                            phyrexianLifePayments = listOf(Color.RED, Color.RED)
                        )
                    )
                )
                withClue("cast should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                val dragon = game.findPermanent("Moltensteel Dragon")!!
                game.getLifeTotal(1) shouldBe 16
                game.state.projectedState.hasKeyword(dragon, Keyword.FLYING) shouldBe true
            }

            test("2 life gives it +1/+0") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Moltensteel Dragon")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val dragon = game.findPermanent("Moltensteel Dragon")!!
                val abilityId = cardRegistry.getCard("Moltensteel Dragon")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(
                        game.player1Id, dragon, abilityId,
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.RED)
                        )
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 18
                game.state.projectedState.getPower(dragon) shouldBe 5
                game.state.projectedState.getToughness(dragon) shouldBe 4
            }
        }
    }
}
