package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.LifeLostThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Phthisis
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Phthisis (TSP #122): "Destroy target creature. Its controller loses life equal to its power plus
 * its toughness."
 */
class PhthisisScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Phthisis))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        return Triple(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.phthisis(me: EntityId, creature: EntityId) {
        val spell = putCardInHand(me, "Phthisis")
        giveMana(me, Color.BLACK, 7)
        castSpell(me, spell, listOf(creature)).error shouldBe null
        bothPass()
    }

    test("the creature's last controller, not its owner, loses its last-known power plus toughness") {
        val (driver, me, opponent) = setup()
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.addComponent(courser, CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 2)))
        val persuasion = driver.putCardInHand(me, "Persuasion")
        driver.giveMana(me, Color.BLUE, 5)
        driver.castSpell(me, persuasion, listOf(courser)).error shouldBe null
        driver.bothPass()
        driver.state.projectedState.getController(courser) shouldBe me

        driver.phthisis(me, courser)

        driver.getGraveyard(opponent) shouldContain courser
        withClue("a 3/3 with two +1/+1 counters: 5 + 5") { driver.getLifeTotal(me) shouldBe 10 }
        driver.getLifeTotal(opponent) shouldBe 20
    }

    test("an indestructible creature survives, but its controller still loses the life") {
        val (driver, me, opponent) = setup()
        val gargoyle = driver.putCreatureOnBattlefield(opponent, "Darksteel Gargoyle")

        driver.phthisis(me, gargoyle)

        driver.getPermanents(opponent) shouldContain gargoyle
        driver.getLifeTotal(opponent) shouldBe 14
    }

    test("the creature is destroyed before the life is lost, so Platinum Emperion does not prevent it") {
        val (driver, me, opponent) = setup()
        val emperion = driver.putCreatureOnBattlefield(opponent, "Platinum Emperion")

        driver.phthisis(me, emperion)

        driver.getGraveyard(opponent) shouldContain emperion
        driver.getLifeTotal(opponent) shouldBe 4
    }

    test("a negative power is added as it is: a -1/3 costs its controller 2 life") {
        val (driver, me, opponent) = setup()
        val rumbler = driver.putCreatureOnBattlefield(opponent, "Char-Rumbler")

        driver.phthisis(me, rumbler)

        driver.getGraveyard(opponent) shouldContain rumbler
        driver.getLifeTotal(opponent) shouldBe 18
    }

    test("a negative total neither gains nor loses life") {
        val (driver, me, opponent) = setup()
        val rumbler = driver.putCreatureOnBattlefield(opponent, "Char-Rumbler")
        driver.addComponent(rumbler, CountersComponent(mapOf(CounterType.MINUS_ONE_MINUS_ZERO to 3)))
        driver.state.projectedState.getPower(rumbler) shouldBe -4

        driver.phthisis(me, rumbler)

        driver.getGraveyard(opponent) shouldContain rumbler
        driver.getLifeTotal(opponent) shouldBe 20
        withClue("the opponent does not count as having lost life this turn") {
            driver.state.getEntity(opponent)?.has<LifeLostThisTurnComponent>() shouldBe false
        }
    }

    test("suspended for {1}{B}, it is cast for free on the fifth upkeep with its target chosen then") {
        val (driver, me, opponent) = setup()
        val spell = driver.putCardInHand(me, "Phthisis")
        driver.giveMana(me, Color.BLACK, 2)
        driver.submitSuccess(SuspendCardFromHand(me, spell))
        fun timeCounters() =
            driver.state.getEntity(spell)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0
        timeCounters() shouldBe 5

        repeat(5) { upkeep ->
            driver.passPriorityUntil(Step.UPKEEP, opponent)
            driver.passPriorityUntil(Step.UPKEEP, me)
            driver.bothPass()
            timeCounters() shouldBe 4 - upkeep
        }
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.submitTargetSelection(me, listOf(courser))
        driver.bothPass()

        driver.getExile(me) shouldNotContain spell
        driver.getGraveyard(me) shouldContain spell
        driver.getGraveyard(opponent) shouldContain courser
        driver.getLifeTotal(opponent) shouldBe 14
    }
})
