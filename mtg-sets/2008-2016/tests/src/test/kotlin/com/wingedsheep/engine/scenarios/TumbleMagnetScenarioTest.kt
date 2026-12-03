package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.TumbleMagnet
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Tumble Magnet (SOM #218) — {3} Artifact.
 *
 *   This artifact enters with three charge counters on it.
 *   {T}, Remove a charge counter from this artifact: Tap target artifact or creature.
 */
class TumbleMagnetScenarioTest : ScenarioTestBase() {

    init {
        context("Tumble Magnet") {
            test("enters with three charge counters; spending one taps a creature") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Tumble Magnet")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Tumble Magnet").error shouldBe null
                game.resolveStack()

                val magnet = game.findPermanent("Tumble Magnet")!!
                fun charge() = game.state.getEntity(magnet)!!.get<CountersComponent>()
                    ?.getCount(CounterType.CHARGE) ?: 0
                withClue("it entered with three charge counters") { charge() shouldBe 3 }

                val bears = game.findPermanent("Grizzly Bears")!!
                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = magnet,
                        abilityId = TumbleMagnet.activatedAbilities.single().id,
                        targets = listOf(entityIdToChosenTarget(game.state, bears))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                charge() shouldBe 2
                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            }
        }
    }
}
