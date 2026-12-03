package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.ThroneOfGeth
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Throne of Geth (SOM #211) — {2} Artifact.
 *
 *   {T}, Sacrifice an artifact: Proliferate.
 */
class ThroneOfGethScenarioTest : ScenarioTestBase() {

    init {
        context("Throne of Geth") {
            test("sacrificing an artifact proliferates the chosen permanent's counters") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Throne of Geth")
                    .withCardOnBattlefield(1, "Darksteel Axe")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state = game.state.updateEntity(bears) {
                    it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 1))
                }
                val throne = game.findPermanent("Throne of Geth")!!
                val axe = game.findPermanent("Darksteel Axe")!!

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = throne,
                        abilityId = ThroneOfGeth.activatedAbilities.single().id,
                        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(axe))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                withClue("the artifact was sacrificed as the cost") { game.isInGraveyard(1, "Darksteel Axe") shouldBe true }
                game.resolveStack()

                game.selectCards(listOf(bears)).error shouldBe null
                game.resolveStack()

                game.state.getEntity(bears)!!.get<CountersComponent>()
                    ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            }
        }
    }
}
