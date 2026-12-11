package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.ReleaseTheAnts
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Release the Ants (MOR #98) — "Release the Ants deals 1 damage to any target. Clash with an
 * opponent. If you win, return Release the Ants to its owner's hand."
 *
 * Damage lands either way; winning the clash moves the resolving spell from the stack to its
 * owner's hand, losing leaves it to go to the graveyard as normal.
 */
class ReleaseTheAntsScenarioTest : FunSpec({

    val Boulder = com.wingedsheep.sdk.dsl.card("Clash Boulder") {
        manaCost = "{5}"; typeLine = "Artifact"; oracleText = ""
    }
    val Pebble = com.wingedsheep.sdk.dsl.card("Clash Pebble") {
        manaCost = "{0}"; typeLine = "Artifact"; oracleText = ""
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ReleaseTheAnts, Boulder, Pebble))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castAntsAtOpponent() {
        val cardId = putCardInHand(player1, "Release the Ants")
        giveMana(player1, Color.RED, 2)
        castSpellWithTargets(player1, cardId, listOf(ChosenTarget.Player(player2)))
        bothPass()
        // Clash: keep each revealed card where it is.
        repeat(4) {
            val decision = pendingDecision as? SelectCardsDecision ?: return
            submitDecision(decision.playerId, CardsSelectedResponse(decision.id, emptyList()))
        }
    }

    fun GameTestDriver.handNames(): List<String?> = getHand(player1).map { getCardName(it) }

    test("winning the clash deals 1 damage and returns Release the Ants to its owner's hand") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Clash Boulder")
        d.putCardOnTopOfLibrary(d.player2, "Clash Pebble")

        d.castAntsAtOpponent()

        d.getLifeTotal(d.player2) shouldBe 19
        withClue("the spell went from the stack to hand as part of its resolution") {
            d.handNames() shouldContain "Release the Ants"
            d.getGraveyardCardNames(d.player1) shouldNotContain "Release the Ants"
        }
        d.assertStackSize(0)
    }

    test("losing the clash still deals 1 damage and the spell goes to the graveyard") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Clash Pebble")
        d.putCardOnTopOfLibrary(d.player2, "Clash Boulder")

        d.castAntsAtOpponent()

        d.getLifeTotal(d.player2) shouldBe 19
        withClue("no win, no return") {
            d.handNames() shouldNotContain "Release the Ants"
            d.assertInGraveyard(d.player1, "Release the Ants")
        }
    }
})
