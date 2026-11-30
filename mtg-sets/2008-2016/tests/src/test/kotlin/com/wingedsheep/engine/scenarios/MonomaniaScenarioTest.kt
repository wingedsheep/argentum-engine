package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.m12.cards.Monomania
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Monomania (M12 #102, {3}{B}{B}, Sorcery).
 *
 *   Target player chooses a card in their hand and discards the rest.
 *
 * The keep-one choice belongs to the *targeted* player, and what is discarded is the remainder of
 * that choice — not a selected set. With a single card in hand nothing is discarded (2011-09-22
 * ruling).
 */
class MonomaniaScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(listOf(Monomania))

        test("the targeted player keeps the card they choose and discards the rest") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Monomania")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInHand(2, "Savannah Lions")
                .withCardInHand(2, "Centaur Courser")
                .withCardInHand(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Monomania", 2).error shouldBe null
            game.resolveStack()

            val decision = game.state.pendingDecision
            decision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("the targeted player makes the choice, not the caster") {
                decision.playerId shouldBe game.player2Id
            }
            game.selectCards(game.findCardsInHand(2, "Centaur Courser"))
            game.resolveStack()

            withClue("the chosen card stays in hand") {
                game.isInHand(2, "Centaur Courser") shouldBe true
                game.handSize(2) shouldBe 1
            }
            withClue("every other card was discarded") {
                game.isInGraveyard(2, "Savannah Lions") shouldBe true
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }
        }

        test("with a single card in hand nothing is discarded") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Monomania")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInHand(2, "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Monomania", 2).error shouldBe null
            game.resolveStack()

            withClue("the lone card is kept without a prompt") {
                (game.state.pendingDecision is SelectCardsDecision) shouldBe false
                game.isInHand(2, "Savannah Lions") shouldBe true
                game.graveyardSize(2) shouldBe 0
            }
        }
    }
}
