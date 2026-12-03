package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Shrine of Piercing Vision (NPH #156) — {2} Artifact.
 *
 *   {T}, Sacrifice this artifact: Look at the top X cards of your library, where X is the number of
 *   charge counters on this artifact. Put one of those cards into your hand and the rest on the
 *   bottom of your library in any order.
 *
 * The Shrine is sacrificed as a cost, so X must come from its last-known charge counters.
 */
class ShrineOfPiercingVisionScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificed Shrine looks at as many cards as its last-known charge counters") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Shrine of Piercing Vision")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Centaur Courser")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Raging Goblin")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val shrine = game.findPermanent("Shrine of Piercing Vision")!!
            game.state = game.state.updateEntity(shrine) { c ->
                c.with(CountersComponent().withAdded(CounterType.CHARGE, 3))
            }
            val handBefore = game.handSize(1)

            val abilityId = cardRegistry.getCard("Shrine of Piercing Vision")!!.activatedAbilities.single().id
            val result = game.execute(ActivateAbility(game.player1Id, shrine, abilityId))
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.isInGraveyard(1, "Shrine of Piercing Vision") shouldBe true
            game.resolveStack()

            val look = game.getPendingDecision()
            withClue("X = 3 last-known charge counters: a choice among the top three cards") {
                (look is SelectCardsDecision) shouldBe true
                (look as SelectCardsDecision).options.size shouldBe 3
            }
            val kept = (look as SelectCardsDecision).options.first()
            game.selectCards(listOf(kept)).error shouldBe null

            val order = game.getPendingDecision()
            if (order is ReorderLibraryDecision) {
                withClue("the two cards not kept are ordered onto the bottom") { order.cards.size shouldBe 2 }
                game.submitDecision(OrderedResponse(order.id, order.cards)).error shouldBe null
            }
            game.resolveStack()

            withClue("the kept card went to hand; the other three stay in the library") {
                game.state.getHand(game.player1Id).contains(kept) shouldBe true
                game.handSize(1) shouldBe handBefore + 1
                game.librarySize(1) shouldBe 3
            }
        }
    }
}
