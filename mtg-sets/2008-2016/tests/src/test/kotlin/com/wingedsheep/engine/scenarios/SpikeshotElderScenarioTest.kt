package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.SpikeshotElder
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Spikeshot Elder (SOM #104) — {R} Creature — Goblin Shaman 1/1.
 *
 *   {1}{R}{R}: This creature deals damage equal to its power to any target.
 */
class SpikeshotElderScenarioTest : ScenarioTestBase() {

    init {
        context("Spikeshot Elder") {
            test("deals damage equal to its current power to a player") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Spikeshot Elder")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val elder = game.findPermanent("Spikeshot Elder")!!
                game.state = game.state.updateEntity(elder) {
                    it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 2))
                }

                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = elder,
                        abilityId = SpikeshotElder.activatedAbilities.single().id,
                        targets = listOf(entityIdToChosenTarget(game.state, game.player2Id))
                    )
                ).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
