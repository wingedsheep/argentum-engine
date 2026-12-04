package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.event.TriggerDetector
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Engine coverage for the per-counter removal template — `CountersRemovedEvent(perCounter = true)`,
 * "whenever **a** +1/+1 counter is removed from this creature" (Protean Hydra). Unlike the
 * "one or more counters are removed" template, it triggers once for each counter removed.
 */
class CountersRemovedPerCounterTriggerTest : FunSpec({

    val perCounterHydra = card("Per Counter Removal Hydra") {
        manaCost = "{G}"
        typeLine = "Creature — Hydra"
        power = 0
        toughness = 0
        triggeredAbility {
            trigger = Triggers.self.losesCounters(CounterType.PLUS_ONE_PLUS_ONE, perCounter = true)
            effect = Effects.DrawCards(1)
        }
    }

    val onceHydra = card("Once Removal Hydra") {
        manaCost = "{G}"
        typeLine = "Creature — Hydra"
        power = 0
        toughness = 0
        triggeredAbility {
            trigger = Triggers.self.losesCounters(CounterType.PLUS_ONE_PLUS_ONE)
            effect = Effects.DrawCards(1)
        }
    }

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(perCounterHydra, onceHydra))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        return driver
    }

    fun triggersOf(driver: GameTestDriver, events: List<CountersRemovedEvent>, sourceId: EntityId) =
        TriggerDetector(
            driver.cardRegistry,
            predicateEvaluator = PredicateEvaluator(cardRegistry = null),
            conditionEvaluator = PredicateEvaluator(cardRegistry = null).conditions
        )
            .detectTriggers(driver.state, events)
            .filter { it.ability.trigger is EventPattern.CountersRemovedEvent && it.sourceId == sourceId }

    fun removed(entityId: EntityId, type: CounterType, amount: Int) =
        CountersRemovedEvent(entityId = entityId, counterType = type, amount = amount)

    test("three counters removed at once trigger three times, each with a count of one") {
        val driver = createDriver()
        val hydra = driver.putCreatureOnBattlefield(driver.player1, "Per Counter Removal Hydra")

        val triggers = triggersOf(driver, listOf(removed(hydra, CounterType.PLUS_ONE_PLUS_ONE, 3)), hydra)

        triggers shouldHaveSize 3
        triggers.forEach {
            it.triggerContext.triggeringEntityId shouldBe hydra
            it.triggerContext.counterCount shouldBe 1
        }
    }

    test("the one-or-more template still triggers once for the same removal") {
        val driver = createDriver()
        val hydra = driver.putCreatureOnBattlefield(driver.player1, "Once Removal Hydra")

        val triggers = triggersOf(driver, listOf(removed(hydra, CounterType.PLUS_ONE_PLUS_ONE, 3)), hydra)

        triggers shouldHaveSize 1
        triggers.single().triggerContext.counterCount shouldBe 3
    }

    test("counters of another kind and zero-amount removals don't trigger it") {
        val driver = createDriver()
        val hydra = driver.putCreatureOnBattlefield(driver.player1, "Per Counter Removal Hydra")

        triggersOf(
            driver,
            listOf(
                removed(hydra, CounterType.MINUS_ONE_MINUS_ONE, 2),
                removed(hydra, CounterType.PLUS_ONE_PLUS_ONE, 0),
            ),
            hydra
        ) shouldHaveSize 0
    }

    test("per-counter is exclusive with lastRemoved") {
        shouldThrow<IllegalArgumentException> {
            EventPattern.CountersRemovedEvent(CounterType.PLUS_ONE_PLUS_ONE, lastRemoved = true, perCounter = true)
        }
    }

    test("description reads the per-counter wording") {
        EventPattern.CountersRemovedEvent(CounterType.PLUS_ONE_PLUS_ONE, perCounter = true).description
            .startsWith("a +1/+1 counter is removed from ") shouldBe true
    }
})
