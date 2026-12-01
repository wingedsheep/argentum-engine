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
 * Trespassing Souleater (NPH #163) — {3} Artifact Creature — Phyrexian Construct, 2/2.
 *
 *   {U/P}: This creature can't be blocked this turn. ({U/P} can be paid with either {U} or 2 life.)
 */
class TrespassingSouleaterScenarioTest : ScenarioTestBase() {
    init {
        context("Trespassing Souleater") {
            test("paying 2 life makes it unblockable this turn") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Trespassing Souleater", summoningSickness = false)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val souleater = game.findPermanent("Trespassing Souleater")!!
                val abilityId = cardRegistry.getCard("Trespassing Souleater")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(
                        game.player1Id, souleater, abilityId,
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.BLUE)
                        )
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()
                game.getLifeTotal(1) shouldBe 18

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Trespassing Souleater" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                withClue("the Bears can't block it") {
                    (game.declareBlockers(mapOf("Grizzly Bears" to listOf("Trespassing Souleater"))).error != null) shouldBe true
                }
            }
        }
    }
}
