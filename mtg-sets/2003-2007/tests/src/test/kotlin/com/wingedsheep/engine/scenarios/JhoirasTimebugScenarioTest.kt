package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.AvenRiftwatcher
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.mtg.sets.definitions.tsp.cards.JhoirasTimebug
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Jhoira's Timebug — {2} Artifact Creature — Insect 1/2 (Time Spiral #257).
 *
 * "{T}: Choose target permanent you control or suspended card you own. If that permanent or card
 * has a time counter on it, you may remove a time counter from it or put another time counter on it."
 */
class JhoirasTimebugScenarioTest : FunSpec({

    val timebugAbility = JhoirasTimebug.activatedAbilities.single().id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(JhoirasTimebug, AncestralVision, AvenRiftwatcher))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun timeCounters(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun setTimeCounters(driver: GameTestDriver, id: EntityId, amount: Int) {
        driver.replaceState(
            driver.state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.TIME, amount)) }
        )
    }

    fun putTimebug(driver: GameTestDriver, player: EntityId): EntityId {
        val bug = driver.putCreatureOnBattlefield(player, "Jhoira's Timebug")
        driver.removeSummoningSickness(bug)
        return bug
    }

    fun suspendVision(driver: GameTestDriver, player: EntityId): EntityId {
        val vision = driver.putCardInHand(player, "Ancestral Vision")
        driver.giveMana(player, Color.BLUE, 1)
        driver.submitSuccess(SuspendCardFromHand(player, vision))
        return vision
    }

    fun choose(driver: GameTestDriver, player: EntityId, labelStart: String) {
        val decision = driver.state.pendingDecision as ChooseOptionDecision
        val index = decision.options.indexOfFirst { it.startsWith(labelStart) }
        driver.submitDecision(player, OptionChosenResponse(decision.id, index)).error shouldBe null
    }

    test("removing a suspended card's last time counter lets its owner cast it right away") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val bug = putTimebug(driver, me)
        val vision = suspendVision(driver, me)
        setTimeCounters(driver, vision, 1)

        driver.submitSuccess(
            ActivateAbility(me, bug, timebugAbility, listOf(ChosenTarget.Card(vision, me, Zone.EXILE)))
        )
        driver.isTapped(bug) shouldBe true
        driver.bothPass()
        choose(driver, me, "Remove")

        timeCounters(driver, vision) shouldBe 0
        driver.state.getEntity(driver.state.stack.single())
            ?.get<TriggeredAbilityOnStackComponent>()?.sourceId shouldBe vision
        val handBefore = driver.getHand(me).size
        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.submitTargetSelection(me, listOf(me))
        driver.bothPass()

        driver.getExile(me).contains(vision) shouldBe false
        driver.getHand(me).size shouldBe handBefore + 3
    }

    test("a suspended card can be given another time counter, or be left alone") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val bug = putTimebug(driver, me)
        val vision = suspendVision(driver, me)
        val target = listOf(ChosenTarget.Card(vision, me, Zone.EXILE))

        driver.submitSuccess(ActivateAbility(me, bug, timebugAbility, target))
        driver.bothPass()
        choose(driver, me, "Put another")
        timeCounters(driver, vision) shouldBe 5

        driver.untapPermanent(bug)
        driver.submitSuccess(ActivateAbility(me, bug, timebugAbility, target))
        driver.bothPass()
        choose(driver, me, "Leave")
        timeCounters(driver, vision) shouldBe 5
        driver.state.stack.isEmpty() shouldBe true
    }

    test("removing the last time counter from a permanent with vanishing sacrifices it") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val bug = putTimebug(driver, me)
        val riftwatcher = driver.putCreatureOnBattlefield(me, "Aven Riftwatcher")
        setTimeCounters(driver, riftwatcher, 1)
        val lifeBefore = driver.getLifeTotal(me)

        driver.submitSuccess(
            ActivateAbility(me, bug, timebugAbility, listOf(ChosenTarget.Permanent(riftwatcher)))
        )
        driver.bothPass()
        choose(driver, me, "Remove")
        driver.bothPass() // vanishing's sacrifice trigger
        driver.getGraveyard(me).contains(riftwatcher) shouldBe true
        driver.bothPass() // Riftwatcher's leaves trigger
        driver.getLifeTotal(me) shouldBe lifeBefore + 2
    }

    test("a permanent without a time counter is a legal target, but nothing happens to it") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val bug = putTimebug(driver, me)
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")

        driver.submitSuccess(
            ActivateAbility(me, bug, timebugAbility, listOf(ChosenTarget.Permanent(bears)))
        )
        driver.bothPass()

        driver.state.pendingDecision shouldBe null
        driver.state.stack.isEmpty() shouldBe true
        timeCounters(driver, bears) shouldBe 0
    }

    test("can't target an opponent's permanent or suspended card, or your exiled card that isn't suspended") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        val bug = putTimebug(driver, me)

        val theirBears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, theirBears, 1)
        val theirVision = driver.putCardInExile(opponent, "Ancestral Vision")
        driver.replaceState(driver.state.updateEntity(theirVision) { it.with(SuspendedComponent) })
        setTimeCounters(driver, theirVision, 2)
        val myUnsuspended = driver.putCardInExile(me, "Ancestral Vision")

        listOf(
            ChosenTarget.Permanent(theirBears),
            ChosenTarget.Card(theirVision, opponent, Zone.EXILE),
            ChosenTarget.Card(myUnsuspended, me, Zone.EXILE),
        ).forEach { illegal ->
            driver.submitExpectFailure(ActivateAbility(me, bug, timebugAbility, listOf(illegal)))
        }
        driver.isTapped(bug) shouldBe false
    }
})
