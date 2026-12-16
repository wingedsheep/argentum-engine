package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.Nihilith
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Nihilith (FUT #72): "Whenever a card is put into an opponent's graveyard from anywhere, if this
 * card is suspended, you may remove a time counter from this card."
 *
 * The ability functions only from exile, keys "an opponent" to the suspended card's owner, and is
 * optional — the three things the script relies on the engine to get right.
 */
class NihilithScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Nihilith))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val nihilith = driver.putCardInHand(me, "Nihilith")
        return Triple(driver, me, nihilith)
    }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    /** Bolts [victim] and resolves the Bolt (state-based actions put the creature card into its owner's graveyard). */
    fun GameTestDriver.boltCreature(me: EntityId, victim: EntityId) {
        val bolt = putCardInHand(me, "Lightning Bolt")
        giveMana(me, Color.RED, 1)
        castSpell(me, bolt, listOf(victim)).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.suspend(me: EntityId, nihilith: EntityId) {
        giveMana(me, Color.BLACK, 2)
        submitSuccess(SuspendCardFromHand(me, nihilith))
        timeCounters(nihilith) shouldBe 7
    }

    test("an opponent's creature card hitting their graveyard lets you remove a time counter") {
        val (driver, me, nihilith) = setup()
        driver.suspend(me, nihilith)
        val opponent = driver.getOpponent(me)
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        driver.boltCreature(me, courser)
        withClue("the Courser is in its owner's graveyard and the trigger is waiting") {
            driver.getGraveyardCardNames(opponent) shouldBe listOf("Centaur Courser")
            driver.state.stack.size shouldBe 1
        }

        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.timeCounters(nihilith) shouldBe 6
    }

    test("the removal is optional") {
        val (driver, me, nihilith) = setup()
        driver.suspend(me, nihilith)
        val opponent = driver.getOpponent(me)
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        driver.boltCreature(me, courser)
        driver.bothPass()
        driver.submitYesNo(me, false)
        driver.timeCounters(nihilith) shouldBe 7
    }

    test("your own cards reaching your graveyard do not trigger it") {
        val (driver, me, nihilith) = setup()
        driver.suspend(me, nihilith)
        val myCourser = driver.putCreatureOnBattlefield(me, "Centaur Courser")

        driver.boltCreature(me, myCourser)
        withClue("the Courser and the Bolt both went to your graveyard, not an opponent's") {
            driver.state.stack.shouldBeEmpty()
            driver.timeCounters(nihilith) shouldBe 7
        }
    }

    test("it does nothing while Nihilith is not suspended") {
        val (driver, me, _) = setup()
        val opponent = driver.getOpponent(me)
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        driver.boltCreature(me, courser)
        withClue("Nihilith in hand has no functioning trigger") {
            driver.getGraveyardCardNames(opponent) shouldBe listOf("Centaur Courser")
            driver.state.stack.shouldBeEmpty()
        }
    }
})
