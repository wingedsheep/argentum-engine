package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Phyrexia's Core (NPH #165) — Land.
 *
 *   {T}: Add {C}.
 *   {1}, {T}, Sacrifice an artifact: You gain 1 life.
 */
class PhyrexiasCoreScenarioTest : ScenarioTestBase() {
    init {
        context("Phyrexia's Core") {
            test("sacrificing an artifact gains 1 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Phyrexia's Core")
                    .withCardOnBattlefield(1, "Ornithopter")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val core = game.findPermanent("Phyrexia's Core")!!
                val thopter = game.findPermanent("Ornithopter")!!
                val abilityId = cardRegistry.getCard("Phyrexia's Core")!!.activatedAbilities[1].id

                val result = game.execute(
                    ActivateAbility(
                        game.player1Id, core, abilityId,
                        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(thopter))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.isInGraveyard(1, "Ornithopter") shouldBe true
                game.getLifeTotal(1) shouldBe 21
            }
        }
    }
}
