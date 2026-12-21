package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.DeepSeaKraken
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Deep-Sea Kraken (TSP #56): "Whenever an opponent casts a spell, if this card is suspended,
 * remove a time counter from it."
 *
 * The ability functions only from exile and keys "an opponent" to the suspended card's owner —
 * the two things the script relies on the engine to get right.
 */
class DeepSeaKrakenScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(DeepSeaKraken))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val kraken = driver.putCardInHand(me, "Deep-Sea Kraken")
        return Triple(driver, me, kraken)
    }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.suspend(me: EntityId, kraken: EntityId) {
        giveMana(me, Color.BLUE, 3)
        submitSuccess(SuspendCardFromHand(me, kraken))
        timeCounters(kraken) shouldBe 9
    }

    test("an opponent casting a spell removes a time counter from the suspended Kraken") {
        val (driver, me, kraken) = setup()
        driver.suspend(me, kraken)
        val opponent = driver.getOpponent(me)

        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.giveMana(opponent, Color.RED, 1)
        driver.passPriority(me)
        driver.castSpell(opponent, bolt, listOf(me)).error shouldBe null
        withClue("the Kraken's trigger sits above the Bolt") {
            driver.state.stack.size shouldBe 2
        }

        driver.bothPass()
        driver.timeCounters(kraken) shouldBe 8
    }

    test("your own spells do not trigger it") {
        val (driver, me, kraken) = setup()
        driver.suspend(me, kraken)
        val opponent = driver.getOpponent(me)

        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(opponent)).error shouldBe null
        withClue("only the Bolt is on the stack") {
            driver.state.stack.size shouldBe 1
        }
        driver.bothPass()
        driver.timeCounters(kraken) shouldBe 9
    }

    test("it does nothing while the Kraken is not suspended") {
        val (driver, me, _) = setup()
        val opponent = driver.getOpponent(me)

        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.giveMana(opponent, Color.RED, 1)
        driver.passPriority(me)
        driver.castSpell(opponent, bolt, listOf(me)).error shouldBe null
        withClue("the Kraken in hand has no functioning trigger") {
            driver.state.stack.size shouldBe 1
        }
    }
})
