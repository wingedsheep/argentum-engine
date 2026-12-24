package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CardBuilder
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.TriggerSpec
import io.kotest.matchers.shouldBe

/**
 * Specs for trigger events: a permanent of yours gives you {E} each time its trigger goes off, so the
 * energy you end up with is the number of times it did.
 */

/** "Whenever [trigger], you get {E}." */
fun CardBuilder.countsEach(trigger: TriggerSpec) =
    triggeredAbility { this.trigger = trigger; effect = Effects.GetEnergy(1) }

/** [event] sets off your [trigger] exactly [times] times, and your opponent's not at all unless [theirs] says so. */
fun RulesTest.Section.fires(words: String, trigger: TriggerSpec, times: Int = 1, players: Int = 2, theirs: Int = 0, event: Game.() -> Unit) =
    fact(words, players) {
        val watcher = enchantment { countsEach(trigger) }
        you.controls(watcher)
        opponent.controls(watcher)
        event()
        resolve()
        decision shouldBe null
        (you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)) shouldBe (times to theirs)
    }

/** What [event] does to a 2/2 creature that also has [text] sets off its own [trigger] exactly [times] times, and its opponent's twin's never. */
fun RulesTest.Section.itself(
    words: String,
    trigger: TriggerSpec,
    times: Int = 1,
    text: CardBuilder.() -> Unit = {},
    event: Game.(Obj) -> Unit,
) = fact(words) {
    val twin = creature(2, 2) { countsEach(trigger); text() }
    opponent.controls(twin)
    event(you.controls(twin))
    resolve()
    decision shouldBe null
    (you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)) shouldBe (times to 0)
}

/** You venture through the Tomb of Annihilation, room by room, until it's completed. */
fun Game.completeADungeon() {
    val before = count(DynamicAmounts.dungeonsCompleted())
    you.does(Effects.VentureIntoTheDungeon())
    chooseOption("Tomb of Annihilation")
    while (count(DynamicAmounts.dungeonsCompleted()) == before) {
        when (val asked = decision) {
            is ChooseOptionDecision -> chooseOption(asked.options.lastIndex)
            is SelectCardsDecision -> choose(*asked.options.take(asked.minSelections).map(::obj).toTypedArray())
            null -> if (stackSize > 0) resolve() else you.does(Effects.VentureIntoTheDungeon())
            else -> error("Unexpected on the way through a dungeon: $asked")
        }
    }
}
