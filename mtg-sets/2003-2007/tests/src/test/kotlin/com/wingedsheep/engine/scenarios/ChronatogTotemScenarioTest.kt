package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.TurnSkippedEvent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ChronatogTotem
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Chronatog Totem (TSP #252) — "{T}: Add {U}. {1}{U}: This artifact becomes a 1/2 blue Atog
 * artifact creature until end of turn. {0}: This creature gets +3/+3 until end of turn. You skip
 * your next turn. Activate only once each turn and only if this permanent is a creature."
 */
class ChronatogTotemScenarioTest : FunSpec({

    val tapForMana = ChronatogTotem.activatedAbilities[0].id
    val animate = ChronatogTotem.activatedAbilities[1].id
    val pump = ChronatogTotem.activatedAbilities[2].id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ChronatogTotem))
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** Player 1 needs priority with an empty stack. */
    fun GameTestDriver.animateTotem(totem: EntityId) {
        giveColorlessMana(player1, 1)
        giveMana(player1, Color.BLUE, 1)
        submitSuccess(ActivateAbility(player1, totem, animate))
        bothPass()
    }

    fun GameTestDriver.pumpTotem(totem: EntityId) {
        submitSuccess(ActivateAbility(player1, totem, pump))
        bothPass()
    }

    fun GameTestDriver.pendingSkips(player: EntityId): Int =
        state.getEntity(player)?.get<SkipNextTurnComponent>()?.turns ?: 0

    fun GameTestDriver.powerToughness(id: EntityId) =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    test("the {0} ability can't be activated while the Totem isn't a creature") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Chronatog Totem")

        d.submitExpectFailure(ActivateAbility(d.player1, totem, pump))
        d.pendingSkips(d.player1) shouldBe 0
    }

    test("+3/+3 adds to the animated 1/2, works once each turn, and survives re-animation") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Chronatog Totem")

        d.animateTotem(totem)
        val projected = d.state.projectedState
        projected.isCreature(totem) shouldBe true
        projected.hasType(totem, "ARTIFACT") shouldBe true
        projected.hasSubtype(totem, "Atog") shouldBe true
        projected.hasColor(totem, Color.BLUE) shouldBe true
        d.powerToughness(totem) shouldBe (1 to 2)

        d.pumpTotem(totem)
        d.powerToughness(totem) shouldBe (4 to 5)

        d.animateTotem(totem)
        withClue("setting base 1/2 again doesn't wipe the +3/+3") {
            d.powerToughness(totem) shouldBe (4 to 5)
        }
        withClue("re-animating doesn't refresh the once-each-turn limit") {
            d.submitExpectFailure(ActivateAbility(d.player1, totem, pump))
        }
        d.pendingSkips(d.player1) shouldBe 1
        d.pendingSkips(d.player2) shouldBe 0
    }

    test("activations on two different turns skip the controller's next two turns") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Chronatog Totem")
        d.animateTotem(totem)
        d.pumpTotem(totem)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.state.projectedState.isCreature(totem) shouldBe false
        d.passPriority(d.player2)
        d.animateTotem(totem)
        withClue("the first turn's +3/+3 has worn off") {
            d.powerToughness(totem) shouldBe (1 to 2)
        }
        d.passPriority(d.player2)
        d.pumpTotem(totem)
        d.powerToughness(totem) shouldBe (4 to 5)
        d.pendingSkips(d.player1) shouldBe 2

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        d.events.filterIsInstance<TurnSkippedEvent>().map { it.playerId } shouldBe listOf(d.player1, d.player1)
        d.pendingSkips(d.player1) shouldBe 0
    }

    test("a Totem that came under your control this turn can't tap for mana once it is a creature") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Chronatog Totem")
        d.addComponent(totem, SummoningSicknessComponent)

        d.animateTotem(totem)
        d.submitExpectFailure(ActivateAbility(d.player1, totem, tapForMana))
        d.isTapped(totem) shouldBe false
    }

    test("a noncreature Totem taps for {U} the turn it arrives") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Chronatog Totem")
        d.addComponent(totem, SummoningSicknessComponent)

        d.submitSuccess(ActivateAbility(d.player1, totem, tapForMana))
        d.isTapped(totem) shouldBe true
    }
})
