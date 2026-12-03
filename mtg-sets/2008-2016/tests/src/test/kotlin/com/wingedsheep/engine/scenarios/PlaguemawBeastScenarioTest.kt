package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Plaguemaw Beast (MBS #87) — {3}{G}{G} Creature — Phyrexian Beast, 4/3.
 *
 * "{T}, Sacrifice a creature: Proliferate."
 */
class PlaguemawBeastScenarioTest : ScenarioTestBase() {

    init {
        context("Plaguemaw Beast") {
            test("sacrificing a creature proliferates the chosen permanent's counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Plaguemaw Beast")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val giant = game.findPermanent("Hill Giant")!!
                game.state = game.state.updateEntity(giant) { container ->
                    container.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 1))
                }
                val beast = game.findPermanent("Plaguemaw Beast")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val ability = cardRegistry.getCard("Plaguemaw Beast")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = beast,
                        abilityId = ability,
                        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                withClue("the creature was sacrificed as the cost") {
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                }
                game.resolveStack()

                game.selectCards(listOf(giant)).error shouldBe null
                game.resolveStack()

                withClue("proliferate added a second +1/+1 counter") {
                    game.state.getEntity(giant)!!.get<CountersComponent>()
                        ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
                }
            }
        }
    }
}
