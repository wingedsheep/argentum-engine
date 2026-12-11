package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.RedeemTheLost
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Redeem the Lost (MOR #21) — "Target creature you control gains protection from the color of your
 * choice until end of turn. Clash with an opponent. If you win, return Redeem the Lost to its owner's
 * hand."
 *
 * The first clash spell that returns *itself*: winning moves the resolving spell from the stack to
 * its owner's hand (it never touches the graveyard); losing leaves it to go to the graveyard as
 * normal. The protection is granted either way.
 */
class RedeemTheLostScenarioTest : FunSpec({

    val Boulder = com.wingedsheep.sdk.dsl.card("Clash Boulder") {
        manaCost = "{5}"; typeLine = "Artifact"; oracleText = ""
    }
    val Pebble = com.wingedsheep.sdk.dsl.card("Clash Pebble") {
        manaCost = "{0}"; typeLine = "Artifact"; oracleText = ""
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(RedeemTheLost, Boulder, Pebble))
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castRedeem(target: EntityId) {
        val cardId = putCardInHand(player1, "Redeem the Lost")
        giveMana(player1, Color.WHITE, 2)
        castSpellWithTargets(player1, cardId, listOf(ChosenTarget.Permanent(target)))
        bothPass()
        val colorDecision = pendingDecision.shouldBeInstanceOf<ChooseColorDecision>()
        submitDecision(player1, ColorChosenResponse(colorDecision.id, Color.RED))
        // Clash: keep each revealed card where it is.
        repeat(4) {
            val decision = pendingDecision as? SelectCardsDecision ?: return
            submitDecision(decision.playerId, CardsSelectedResponse(decision.id, emptyList()))
        }
    }

    fun GameTestDriver.handNames(): List<String?> = getHand(player1).map { getCardName(it) }

    test("winning the clash returns Redeem the Lost to its owner's hand, not the graveyard") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Clash Boulder")
        d.putCardOnTopOfLibrary(d.player2, "Clash Pebble")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")

        d.castRedeem(bears)

        d.state.projectedState.getKeywords(bears) shouldContain "PROTECTION_FROM_RED"
        withClue("the spell went from the stack to hand as part of its resolution") {
            d.handNames() shouldContain "Redeem the Lost"
            d.getGraveyardCardNames(d.player1) shouldNotContain "Redeem the Lost"
        }
        d.assertStackSize(0)
    }

    test("losing the clash still grants protection and the spell goes to the graveyard") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Clash Pebble")
        d.putCardOnTopOfLibrary(d.player2, "Clash Boulder")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")

        d.castRedeem(bears)

        d.state.projectedState.getKeywords(bears) shouldContain "PROTECTION_FROM_RED"
        withClue("no win, no return") {
            d.handNames() shouldNotContain "Redeem the Lost"
            d.assertInGraveyard(d.player1, "Redeem the Lost")
        }
    }
})
