package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Swell of Courage (MOR #26) — Reinforce X from hand: the X announced while activating reaches the
 * resolving effect as the counter count, and the card is discarded as part of the cost.
 */
class SwellOfCourageScenarioTest : ScenarioTestBase() {

    private fun reinforceAbilityId() = cardRegistry.getCard("Swell of Courage")!!
        .activatedAbilities.first { it.activateFromZone == Zone.HAND }.id

    init {
        context("Swell of Courage") {

            test("Reinforce X = 3 discards it and puts three +1/+1 counters on the target") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Swell of Courage")
                    .withLandsOnBattlefield(1, "Plains", 5)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val handCard = game.findCardsInHand(1, "Swell of Courage").first()

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = handCard,
                        abilityId = reinforceAbilityId(),
                        targets = listOf(ChosenTarget.Permanent(bears)),
                        xValue = 3,
                    )
                )
                withClue("{X}{W}{W} with X = 3 is payable from five Plains: ${result.error}") {
                    result.error shouldBe null
                }
                withClue("X = 3 costs five mana") {
                    game.findAllPermanents("Plains").count {
                        game.state.getEntity(it)?.has<TappedComponent>() == true
                    } shouldBe 5
                }
                withClue("Swell of Courage was discarded as a cost") {
                    game.isInGraveyard(1, "Swell of Courage") shouldBe true
                }
                game.resolveStack()

                val counters = game.state.getEntity(bears)?.get<CountersComponent>()
                    ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
                withClue("X = 3 puts three +1/+1 counters on the target") { counters shouldBe 3 }
                withClue("a 2/2 with three counters is a 5/5") {
                    game.state.projectedState.getPower(bears) shouldBe 5
                    game.state.projectedState.getToughness(bears) shouldBe 5
                }
            }
        }
    }
}
