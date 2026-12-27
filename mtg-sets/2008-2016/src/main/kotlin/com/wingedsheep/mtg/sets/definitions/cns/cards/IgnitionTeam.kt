package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val IgnitionTeam = card("Ignition Team") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it, where X is the number of tapped lands on the battlefield.\n" +
        "{2}{R}, Remove a +1/+1 counter from this creature: Target land becomes a 4/4 red Elemental creature until end of turn. It's still a land."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Land.tapped()).count()))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Land)
        effect = Effects.BecomeCreature(t, 4, 4, creatureTypes = setOf("Elemental"), colors = setOf("RED"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dc89eb3-4497-4f05-8fed-d378b6e425ca.jpg?1783939373"
        ruling("2014-05-29", "Ignition Team’s ability doesn’t affect the land’s name or any other types, subtypes, or supertypes (such as basic or legendary) the land may have. The land will also keep any abilities it had.")
        ruling("2014-05-29", "Copies of the affected land won’t be 4/4 red Elemental creatures. For example, if the target land is a basic Mountain, a copy of that creature would just be a basic Mountain.")
        ruling("2014-05-29", "Effects that modify power and/or toughness without setting them to a specific value (like the one created by Giant Growth), power and toughness changes from counters, and effects that switch a creature’s power and toughness will continue to apply. This may happen if the land was already a creature when the ability resolved.")
        ruling("2014-05-29", "This doesn’t count as a creature entering the battlefield. The land was already on the battlefield; it only changed types.")
        ruling("2014-05-29", "If the target land hasn’t been under its controller’s control continuously since the beginning of their most recent turn, that land won’t be able to attack and its {T} abilities can’t be activated. In most cases, that means it will no longer be able to be tapped for mana that turn.")
    }
}
