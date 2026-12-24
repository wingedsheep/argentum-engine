package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.c16.cards.CurseOfVengeance
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Curse of Vengeance: "When enchanted player loses the game, you gain X life and draw X cards, where X
 * is the number of spite counters on this Aura." The Aura then has nothing to enchant and goes to its
 * owner's graveyard (CR 303.4c); its counters are read as it last existed.
 */
class CurseOfVengeanceScenarioTest : FunSpec({
    fun table(): Triple<GameTestDriver, List<EntityId>, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + CurseOfVengeance)
        val players = driver.initMultiplayer(decks = List(3) { Deck.of("Swamp" to 40) })
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val curse = driver.putPermanentOnBattlefield(players[0], "Curse of Vengeance")
        driver.replaceState(driver.state.updateEntity(curse) {
            it.with(AttachedToComponent(players[1])).with(CountersComponent(mapOf(CounterType.SPITE to 3)))
        })
        return Triple(driver, players, curse)
    }

    fun GameTestDriver.passAll() {
        repeat(6) { if (state.stack.isNotEmpty()) state.priorityPlayerId?.let { passPriority(it) } }
    }

    fun check(lose: GameTestDriver.(EntityId) -> Unit) {
        val (driver, players, curse) = table()
        val hand = driver.getHandSize(players[0])
        driver.lose(players[1])
        driver.passAll()

        driver.getLifeTotal(players[0]) shouldBe 23
        driver.getHandSize(players[0]) shouldBe hand + 3
        driver.getGraveyard(players[0]) shouldContain curse
        driver.state.getBattlefield().contains(curse) shouldBe false
    }

    test("conceding pays off the Curse and puts it into its owner's graveyard") {
        check { concede(it).error shouldBe null }
    }

    test("so does dying to life loss") {
        check { loser ->
            setLifeTotal(loser, 3)
            val me = state.priorityPlayerId!!
            val bolt = putCardInHand(me, "Lightning Bolt")
            giveMana(me, Color.RED, 1)
            castSpellWithTargets(me, bolt, listOf(ChosenTarget.Player(loser))).error shouldBe null
            repeat(3) { passPriority(state.priorityPlayerId!!) }
            state.activePlayers.contains(loser) shouldBe false
        }
    }

    test("another player losing leaves the Curse where it is") {
        val (driver, players, curse) = table()
        driver.concede(players[2]).error shouldBe null
        driver.passAll()
        driver.getLifeTotal(players[0]) shouldBe 20
        driver.state.getBattlefield().contains(curse) shouldBe true
    }
})
