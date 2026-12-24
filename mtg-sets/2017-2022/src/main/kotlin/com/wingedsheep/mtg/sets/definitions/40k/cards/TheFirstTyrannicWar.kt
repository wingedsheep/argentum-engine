package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val TheFirstTyrannicWar = card("The First Tyrannic War") {
    manaCost = "{2}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — You may put a creature card from your hand onto the battlefield. If its mana cost contains " +
        "{X}, it enters with a number of +1/+1 counters on it equal to the number of lands you control.\n" +
        "II, III — Double the number of each kind of counter on target creature you control."

    sagaChapter(1) {
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, filter = GameObjectFilter.Creature)
            val creature = chooseUpTo(1, hand, prompt = "Put a creature onto the battlefield")
            ifNotEmpty(creature) {
                run(Effects.Move(
                    creature.asTarget, Zone.BATTLEFIELD, fromZone = Zone.HAND,
                    entryCounters = listOf(EntryCounter(
                        CounterType.PLUS_ONE_PLUS_ONE, GameObjectFilter.Any.hasXInManaCost(), DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count()
                    ))
                ))
            }
        }
    }

    sagaChapter(2) {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.DoubleAllCounters(t)
    }

    sagaChapter(3) {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.DoubleAllCounters(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64c814f3-8d4e-4c64-ad00-fd8b836b48b1.jpg?1783920851"
        ruling("2022-10-07", "If the card you are putting onto the battlefield with the first chapter ability would enter the battlefield as a copy of another permanent, it will get +1/+1 counters this way only if the permanent that it is copying has a mana cost that contains {X}, regardless of the original card's mana cost.")
    }
}
