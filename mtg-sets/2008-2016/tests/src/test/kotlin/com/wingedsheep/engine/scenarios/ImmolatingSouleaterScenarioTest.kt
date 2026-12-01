package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Immolating Souleater (NPH #139) — {2} Artifact Creature — Phyrexian Dog, 1/1.
 *
 *   {R/P}: This creature gets +1/+0 until end of turn. ({R/P} can be paid with either {R} or 2 life.)
 */
class ImmolatingSouleaterScenarioTest : ScenarioTestBase() {
    init {
        context("Immolating Souleater") {
            test("pumps once with {R} and once with 2 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Immolating Souleater")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val souleater = game.findPermanent("Immolating Souleater")!!
                val abilityId = cardRegistry.getCard("Immolating Souleater")!!.activatedAbilities.single().id

                val withMana = game.execute(ActivateAbility(game.player1Id, souleater, abilityId))
                withClue("mana activation should succeed: ${withMana.error}") { withMana.error shouldBe null }
                game.resolveStack()
                game.getLifeTotal(1) shouldBe 20

                val withLife = game.execute(
                    ActivateAbility(
                        game.player1Id, souleater, abilityId,
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.RED)
                        )
                    )
                )
                withClue("life activation should succeed: ${withLife.error}") { withLife.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 18
                game.state.projectedState.getPower(souleater) shouldBe 3
                game.state.projectedState.getToughness(souleater) shouldBe 1
            }
        }
    }
}
