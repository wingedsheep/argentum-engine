package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val PerrieThePulverizer = card("Perrie, the Pulverizer") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Rhino Soldier"
    power = 3
    toughness = 3
    oracleText = "When Perrie enters, put a shield counter on target creature. (If it would be dealt damage or " +
        "destroyed, remove a shield counter from it instead.)\n" +
        "Whenever Perrie attacks, target creature you control gains trample and gets +X/+X until end of " +
        "turn, where X is the number of different kinds of counters among permanents you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.SHIELD, 1, t)
    }

    val kinds = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent).distinctCounterTypes()

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.ModifyStats(kinds, kinds, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Joshua Raphael"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d438237b-c6f7-44d0-a3e6-6ec7d7465d33.jpg?1783923381"
        ruling("2022-04-29", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
        ruling("2022-04-29", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
        ruling("2022-04-29", "Removing a shield counter in this way isn't the same as regenerating a creature.")
        ruling("2022-04-29", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
        ruling("2022-04-29", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2022-04-29", "“Shield” is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
    }
}
