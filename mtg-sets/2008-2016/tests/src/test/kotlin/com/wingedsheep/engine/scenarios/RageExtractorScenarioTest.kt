package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rage Extractor (NPH #91) — {4}{R/P} Artifact.
 *
 *   Whenever you cast a spell with {H} in its mana cost, this artifact deals damage equal to that
 *   spell's mana value to any target.
 *
 * Ruling: the trigger checks for any Phyrexian symbol "regardless of that symbol's color or how
 * the cost was paid", and each Phyrexian symbol counts 1 toward mana value.
 */
class RageExtractorScenarioTest : ScenarioTestBase() {
    init {
        context("Rage Extractor") {
            test("a Phyrexian spell paid with life still triggers, for its mana value") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Rage Extractor")
                    .withCardInHand(1, "Gut Shot")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val gutShot = game.findCardsInHand(1, "Gut Shot").single()

                val cast = game.execute(
                    CastSpell(
                        playerId = game.player1Id,
                        cardId = gutShot,
                        targets = listOf(ChosenTarget.Player(game.player2Id)),
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.RED)
                        )
                    )
                )
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                withClue("Rage Extractor's trigger asks for a target") { game.hasPendingDecision() shouldBe true }
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 18
                // 1 from Rage Extractor (Gut Shot's mana value) + 1 from Gut Shot.
                game.getLifeTotal(2) shouldBe 18
            }

            test("mana value counts every symbol — a second Rage Extractor deals 5") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Rage Extractor")
                    .withCardInHand(1, "Rage Extractor")
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Rage Extractor").error shouldBe null
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 15
                game.findAllPermanents("Rage Extractor").size shouldBe 2
            }

            test("a spell without a Phyrexian symbol doesn't trigger") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Rage Extractor")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                game.hasPendingDecision() shouldBe false
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
            }

            test("an opponent's Phyrexian spell doesn't trigger it") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Rage Extractor")
                    .withCardInHand(2, "Gut Shot")
                    .withActivePlayer(1)
                    .withPriorityPlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val gutShot = game.findCardsInHand(2, "Gut Shot").single()

                game.execute(
                    CastSpell(
                        playerId = game.player2Id,
                        cardId = gutShot,
                        targets = listOf(ChosenTarget.Player(game.player1Id)),
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.RED)
                        )
                    )
                ).error shouldBe null
                game.hasPendingDecision() shouldBe false
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 19
                game.getLifeTotal(2) shouldBe 18
            }
        }
    }
}
