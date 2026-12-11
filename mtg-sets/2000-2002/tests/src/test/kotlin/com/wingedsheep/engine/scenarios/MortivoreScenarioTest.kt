package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mortivore (ODY #152) — {2}{B}{B} Creature — Lhurgoyf, * / *.
 *
 * "Mortivore's power and toughness are each equal to the number of creature cards in all
 *  graveyards. {B}: Regenerate this creature."
 *
 * Covers the characteristic-defining P/T counting creature cards in *every* graveyard (noncreature
 * cards don't count) and the {B} regeneration shield surviving a destroy spell.
 */
class MortivoreScenarioTest : ScenarioTestBase() {

    init {
        context("Mortivore") {

            test("power and toughness count creature cards in all graveyards") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Mortivore")
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withCardInGraveyard(2, "Centaur Courser")
                    .withCardInGraveyard(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val mortivore = game.findPermanent("Mortivore")!!
                withClue("Three creature cards across both graveyards; the Forest doesn't count") {
                    game.state.projectedState.getPower(mortivore) shouldBe 3
                    game.state.projectedState.getToughness(mortivore) shouldBe 3
                }
            }

            test("{B}: Regenerate saves it from a destroy spell") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Mortivore")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withCardInHand(1, "Murder")
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val mortivore = game.findPermanent("Mortivore")!!
                val regenId = cardRegistry.getCard("Mortivore")!!.script.activatedAbilities[0].id
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = mortivore, abilityId = regenId)
                ).error shouldBe null
                game.resolveStack()

                game.castSpell(1, "Murder", mortivore).error shouldBe null
                game.resolveStack()

                withClue("Regenerated: still on the battlefield, tapped") {
                    game.isOnBattlefield("Mortivore") shouldBe true
                    game.state.getEntity(mortivore)?.has<TappedComponent>() shouldBe true
                }
            }
        }
    }
}
