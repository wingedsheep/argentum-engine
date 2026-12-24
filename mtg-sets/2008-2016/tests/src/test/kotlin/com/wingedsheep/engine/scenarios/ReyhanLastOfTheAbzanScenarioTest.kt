package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.c16.cards.ReyhanLastOfTheAbzan
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Reyhan, Last of the Abzan: "Whenever a creature you control dies or is put into the command zone,
 * if it had one or more +1/+1 counters on it, you may put that many +1/+1 counters on target creature."
 *
 * A commander returned to hand and sent to the command zone instead goes there straight from the
 * battlefield (CR 903.9b), so Reyhan sees it leave with its counters.
 */
class ReyhanLastOfTheAbzanScenarioTest : FunSpec({
    val bounce = card("Reyhan Test Bounce") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.ReturnToHand(creature)
        }
    }

    class Board(val driver: GameTestDriver, val me: EntityId, val commander: EntityId, val other: EntityId)

    /** Reyhan, my commander with two +1/+1 counters, and a creature to receive them. */
    fun board(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(ReyhanLastOfTheAbzan, bounce))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 40)
        driver.replaceState(driver.state.copy(format = Format.Commander()))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val reyhan = driver.putCreatureOnBattlefield(me, "Reyhan, Last of the Abzan")
        val commander = driver.putCreatureOnBattlefield(me, "Glory Seeker")
        val other = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        fun counters(n: Int) = CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to n))
        driver.replaceState(
            driver.state.updateEntity(reyhan) { it.with(counters(3)) }
                .updateEntity(commander) { it.with(counters(2)).with(CommanderComponent(ownerId = me)) }
        )
        return Board(driver, me, commander, other)
    }

    fun Board.cast(name: String, color: Color) {
        val spell = driver.putCardInHand(me, name)
        driver.giveMana(me, color, 1)
        driver.castSpell(me, spell, listOf(commander)).error shouldBe null
        driver.bothPass()
    }

    fun Board.countersOnOther() =
        driver.state.getEntity(other)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("a commander returned to hand may go to the command zone instead, and Reyhan triggers") {
        val b = board()
        b.cast("Reyhan Test Bounce", Color.BLUE)

        b.driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe b.me
        b.driver.submitYesNo(b.me, true)
        b.driver.state.getZone(ZoneKey(b.me, Zone.COMMAND)) shouldContain b.commander

        b.driver.submitTargetSelection(b.me, listOf(b.other))
        b.driver.bothPass()
        if (b.driver.pendingDecision is YesNoDecision) b.driver.submitYesNo(b.me, true)
        b.countersOnOther() shouldBe 2
    }

    test("left to go to hand, it reaches the hand and Reyhan does not trigger") {
        val b = board()
        b.cast("Reyhan Test Bounce", Color.BLUE)
        b.driver.submitYesNo(b.me, false)

        b.driver.getHand(b.me) shouldContain b.commander
        b.driver.pendingDecision shouldBe null
        b.driver.state.stack shouldBe emptyList()
        b.countersOnOther() shouldBe 0
    }
})
