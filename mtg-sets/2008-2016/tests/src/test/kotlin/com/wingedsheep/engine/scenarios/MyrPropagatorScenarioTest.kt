package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.MyrPropagator
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Myr Propagator (SOM #182, {3}, Artifact Creature — Myr 1/1).
 *
 *   {3}, {T}: Create a token that's a copy of this creature.
 */
class MyrPropagatorScenarioTest : ScenarioTestBase() {
    init {
        test("{3}, {T} creates a token copy of it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Myr Propagator")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val original = game.findPermanent("Myr Propagator")!!

            game.execute(
                ActivateAbility(game.player1Id, original, MyrPropagator.activatedAbilities.single().id)
            ).error shouldBe null
            game.resolveStack()

            val all = game.findPermanents("Myr Propagator")
            all.size shouldBe 2
            val copy = all.single { it != original }
            game.state.projectedState.getPower(copy) shouldBe 1
            game.state.projectedState.getToughness(copy) shouldBe 1
            game.state.projectedState.hasType(copy, "ARTIFACT") shouldBe true
            game.state.projectedState.isCreature(copy) shouldBe true
        }
    }
}
