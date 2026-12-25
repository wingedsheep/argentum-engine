package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class HarmonicConvergenceScenarioTest : ScenarioTestBase() {
    init {
        test("each enchantment goes on top of its owner's library, even one an opponent's creature wears") {
            val game = scenario().withPlayers()
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Island")
                .withCardOnBattlefield(1, "Aura Flux")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Cessation", "Grizzly Bears")
                .withCardOnBattlefield(2, "No Mercy")
                .withCardInHand(1, "Harmonic Convergence")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            fun top(player: com.wingedsheep.sdk.model.EntityId, n: Int) =
                game.state.getLibrary(player).take(n).map { game.state.getEntity(it)!!.get<CardComponent>()!!.name }

            game.castSpell(1, "Harmonic Convergence").error shouldBe null
            game.resolveStack()
            // Two of player 1's cards move at once, so they choose the order.
            game.getPendingDecision().shouldBeInstanceOf<ReorderLibraryDecision>().playerId shouldBe game.player1Id
            game.keepLibraryOrder().error shouldBe null
            game.resolveStack()

            top(game.player1Id, 3).take(2) shouldContainExactlyInAnyOrder listOf("Aura Flux", "Cessation")
            top(game.player2Id, 2) shouldContainExactly listOf("No Mercy", "Island")
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            // Neither Aura nor enchantment went to a graveyard, so Cessation doesn't trigger.
            game.isInHand(1, "Cessation") shouldBe false
        }
    }
}
