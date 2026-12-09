package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.AltarGolem
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Altar Golem (EVE #166) — {7} Artifact Creature — Golem * / *.
 *
 *   Trample
 *   Altar Golem's power and toughness are each equal to the number of creatures on the battlefield.
 *   This creature doesn't untap during your untap step.
 *   Tap five untapped creatures you control: Untap this creature.
 *
 * Pins the characteristic-defining P/T (counting both players' creatures, itself included) and the
 * tap-five-creatures untap ability.
 */
class AltarGolemScenarioTest : ScenarioTestBase() {

    private val untapAbilityId = AltarGolem.activatedAbilities.first().id

    init {
        test("power and toughness count every creature on the battlefield") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Altar Golem")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Wind Drake")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val golem = game.findPermanent("Altar Golem")!!
            game.state.projectedState.getPower(golem) shouldBe 4
            game.state.projectedState.getToughness(golem) shouldBe 4
        }

        test("tapping five untapped creatures you control untaps it") {
            val builder = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Altar Golem", tapped = true)
            repeat(5) { builder.withCardOnBattlefield(1, "Grizzly Bears") }
            val game = builder
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val golem = game.findPermanent("Altar Golem")!!
            val bears = game.findPermanents("Grizzly Bears")
            bears.size shouldBe 5

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = golem,
                    abilityId = untapAbilityId,
                    costPayment = AdditionalCostPayment(tappedPermanents = bears),
                )
            ).error shouldBe null
            game.resolveStack()

            withClue("the five creatures were tapped to pay the cost") {
                bears.all { game.state.getEntity(it)?.has<TappedComponent>() == true } shouldBe true
            }
            withClue("the Golem untapped") {
                game.state.getEntity(golem)?.has<TappedComponent>() shouldBe false
            }
        }
    }
}
