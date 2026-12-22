package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.avr.cards.SigardaHostOfHerons
import com.wingedsheep.mtg.sets.definitions.tsp.cards.CurseOfTheCabal
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Curse of the Cabal (TSP #99): "Target player sacrifices half the permanents they control of their
 * choice, rounded down", and while suspended, "At the beginning of each player's upkeep, … that
 * player may sacrifice a permanent of their choice. If the player does, put two time counters on
 * this card."
 */
class CurseOfTheCabalScenarioTest : FunSpec({

    fun setup(playerCount: Int = 2): Pair<GameTestDriver, List<EntityId>> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(CurseOfTheCabal, SigardaHostOfHerons))
        val players = driver.initMultiplayer(List(playerCount) { Deck.of("Swamp" to 40) })
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.activePlayer shouldBe players[0]
        return driver to players
    }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.suspendCurse(me: EntityId): EntityId {
        val curse = putCardInHand(me, "Curse of the Cabal")
        giveMana(me, Color.BLACK, 4)
        submitSuccess(SuspendCardFromHand(me, curse))
        timeCounters(curse) shouldBe 2
        return curse
    }

    /** Resolve the stack until it is empty or a player has something to decide. */
    fun GameTestDriver.resolveUntilAsked() {
        var passes = 0
        while (pendingDecision == null && stackSize > 0 && passes++ < 40) {
            passPriority(state.priorityPlayerId!!)
        }
    }

    test("only the player whose upkeep it is may sacrifice, and doing so adds two time counters") {
        val (driver, players) = setup(playerCount = 3)
        val (me, first, second) = players
        val curse = driver.suspendCurse(me)
        driver.putLandOnBattlefield(me, "Swamp")
        val firstLand = driver.putLandOnBattlefield(first, "Swamp")
        driver.putLandOnBattlefield(first, "Swamp")
        driver.putLandOnBattlefield(second, "Swamp")

        driver.passPriorityUntil(Step.UPKEEP, first)
        driver.resolveUntilAsked()
        val offer = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        offer.playerId shouldBe first
        offer.minSelections shouldBe 0
        withClue("only that player's own permanents are offered") {
            offer.options.toSet() shouldBe driver.getPermanents(first).toSet()
        }
        driver.submitCardSelection(first, listOf(firstLand))
        driver.resolveUntilAsked()
        withClue("nobody else is asked during this upkeep") { driver.pendingDecision shouldBe null }
        driver.getGraveyard(first) shouldContain firstLand
        driver.timeCounters(curse) shouldBe 4

        driver.passPriorityUntil(Step.UPKEEP, second)
        driver.resolveUntilAsked()
        driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe second
        driver.submitCardSelection(second, emptyList())
        driver.resolveUntilAsked()
        withClue("declining adds nothing") { driver.timeCounters(curse) shouldBe 4 }

        driver.passPriorityUntil(Step.UPKEEP, me)
        driver.resolveUntilAsked()
        withClue("the owner is a player too") {
            driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe me
        }
        driver.submitCardSelection(me, emptyList())
        driver.resolveUntilAsked()
        withClue("the owner's upkeep still counts it down") { driver.timeCounters(curse) shouldBe 3 }
    }

    test("when it counts down, the free cast makes the target player sacrifice half, rounded down") {
        val (driver, players) = setup()
        val (me, opponent) = players
        val curse = driver.suspendCurse(me)
        val lands = List(5) { driver.putLandOnBattlefield(opponent, "Swamp") }

        // The opponent declines in both of their upkeeps (passPriorityUntil picks the minimum: none).
        driver.passPriorityUntil(Step.UPKEEP, me)
        driver.resolveUntilAsked()
        driver.timeCounters(curse) shouldBe 1
        driver.passPriorityUntil(Step.UPKEEP, opponent)
        driver.passPriorityUntil(Step.UPKEEP, me)
        driver.resolveUntilAsked()
        driver.timeCounters(curse) shouldBe 0

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
        driver.submitYesNo(me, true)
        driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        driver.submitTargetSelection(me, listOf(opponent))
        driver.resolveUntilAsked()

        val choice = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        choice.playerId shouldBe opponent
        withClue("half of five, rounded down") {
            choice.minSelections shouldBe 2
            choice.maxSelections shouldBe 2
        }
        driver.submitCardSelection(opponent, lands.take(2))

        driver.getPermanents(opponent).toSet() shouldBe lands.drop(2).toSet()
        driver.getGraveyard(me) shouldContain curse
    }

    test("a player with no permanents is not asked and adds no counters") {
        val (driver, players) = setup()
        val (me, opponent) = players
        val curse = driver.suspendCurse(me)

        driver.passPriorityUntil(Step.UPKEEP, opponent)
        driver.stackSize shouldBe 1
        driver.resolveUntilAsked()
        driver.pendingDecision shouldBe null
        driver.timeCounters(curse) shouldBe 2
    }

    test("Sigarda's controller can't sacrifice to it, so no counters are added") {
        val (driver, players) = setup()
        val (me, opponent) = players
        val curse = driver.suspendCurse(me)
        driver.putCreatureOnBattlefield(opponent, "Sigarda, Host of Herons")
        val land = driver.putLandOnBattlefield(opponent, "Swamp")

        driver.passPriorityUntil(Step.UPKEEP, opponent)
        driver.resolveUntilAsked()
        if (driver.pendingDecision != null) driver.submitCardSelection(opponent, listOf(land))
        driver.resolveUntilAsked()

        driver.getPermanents(opponent) shouldContain land
        driver.timeCounters(curse) shouldBe 2
    }

    test("cast from hand at a player with one permanent, it takes nothing") {
        val (driver, players) = setup()
        val (me, opponent) = players
        val land = driver.putLandOnBattlefield(opponent, "Swamp")
        val curse = driver.putCardInHand(me, "Curse of the Cabal")
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveColorlessMana(me, 9)

        driver.castSpell(me, curse, listOf(opponent)).error shouldBe null
        driver.resolveUntilAsked()

        driver.pendingDecision shouldBe null
        driver.getPermanents(opponent) shouldBe listOf(land)
        driver.getGraveyard(me) shouldContain curse
    }
})
