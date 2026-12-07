package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aven Mimeomancer
 * {1}{W}{U}
 * Creature — Bird Wizard
 * 3/1
 * Flying
 * At the beginning of your upkeep, you may put a feather counter on target creature. If you do,
 * that creature has base power and toughness 3/1 and has flying for as long as it has a feather
 * counter on it.
 *
 * Oracle errata: the printed card had a static "each creature with a feather counter on it is 3/1
 * and has flying"; the current wording makes it a resolution-created effect on the *targeted*
 * creature, keyed to that creature's feather counters rather than to Mimeomancer — it outlives the
 * Mimeomancer and never follows counters moved elsewhere (rulings).
 *
 * Both halves are floating effects with [Duration.WhileAffectedHasCounter], so the 3/1 is a real
 * layer 7b set (timestamped at resolution — later setters still win, modifiers and counters still
 * apply) and flying is a layer 6 grant; losing the last feather counter ends both for good.
 */
val AvenMimeomancer = card("Aven Mimeomancer") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Bird Wizard"
    power = 3
    toughness = 1
    oracleText = "Flying\nAt the beginning of your upkeep, you may put a feather counter on target " +
        "creature. If you do, that creature has base power and toughness 3/1 and has flying for as " +
        "long as it has a feather counter on it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter.Creature)
        optional = true
        effect = Effects.AddCounters(CounterType.FEATHER, 1, creature) then
            Effects.SetBasePowerAndToughness(
                power = 3,
                toughness = 1,
                target = creature,
                duration = Duration.WhileAffectedHasCounter(CounterType.FEATHER)
            ) then
            Effects.GrantKeyword(
                keyword = Keyword.FLYING,
                target = creature,
                duration = Duration.WhileAffectedHasCounter(CounterType.FEATHER)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Jesper Ejsing"
        flavorText = "\"If the skies are our only refuge, I will see all of us take wing.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49876185-e23d-4137-8612-1347da3a1df6.jpg?1783942442"
        ruling("2009-10-01", "The effect from the ability overwrites other effects that set power and/or toughness if and only if those effects existed before the ability resolved. It will not overwrite effects that modify power or toughness (whether from a static ability, counters, or a resolved spell or ability), nor will it overwrite effects that set power and toughness which come into existence after the ability resolves. Effects that switch the creature's power and toughness are always applied after any other power or toughness changing effects, including this one, regardless of the order in which they are created.")
        ruling("2009-05-01", "If the second ability affects a creature, it doesn't cause that creature to lose any of its abilities. It just gives that creature flying as well.")
        ruling("2009-05-01", "The affected creature remains 3/1 and has flying as long as it has a feather counter on it. The effect continues even if Aven Mimeomancer leaves the battlefield.")
        ruling("2009-05-01", "If all feather counters on a creature are moved to a different creature, the ability doesn't follow them. The first creature stops being affected by the ability because it no longer has a feather counter on it. The second creature is not affected by the ability because Aven Mimeomancer didn't target it.")
    }
}
