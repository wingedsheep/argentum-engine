package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.ArsenalThresher
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Arsenal Thresher (Alara Reborn #131) — {2}{W/B}{U} Artifact Creature — Construct 2/2.
 *
 * "As this creature enters, you may reveal any number of other artifact cards from your hand.
 * This creature enters with a +1/+1 counter on it for each card revealed this way."
 *
 * Only artifact cards are offered for the reveal, and it enters with one counter per card shown.
 */
class ArsenalThresherScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + ArsenalThresher)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun plusCounters(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun castThresher(driver: GameTestDriver, me: EntityId) {
        driver.giveMana(me, Color.WHITE, 1)
        driver.giveMana(me, Color.BLUE, 1)
        driver.giveColorlessMana(me, 2)
        val thresher = driver.putCardInHand(me, "Arsenal Thresher")
        driver.castSpell(me, thresher).error shouldBe null
        driver.bothPass()
    }

    test("offers only artifact cards and enters with a +1/+1 counter for each one revealed") {
        val driver = createDriver()
        val me = driver.activePlayer!!

        val artifactA = driver.putCardInHand(me, "Artifact Creature")
        val artifactB = driver.putCardInHand(me, "Artifact Creature")
        driver.putCardInHand(me, "Grizzly Bears")

        castThresher(driver, me)

        val decision = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options shouldContainExactlyInAnyOrder listOf(artifactA, artifactB)
        driver.submitCardSelection(me, listOf(artifactA, artifactB))

        val thresher = driver.findPermanent(me, "Arsenal Thresher")!!
        plusCounters(driver, thresher) shouldBe 2
        driver.getHand(me).contains(artifactA) shouldBe true
    }

    test("revealing nothing enters as a plain 2/2") {
        val driver = createDriver()
        val me = driver.activePlayer!!

        val artifact = driver.putCardInHand(me, "Artifact Creature")

        castThresher(driver, me)

        driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        driver.submitCardSelection(me, emptyList())

        val thresher = driver.findPermanent(me, "Arsenal Thresher")!!
        plusCounters(driver, thresher) shouldBe 0
        driver.getHand(me).contains(artifact) shouldBe true
    }
})
