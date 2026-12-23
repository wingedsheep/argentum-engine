package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.drk.cards.TormodsCrypt
import com.wingedsheep.mtg.sets.definitions.lea.cards.Shatter
import com.wingedsheep.mtg.sets.definitions.tsp.cards.WeatherseedTotem
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Weatherseed Totem (TSP #268) — "{T}: Add {G}. {2}{G}{G}{G}: This artifact becomes a 5/3 green
 * Treefolk artifact creature with trample until end of turn. When this artifact is put into a
 * graveyard from the battlefield, if it was a creature, return this card to its owner's hand."
 *
 * The Totem is destroyed with real removal: `moveToGraveyard` skips dies triggers.
 */
class WeatherseedTotemScenarioTest : FunSpec({

    val animate = WeatherseedTotem.activatedAbilities[1].id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(WeatherseedTotem, Shatter, TormodsCrypt))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** [player] needs priority with an empty stack. */
    fun GameTestDriver.animateTotem(player: EntityId, totem: EntityId) {
        giveColorlessMana(player, 2)
        giveMana(player, Color.GREEN, 3)
        submitSuccess(ActivateAbility(player, totem, animate))
        bothPass()
    }

    /** Player 1 Shatters [totem]; only the Shatter resolves. */
    fun GameTestDriver.shatter(totem: EntityId) {
        val shatter = putCardInHand(player1, "Shatter")
        giveColorlessMana(player1, 1)
        giveMana(player1, Color.RED, 1)
        castSpell(player1, shatter, targets = listOf(totem)).error shouldBe null
        bothPass()
    }

    test("{2}{G}{G}{G} makes it a 5/3 green Treefolk artifact creature with trample until end of turn") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Weatherseed Totem")
        d.animateTotem(d.player1, totem)

        val projected = d.state.projectedState
        projected.isCreature(totem) shouldBe true
        projected.hasType(totem, "ARTIFACT") shouldBe true
        projected.hasSubtype(totem, "Treefolk") shouldBe true
        projected.hasColor(totem, Color.GREEN) shouldBe true
        projected.getPower(totem) shouldBe 5
        projected.getToughness(totem) shouldBe 3
        projected.hasKeyword(totem, Keyword.TRAMPLE) shouldBe true

        d.passPriorityUntil(Step.UPKEEP, d.player2)
        d.state.projectedState.isCreature(totem) shouldBe false
    }

    test("destroyed while animated, it returns to its owner's hand") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Weatherseed Totem")
        d.animateTotem(d.player1, totem)

        d.shatter(totem)
        withClue("the return is a trigger, so the card waits in the graveyard first") {
            d.getGraveyardCardNames(d.player1).contains("Weatherseed Totem") shouldBe true
            d.stackSize shouldBe 1
        }
        d.bothPass()

        d.findCardInHand(d.player1, "Weatherseed Totem") shouldBe totem
        d.getGraveyardCardNames(d.player1).contains("Weatherseed Totem") shouldBe false
    }

    test("destroyed as a plain artifact, it stays in the graveyard and nothing triggers") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Weatherseed Totem")

        d.shatter(totem)

        d.stackSize shouldBe 0
        d.getGraveyardCardNames(d.player1).contains("Weatherseed Totem") shouldBe true
        d.findCardInHand(d.player1, "Weatherseed Totem") shouldBe null
    }

    test("under an opponent's control it still returns to its owner's hand") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player2, "Weatherseed Totem")
        d.replaceState(d.state.updateEntity(totem) { it.with(ControllerComponent(d.player1)) })
        d.animateTotem(d.player1, totem)

        d.shatter(totem)
        d.bothPass()

        d.findCardInHand(d.player2, "Weatherseed Totem") shouldBe totem
        d.findCardInHand(d.player1, "Weatherseed Totem") shouldBe null
    }

    test("exiled from the graveyard in response, it doesn't return") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Weatherseed Totem")
        val crypt = d.putPermanentOnBattlefield(d.player2, "Tormod's Crypt")
        d.animateTotem(d.player1, totem)
        d.shatter(totem)

        d.passPriority(d.player1)
        d.submitSuccess(
            ActivateAbility(
                playerId = d.player2,
                sourceId = crypt,
                abilityId = TormodsCrypt.activatedAbilities.first().id,
                targets = listOf(ChosenTarget.Player(d.player1)),
            )
        )
        d.bothPass() // exile the graveyard
        d.getExileCardNames(d.player1).contains("Weatherseed Totem") shouldBe true
        d.bothPass() // the return finds nothing in the graveyard

        d.stackSize shouldBe 0
        d.getExileCardNames(d.player1).contains("Weatherseed Totem") shouldBe true
        d.findCardInHand(d.player1, "Weatherseed Totem") shouldBe null
    }
})
