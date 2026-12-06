package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Guul Draz Specter (ZEN #92) — {2}{B}{B} Creature — Specter 2/2.
 * "Flying. This creature gets +3/+3 as long as an opponent has no cards in hand.
 *  Whenever this creature deals combat damage to a player, that player discards a card."
 *
 * The +3/+3 reads the fewest cards in any opponent's hand, re-binding "you" per opponent inside a
 * static condition — proves it reads the opponent's hand (not the controller's) and turns on the
 * moment its own discard trigger empties that hand.
 */
class GuulDrazSpecterScenarioTest : ScenarioTestBase() {

    init {
        test("an opponent with an empty hand makes it 5/5") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Guul Draz Specter")
                .withCardInHand(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val specter = game.findPermanent("Guul Draz Specter")!!
            game.state.projectedState.getPower(specter) shouldBe 5
            game.state.projectedState.getToughness(specter) shouldBe 5
        }

        test("your own empty hand doesn't count — it stays 2/2 while the opponent holds a card") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Guul Draz Specter")
                .withCardInHand(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val specter = game.findPermanent("Guul Draz Specter")!!
            game.state.projectedState.getPower(specter) shouldBe 2
            game.state.projectedState.getToughness(specter) shouldBe 2
        }

        test("combat damage makes the player discard, and the emptied hand turns on the bonus") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Guul Draz Specter", summoningSickness = false)
                .withCardInHand(2, "Forest")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val specter = game.findPermanent("Guul Draz Specter")!!
            game.state.projectedState.getPower(specter) shouldBe 2

            game.declareAttackers(mapOf("Guul Draz Specter" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            if (game.state.pendingDecision != null) {
                game.selectCards(game.findCardsInHand(2, "Forest"))
                game.resolveStack()
            }

            game.getLifeTotal(2) shouldBe 18
            withClue("the opponent discarded their only card") {
                game.handSize(2) shouldBe 0
                game.findCardsInGraveyard(2, "Forest").size shouldBe 1
            }
            withClue("an opponent now has no cards in hand") {
                game.state.projectedState.getPower(specter) shouldBe 5
                game.state.projectedState.getToughness(specter) shouldBe 5
            }
        }
    }
}
