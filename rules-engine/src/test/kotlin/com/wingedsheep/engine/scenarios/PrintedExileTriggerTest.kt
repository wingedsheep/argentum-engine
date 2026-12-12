package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Printed per-event triggers that function in exile (`triggerZone = EXILE`, CR 113.6b): the card's own
 * last time counter, and an observer of something else. The card's owner controls them.
 */
class PrintedExileTriggerTest : FunSpec({

    val sleeper = card("Exile Sleeper") {
        manaCost = "{1}"
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.self.losesCounters(CounterType.TIME, lastRemoved = true)
            triggerZone = Zone.EXILE
            effect = Effects.GainLife(3)
        }
    }
    val watcher = card("Exile Watcher") {
        manaCost = "{1}"
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature).enters()
            triggerZone = Zone.EXILE
            effect = Effects.GainLife(1)
        }
    }
    val timeTap = card("Exile Time Tap") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Permanent.or(TargetFilter(GameObjectFilter.Any).inZone(Zone.EXILE)))
            effect = Effects.RemoveCounters(CounterType.TIME, 1, t)
        }
    }

    fun start(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(sleeper, watcher, timeTap))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    fun GameTestDriver.exile(owner: EntityId, name: String, timeCounters: Int = 0, faceDown: Boolean = false): EntityId {
        val id = putCardInGraveyard(owner, name)
        replaceState(
            state.removeFromZone(ZoneKey(owner, Zone.GRAVEYARD), id)
                .addToZone(ZoneKey(owner, Zone.EXILE), id)
                .updateEntity(id) {
                    val counted = if (timeCounters == 0) it
                        else it.with(CountersComponent().withAdded(CounterType.TIME, timeCounters))
                    if (faceDown) counted.with(FaceDownComponent) else counted
                }
        )
        return id
    }

    fun GameTestDriver.tap(player: EntityId, target: ChosenTarget) {
        val spell = putCardInHand(player, "Exile Time Tap")
        giveMana(player, Color.BLUE, 1)
        castSpellWithTargets(player, spell, listOf(target)).outcome shouldBe Outcome.Done
        bothPass()
    }

    fun GameTestDriver.enterBear(player: EntityId) {
        val bear = putCardInHand(player, "Grizzly Bears")
        giveMana(player, Color.GREEN, 2)
        castSpell(player, bear).outcome shouldBe Outcome.Done
        bothPass()
    }

    test("fires only for the last time counter, and its owner controls it whoever removed the counter") {
        val (driver, me) = start()
        val opponent = driver.getOpponent(me)
        val id = driver.exile(opponent, "Exile Sleeper", timeCounters = 2)
        val target = ChosenTarget.Card(id, opponent, Zone.EXILE)

        driver.tap(me, target)
        driver.state.stack.size shouldBe 0

        driver.tap(me, target)
        driver.state.stack.size shouldBe 1
        driver.bothPass()
        driver.getLifeTotal(opponent) shouldBe 23
        driver.getLifeTotal(me) shouldBe 20
    }

    test("stays silent when the last time counter leaves it on the battlefield") {
        val (driver, me) = start()
        val id = driver.putPermanentOnBattlefield(me, "Exile Sleeper")
        driver.replaceState(
            driver.state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.TIME, 1)) }
        )
        driver.tap(me, ChosenTarget.Permanent(id))
        driver.state.getEntity(id)!!.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0 shouldBe 0
        driver.state.stack.size shouldBe 0
        driver.getLifeTotal(me) shouldBe 20
    }

    test("an exiled observer sees other objects' events, once per copy") {
        val (driver, me) = start()
        driver.exile(me, "Exile Watcher")
        driver.exile(me, "Exile Watcher")
        driver.enterBear(me)
        driver.state.stack.size shouldBe 2
        driver.bothPass()
        driver.bothPass()
        driver.getLifeTotal(me) shouldBe 22
    }

    test("a card exiled face down has no abilities, so it doesn't trigger (CR 406.3a)") {
        val (driver, me) = start()
        driver.exile(me, "Exile Watcher", faceDown = true)
        driver.enterBear(me)
        driver.state.stack.size shouldBe 0
        driver.getLifeTotal(me) shouldBe 20
    }
})
