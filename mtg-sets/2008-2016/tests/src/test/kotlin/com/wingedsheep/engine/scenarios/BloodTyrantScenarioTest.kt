package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.conflux.cards.BloodTyrant
import com.wingedsheep.mtg.sets.definitions.som.cards.PlatinumEmperion
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Blood Tyrant (CON #99) — "each player loses 1 life. Put a +1/+1 counter on this creature for
 * each 1 life lost this way" counts the life actually lost (yours included), and "whenever a player
 * loses the game" adds five counters.
 */
class BloodTyrantScenarioTest : FunSpec({

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (guard++ < 30 && stackSize > 0) passPriority(priorityPlayer!!)
    }

    fun GameTestDriver.plusOnes(id: EntityId): Int =
        state.getEntity(id)!!.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun twoPlayer(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + BloodTyrant + PlatinumEmperion)
        d.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = d.activePlayer!!
        val opp = d.getOpponent(you)
        return Triple(d, you, opp)
    }

    test("each player loses 1 life and the Tyrant gets a counter for each life lost, yours included") {
        val (d, you, opp) = twoPlayer()
        val tyrant = d.putCreatureOnBattlefield(you, "Blood Tyrant")

        d.passPriorityUntil(Step.UPKEEP, you)
        d.resolveStack()

        d.getLifeTotal(you) shouldBe 19
        d.getLifeTotal(opp) shouldBe 19
        d.plusOnes(tyrant) shouldBe 2
        d.state.projectedState.getPower(tyrant) shouldBe 7
    }

    test("life that isn't actually lost adds no counter") {
        val (d, you, opp) = twoPlayer()
        val tyrant = d.putCreatureOnBattlefield(you, "Blood Tyrant")
        d.putCreatureOnBattlefield(opp, "Platinum Emperion")

        d.passPriorityUntil(Step.UPKEEP, you)
        d.resolveStack()

        d.getLifeTotal(you) shouldBe 19
        d.getLifeTotal(opp) shouldBe 20
        d.plusOnes(tyrant) shouldBe 1
    }

    test("a player losing the game puts five +1/+1 counters on it") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + BloodTyrant)
        val (p1, _, p3) = d.initMultiplayer(List(3) { Deck.of("Island" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p1)
        val tyrant = d.putCreatureOnBattlefield(p1, "Blood Tyrant")

        d.concede(p3)
        d.resolveStack()

        d.state.gameOver shouldBe false
        d.plusOnes(tyrant) shouldBe 5
    }
})
