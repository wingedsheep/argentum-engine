package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.GlistenerElf
import com.wingedsheep.mtg.sets.definitions.nph.cards.ViridianBetrayers
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Viridian Betrayers (NPH #124): "This creature has infect as long as an opponent is poisoned."
 *
 * Ruling (2011-06-01): if it deals combat damage at the same time as a creature with infect, it
 * doesn't get infect from the poison counters that simultaneous damage gives.
 */
class ViridianBetrayersScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + ViridianBetrayers + GlistenerElf)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        return Triple(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.poison(player: EntityId): Int =
        state.getEntity(player)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    fun GameTestDriver.ready(player: EntityId, name: String): EntityId =
        putCreatureOnBattlefield(player, name).also { removeSummoningSickness(it) }

    fun GameTestDriver.attackUnblocked(me: EntityId, opponent: EntityId, attackers: List<EntityId>) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(me, attackers, opponent).error shouldBe null
        bothPass()
        declareNoBlockers(opponent)
        bothPass()
        bothPass()
    }

    test("without a poisoned opponent it deals ordinary damage") {
        val (driver, me, opponent) = setup()
        val betrayers = driver.ready(me, "Viridian Betrayers")
        driver.state.projectedState.hasKeyword(betrayers, Keyword.INFECT) shouldBe false

        driver.attackUnblocked(me, opponent, listOf(betrayers))

        driver.assertLifeTotal(opponent, 17)
        driver.poison(opponent) shouldBe 0
    }

    test("alongside an infect creature it still deals ordinary damage in that step, then has infect") {
        val (driver, me, opponent) = setup()
        val elf = driver.ready(me, "Glistener Elf")
        val betrayers = driver.ready(me, "Viridian Betrayers")

        driver.attackUnblocked(me, opponent, listOf(elf, betrayers))

        driver.assertLifeTotal(opponent, 17)
        driver.poison(opponent) shouldBe 1
        driver.state.projectedState.hasKeyword(betrayers, Keyword.INFECT) shouldBe true
    }

    test("once an opponent is poisoned it has infect: damage to a blocker is -1/-1 counters") {
        val (driver, me, opponent) = setup()
        driver.replaceState(driver.state.updateEntity(opponent) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.POISON, 1))
        })
        val betrayers = driver.ready(me, "Viridian Betrayers")
        val blocker = driver.ready(opponent, "Force of Nature")
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(betrayers), opponent).error shouldBe null
        driver.bothPass()
        driver.declareBlockers(opponent, mapOf(blocker to listOf(betrayers))).error shouldBe null
        driver.bothPass()
        driver.bothPass()

        driver.state.getEntity(blocker)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 3
    }
})
