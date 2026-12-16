package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CantCastSpellsComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe

/**
 * Oriss, Samite Guardian (FUT #28).
 *
 * Grandeur — Discard another card named Oriss, Samite Guardian: Target player can't cast spells
 * this turn, and creatures that player controls can't attack this turn.
 *
 * The attack restriction is scoped to the *targeted* player's creatures — the first card to pair
 * [com.wingedsheep.sdk.dsl.Effects.CantAttackGroup] with a target-player controller filter, which
 * the resolution baker pins to the chosen player.
 */
class OrissSamiteGuardianScenarioTest : ScenarioTestBase() {

    private val grandeurId = cardRegistry.getCard("Oriss, Samite Guardian")!!.activatedAbilities[1].id

    init {
        context("Oriss, Samite Guardian — Grandeur") {

            test("targeted player can't cast spells and only their creatures can't attack") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Oriss, Samite Guardian", summoningSickness = false)
                    .withCardInHand(1, "Oriss, Samite Guardian")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val oriss = game.findPermanent("Oriss, Samite Guardian")!!
                val orissInHand = game.state.getHand(game.player1Id).first { id ->
                    game.state.getEntity(id)?.get<CardComponent>()?.name == "Oriss, Samite Guardian"
                }

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = oriss,
                        abilityId = grandeurId,
                        targets = listOf(ChosenTarget.Player(game.player2Id)),
                        costPayment = AdditionalCostPayment(discardedCards = listOf(orissInHand)),
                    )
                )
                withClue("Grandeur activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.isInGraveyard(1, "Oriss, Samite Guardian").shouldBeTrue()
                game.isOnBattlefield("Oriss, Samite Guardian").shouldBeTrue()

                game.state.getEntity(game.player2Id)?.has<CantCastSpellsComponent>() shouldBe true
                game.state.getEntity(game.player1Id)?.has<CantCastSpellsComponent>() shouldBe false

                val bears = game.findPermanent("Grizzly Bears")!!
                val lions = game.findPermanent("Savannah Lions")!!
                withClue("the targeted player's creature can't attack") {
                    game.state.projectedState.cantAttack(bears) shouldBe true
                }
                withClue("the activator's creature is unaffected") {
                    game.state.projectedState.cantAttack(lions) shouldBe false
                }
            }

            test("Grandeur is unaffordable without another Oriss in hand") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Oriss, Samite Guardian", summoningSickness = false)
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val oriss = game.findPermanent("Oriss, Samite Guardian")!!
                val grandeur = game.getLegalActions(1).firstOrNull { la ->
                    val a = la.action
                    a is ActivateAbility && a.sourceId == oriss && a.abilityId == grandeurId
                }
                (grandeur?.isAffordable ?: false).shouldBeFalse()
            }
        }
    }
}
