package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Insatiable Souleater (NPH #140) — {4} Artifact Creature — Phyrexian Beast, 5/1.
 *
 *   {G/P}: This creature gains trample until end of turn. ({G/P} can be paid with either {G} or 2 life.)
 */
class InsatiableSouleaterScenarioTest : ScenarioTestBase() {
    init {
        context("Insatiable Souleater") {
            test("paying 2 life grants trample") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Insatiable Souleater")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val souleater = game.findPermanent("Insatiable Souleater")!!
                val abilityId = cardRegistry.getCard("Insatiable Souleater")!!.activatedAbilities.single().id
                game.state.projectedState.hasKeyword(souleater, Keyword.TRAMPLE) shouldBe false

                val result = game.execute(
                    ActivateAbility(
                        game.player1Id, souleater, abilityId,
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.GREEN)
                        )
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 18
                game.state.projectedState.hasKeyword(souleater, Keyword.TRAMPLE) shouldBe true
            }
        }
    }
}
