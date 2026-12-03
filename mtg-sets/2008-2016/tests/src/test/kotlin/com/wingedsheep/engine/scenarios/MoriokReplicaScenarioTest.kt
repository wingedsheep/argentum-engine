package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.MoriokReplica
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Moriok Replica (SOM #178, {3}, Artifact Creature — Warrior 2/2).
 *
 *   {1}{B}, Sacrifice this creature: You draw two cards and you lose 2 life.
 */
class MoriokReplicaScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing it draws two cards and costs 2 life") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Moriok Replica")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val handBefore = game.handSize(1)

            game.execute(
                ActivateAbility(game.player1Id, game.findPermanent("Moriok Replica")!!, MoriokReplica.activatedAbilities.single().id)
            ).error shouldBe null
            game.isInGraveyard(1, "Moriok Replica") shouldBe true
            game.resolveStack()

            game.handSize(1) shouldBe handBefore + 2
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
