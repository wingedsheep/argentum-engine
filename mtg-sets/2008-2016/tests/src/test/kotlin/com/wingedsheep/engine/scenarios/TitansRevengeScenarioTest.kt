package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.TitansRevenge
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Titan's Revenge (MOR #110) — "{X}{R}{R} Sorcery. Titan's Revenge deals X damage to any target.
 * Clash with an opponent. If you win, return Titan's Revenge to its owner's hand."
 *
 * X damage lands either way; winning the clash moves the resolving spell from the stack to its
 * owner's hand, losing leaves it to go to the graveyard as normal.
 */
class TitansRevengeScenarioTest : FunSpec({

    val Boulder = com.wingedsheep.sdk.dsl.card("Clash Boulder") {
        manaCost = "{5}"; typeLine = "Artifact"; oracleText = ""
    }
    val Pebble = com.wingedsheep.sdk.dsl.card("Clash Pebble") {
        manaCost = "{0}"; typeLine = "Artifact"; oracleText = ""
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(TitansRevenge, Boulder, Pebble))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castRevenge(x: Int, target: EntityId) {
        val cardId = putCardInHand(player1, "Titan's Revenge")
        giveMana(player1, Color.RED, x + 2)
        castXSpell(player1, cardId, x, listOf(target))
        bothPass()
        // Clash: keep each revealed card where it is.
        repeat(4) {
            val decision = pendingDecision as? SelectCardsDecision ?: return
            submitDecision(decision.playerId, CardsSelectedResponse(decision.id, emptyList()))
        }
    }

    fun GameTestDriver.handNames(): List<String?> = getHand(player1).map { getCardName(it) }

    test("winning the clash deals X damage and returns Titan's Revenge to its owner's hand") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Clash Boulder")
        d.putCardOnTopOfLibrary(d.player2, "Clash Pebble")

        d.castRevenge(3, d.player2)

        d.getLifeTotal(d.player2) shouldBe 17
        withClue("the spell went from the stack to hand as part of its resolution") {
            d.handNames() shouldContain "Titan's Revenge"
            d.getGraveyardCardNames(d.player1) shouldNotContain "Titan's Revenge"
        }
        d.assertStackSize(0)
    }

    test("losing the clash still deals X damage to a creature and the spell goes to the graveyard") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Clash Pebble")
        d.putCardOnTopOfLibrary(d.player2, "Clash Boulder")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")

        d.castRevenge(2, bears)

        d.assertInGraveyard(d.player2, "Grizzly Bears")
        withClue("no win, no return") {
            d.handNames() shouldNotContain "Titan's Revenge"
            d.assertInGraveyard(d.player1, "Titan's Revenge")
        }
    }
})
