package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Blinding Souleater (NPH #131) — {3} Artifact Creature — Phyrexian Cleric, 1/3.
 *
 *   {W/P}, {T}: Tap target creature. ({W/P} can be paid with either {W} or 2 life.)
 */
class BlindingSouleaterScenarioTest : ScenarioTestBase() {
    init {
        context("Blinding Souleater") {
            test("paying {W} taps the target creature") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Blinding Souleater")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val souleater = game.findPermanent("Blinding Souleater")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Blinding Souleater")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(game.player1Id, souleater, abilityId, targets = listOf(ChosenTarget.Permanent(bears)))
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }

            test("with no white mana, 2 life pays the Phyrexian pip") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Blinding Souleater")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val souleater = game.findPermanent("Blinding Souleater")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Blinding Souleater")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(
                        game.player1Id, souleater, abilityId,
                        targets = listOf(ChosenTarget.Permanent(bears)),
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.WHITE)
                        )
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
                game.getLifeTotal(1) shouldBe 18
            }
        }
    }
}
