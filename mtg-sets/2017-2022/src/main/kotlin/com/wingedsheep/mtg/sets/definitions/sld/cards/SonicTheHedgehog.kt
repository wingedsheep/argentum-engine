package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SonicTheHedgehog = card("Sonic the Hedgehog") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Hedgehog Warrior"
    power = 2
    toughness = 4
    oracleText = "Haste\n" +
        "Gotta Go Fast — Whenever Sonic the Hedgehog attacks, put a +1/+1 counter on each creature you control with flash or haste.\n" +
        "Whenever a creature you control with flash or haste is dealt damage, create a tapped Treasure token."

    keywords(Keyword.HASTE)

    val fast = GameObjectFilter.Creature.youControl() and
        (GameObjectFilter.Any.withKeyword(Keyword.FLASH) or GameObjectFilter.Any.withKeyword(Keyword.HASTE))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(fast)) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
        description = "Gotta Go Fast — Whenever Sonic the Hedgehog attacks, put a +1/+1 counter on each creature you control with flash or haste."
    }

    triggeredAbility {
        trigger = Triggers.a(fast).isDealtDamage()
        effect = Effects.CreateTreasure(tapped = true)
        description = "Whenever a creature you control with flash or haste is dealt damage, create a tapped Treasure token."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2087"
        artist = "Evan Stanley"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/072a0e6f-e636-4ce1-a253-580ab956410e.jpg?1783906090"
    }
}
