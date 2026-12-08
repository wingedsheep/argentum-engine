package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Exploding Borders — {2}{R}{G} Sorcery
 * "Domain — Search your library for a basic land card, put that card onto the battlefield tapped,
 * then shuffle. Exploding Borders deals X damage to target player or planeswalker, where X is the
 * number of basic land types among lands you control."
 *
 * X is counted after the search (2009-02-01 ruling), so a land of a new basic type found by the
 * spell adds to the damage; the spell still deals damage when nothing is found.
 */
class ExplodingBordersScenarioTest : ScenarioTestBase() {

    private fun game(vararg library: String) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Exploding Borders")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withLandsOnBattlefield(1, "Forest", 2)
        .apply { library.forEach { withCardInLibrary(1, it) } }
        .withActivePlayer(1)
        .withPriorityPlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("the fetched land enters tapped and counts toward X") {
            val g = game("Island", "Grizzly Bears")

            g.castSpellTargetingPlayer(1, "Exploding Borders", 2).error shouldBe null
            g.resolveStack()

            val decision = g.getPendingDecision()
            (decision is SelectCardsDecision) shouldBe true
            withClue("only basic lands are searchable") {
                (decision as SelectCardsDecision).options
                    .contains(g.findCardsInLibrary(1, "Grizzly Bears").first()) shouldBe false
            }
            g.selectCards(listOf(g.findCardsInLibrary(1, "Island").first())).error shouldBe null
            g.resolveStack()

            withClue("the Island entered the battlefield tapped") {
                g.isOnBattlefield("Island") shouldBe true
                (g.state.getEntity(g.findPermanent("Island")!!)?.has<TappedComponent>() ?: false) shouldBe true
            }
            withClue("Mountain, Forest and the new Island make X = 3") {
                g.getLifeTotal(2) shouldBe 17
            }
        }

        test("still deals damage when no land is found") {
            val g = game("Grizzly Bears")

            g.castSpellTargetingPlayer(1, "Exploding Borders", 2).error shouldBe null
            g.resolveStack()

            var guard = 0
            while (g.getPendingDecision() is SelectCardsDecision && guard++ < 4) {
                g.skipSelection()
                g.resolveStack()
            }

            withClue("Mountain and Forest make X = 2") {
                g.getLifeTotal(2) shouldBe 18
            }
        }
    }
}
