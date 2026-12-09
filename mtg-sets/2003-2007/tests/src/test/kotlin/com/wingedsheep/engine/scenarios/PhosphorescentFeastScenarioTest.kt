package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Phosphorescent Feast (FUT #149, reprinted in EVE) — {2}{G}{G}{G} Sorcery.
 *
 *   Chroma — Reveal any number of cards in your hand. You gain 2 life for each green mana symbol
 *   in those cards' mana costs.
 */
class PhosphorescentFeastScenarioTest : ScenarioTestBase() {

    private fun feastGame() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Phosphorescent Feast")
        .withCardInHand(1, "Creakwood Liege")   // {1}{B/G}{B/G}{B/G}: 3 green (hybrid)
        .withCardInHand(1, "Giant Growth")      // {G}: 1
        .withCardInHand(1, "Lightning Bolt")    // {R}: 0
        .withLandsOnBattlefield(1, "Forest", 5)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("gains 2 life per green pip among the revealed cards, hybrid included") {
            val game = feastGame()
            val cast = game.castSpell(1, "Phosphorescent Feast")
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("any card in hand may be revealed, not just green ones") {
                decision.options.size shouldBe 3
            }
            val revealed = game.findCardsInHand(1, "Creakwood Liege") +
                game.findCardsInHand(1, "Giant Growth") +
                game.findCardsInHand(1, "Lightning Bolt")
            game.selectCards(revealed).error shouldBe null

            game.getLifeTotal(1) shouldBe 28
            withClue("revealed cards stay in hand") { game.handSize(1) shouldBe 3 }
        }

        test("counts only the cards actually revealed") {
            val game = feastGame()
            game.castSpell(1, "Phosphorescent Feast").error shouldBe null
            game.resolveStack()

            game.selectCards(game.findCardsInHand(1, "Giant Growth")).error shouldBe null
            game.getLifeTotal(1) shouldBe 22
        }

        test("revealing nothing gains no life") {
            val game = feastGame()
            game.castSpell(1, "Phosphorescent Feast").error shouldBe null
            game.resolveStack()

            game.selectCards(emptyList()).error shouldBe null
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
