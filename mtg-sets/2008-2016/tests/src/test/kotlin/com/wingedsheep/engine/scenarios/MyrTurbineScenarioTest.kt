package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Myr Turbine (MBS #117) — {5} Artifact.
 *
 * "{T}: Create a 1/1 colorless Myr artifact creature token.
 *  {T}, Tap five untapped Myr you control: Search your library for a Myr creature card, put it onto
 *  the battlefield, then shuffle."
 */
class MyrTurbineScenarioTest : ScenarioTestBase() {

    private fun board(myrCount: Int): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Myr Turbine")
            .withCardInLibrary(1, "Gold Myr")
            .withCardInLibrary(1, "Grizzly Bears")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(myrCount) { builder.withCardOnBattlefield(1, "Silver Myr") }
        return builder.build()
    }

    init {
        context("Myr Turbine") {
            test("tapping it creates a 1/1 colorless Myr artifact token") {
                val game = board(0)
                val turbine = game.findPermanent("Myr Turbine")!!
                val ability = cardRegistry.getCard("Myr Turbine")!!.activatedAbilities[0].id

                game.execute(ActivateAbility(game.player1Id, turbine, ability)).error shouldBe null
                game.resolveStack()

                val tokens = game.findPermanents("Myr Token")
                tokens.size shouldBe 1
                game.state.projectedState.getPower(tokens.single()) shouldBe 1
                game.state.projectedState.getToughness(tokens.single()) shouldBe 1
            }

            test("tapping five Myr fetches a Myr creature card onto the battlefield") {
                val game = board(5)
                val turbine = game.findPermanent("Myr Turbine")!!
                val myr = game.findPermanents("Silver Myr")
                val ability = cardRegistry.getCard("Myr Turbine")!!.activatedAbilities[1].id

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = turbine,
                        abilityId = ability,
                        costPayment = AdditionalCostPayment(tappedPermanents = myr)
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                withClue("all five Myr were tapped to pay the cost") {
                    myr.all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
                }
                game.resolveStack()

                val goldMyr = game.findCardsInLibrary(1, "Gold Myr").single()
                game.selectCards(listOf(goldMyr)).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Gold Myr") shouldBe true
                withClue("non-Myr cards stay in the library") {
                    game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
                }
            }

            test("four Myr can't pay the five-Myr cost") {
                val game = board(4)
                val turbine = game.findPermanent("Myr Turbine")!!
                val ability = cardRegistry.getCard("Myr Turbine")!!.activatedAbilities[1].id

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = turbine,
                        abilityId = ability,
                        costPayment = AdditionalCostPayment(tappedPermanents = game.findPermanents("Silver Myr"))
                    )
                )
                result.error shouldNotBe null
                game.isOnBattlefield("Gold Myr") shouldBe false
            }
        }
    }
}
