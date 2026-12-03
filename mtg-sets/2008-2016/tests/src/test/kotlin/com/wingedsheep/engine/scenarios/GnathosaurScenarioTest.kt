package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Gnathosaur (MBS #63) — {4}{R}{R} Creature — Dinosaur, 5/4.
 *
 * "Sacrifice an artifact: This creature gains trample until end of turn."
 */
class GnathosaurScenarioTest : ScenarioTestBase() {

    init {
        context("Gnathosaur") {
            test("sacrificing an artifact grants trample") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Gnathosaur")
                    .withCardOnBattlefield(1, "Memnite")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val dino = game.findPermanent("Gnathosaur")!!
                val memnite = game.findPermanent("Memnite")!!
                val ability = cardRegistry.getCard("Gnathosaur")!!.activatedAbilities.first().id

                game.state.projectedState.hasKeyword(dino, Keyword.TRAMPLE) shouldBe false
                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = dino,
                        abilityId = ability,
                        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(memnite))
                    )
                ).error shouldBe null
                game.resolveStack()

                withClue("Memnite was sacrificed and Gnathosaur has trample") {
                    game.isInGraveyard(1, "Memnite") shouldBe true
                    game.state.projectedState.hasKeyword(dino, Keyword.TRAMPLE) shouldBe true
                }
            }

            test("a non-artifact can't pay the cost") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Gnathosaur")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val dino = game.findPermanent("Gnathosaur")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val ability = cardRegistry.getCard("Gnathosaur")!!.activatedAbilities.first().id

                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = dino,
                        abilityId = ability,
                        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears))
                    )
                ).error shouldNotBe null
            }
        }
    }
}
