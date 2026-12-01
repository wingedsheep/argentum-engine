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
 * Mutagenic Growth (NPH #116) — {G/P} Instant.
 *
 *   ({G/P} can be paid with either {G} or 2 life.)
 *   Target creature gets +2/+2 until end of turn.
 */
class MutagenicGrowthScenarioTest : ScenarioTestBase() {
    init {
        context("Mutagenic Growth") {
            test("cast for 2 life with no lands, the target creature gets +2/+2") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Mutagenic Growth")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                val growth = game.findCardsInHand(1, "Mutagenic Growth").single()

                val result = game.execute(
                    CastSpell(
                        playerId = game.player1Id,
                        cardId = growth,
                        targets = listOf(ChosenTarget.Permanent(bears)),
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.GREEN)
                        )
                    )
                )
                withClue("cast should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 18
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 4
            }
        }
    }
}
