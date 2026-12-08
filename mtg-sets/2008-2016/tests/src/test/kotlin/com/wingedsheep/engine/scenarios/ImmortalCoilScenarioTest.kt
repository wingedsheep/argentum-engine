package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Immortal Coil (ALA #79).
 *
 * "{T}, Exile two cards from your graveyard: Draw a card.
 *  If damage would be dealt to you, prevent that damage. Exile a card from your graveyard for each
 *  1 damage prevented this way.
 *  When there are no cards in your graveyard, you lose the game."
 */
class ImmortalCoilScenarioTest : ScenarioTestBase() {
    init {
        fun opponentsTurn(graveyard: Int): ScenarioBuilder {
            var builder = scenario().withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Immortal Coil")
                .withActivePlayer(2).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(graveyard) { builder = builder.withCardInGraveyard(1, "Forest") }
            repeat(3) { builder = builder.withCardInLibrary(1, "Swamp") }
            repeat(3) { builder = builder.withCardInLibrary(2, "Mountain") }
            return builder
        }

        test("burn is prevented and its controller chooses one graveyard card per point to exile") {
            val game = opponentsTurn(graveyard = 5)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1).build()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()

            withClue("3 damage prevented — choose exactly 3 of the 5 graveyard cards") {
                game.hasPendingDecision() shouldBe true
                game.selectCards(game.state.getGraveyard(game.player1Id).take(3)).error shouldBe null
            }
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
            game.graveyardSize(1) shouldBe 2
            game.state.getExile(game.player1Id).size shouldBe 3
            game.state.gameOver shouldBe false
        }

        test("combat damage is prevented too") {
            val game = opponentsTurn(graveyard = 3)
                .withCardOnBattlefield(2, "Grizzly Bears").build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(1) shouldBe 20
            game.graveyardSize(1) shouldBe 1
            game.state.getExile(game.player1Id).size shouldBe 2
            game.state.gameOver shouldBe false
        }

        test("more damage than graveyard cards: all is prevented, the graveyard empties, and you lose") {
            val game = opponentsTurn(graveyard = 2)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1).build()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()

            withClue("all 3 damage prevented although only 2 cards could be exiled (2008-10-01 ruling)") {
                game.getLifeTotal(1) shouldBe 20
                game.graveyardSize(1) shouldBe 0
                game.state.getExile(game.player1Id).size shouldBe 2
            }
            withClue("the empty graveyard triggers the loss, which happens on resolution") {
                game.state.gameOver shouldBe true
                game.state.winnerId shouldBe game.player2Id
            }
        }

        test("the activated ability exiles two graveyard cards as its cost and draws a card") {
            var builder = scenario().withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Immortal Coil")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(3) { builder = builder.withCardInLibrary(1, "Swamp") }
            repeat(3) { builder = builder.withCardInLibrary(2, "Mountain") }
            val game = builder.build()

            val handBefore = game.handSize(1)
            val paid = game.state.getGraveyard(game.player1Id).take(2)
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Immortal Coil")!!,
                cardRegistry.getCard("Immortal Coil")!!.activatedAbilities.single().id,
                costPayment = AdditionalCostPayment(exiledCards = paid),
            )).error shouldBe null

            withClue("the cost exiled exactly the two chosen cards") {
                game.graveyardSize(1) shouldBe 1
                game.state.getExile(game.player1Id).toSet() shouldBe paid.toSet()
            }
            game.resolveStack()

            game.handSize(1) shouldBe handBefore + 1
            game.state.gameOver shouldBe false
        }
    }
}
