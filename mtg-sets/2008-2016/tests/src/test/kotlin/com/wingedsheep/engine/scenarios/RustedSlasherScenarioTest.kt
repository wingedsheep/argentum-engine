package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rusted Slasher (MBS #128) — {4} Artifact Creature — Phyrexian Horror, 4/1.
 *
 * "Sacrifice an artifact: Regenerate this creature."
 */
class RustedSlasherScenarioTest : ScenarioTestBase() {

    init {
        context("Rusted Slasher") {
            test("sacrificing an artifact shields it from lethal damage") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Rusted Slasher")
                    .withCardOnBattlefield(1, "Ornithopter")
                    .withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val slasher = game.findPermanent("Rusted Slasher")!!
                val ornithopter = game.findPermanent("Ornithopter")!!
                val ability = cardRegistry.getCard("Rusted Slasher")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = slasher,
                        abilityId = ability,
                        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(ornithopter))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()
                game.isInGraveyard(1, "Ornithopter") shouldBe true

                game.castSpell(1, "Shock", slasher).error shouldBe null
                game.resolveStack()

                withClue("the regeneration shield replaced the destruction") {
                    game.isOnBattlefield("Rusted Slasher") shouldBe true
                    game.state.getEntity(slasher)!!.has<TappedComponent>() shouldBe true
                }
            }
        }
    }
}
