package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.IsAllCreatureTypes
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OmoQueenOfVesuva = card("Omo, Queen of Vesuva") {
    manaCost = "{2}{G/U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Shapeshifter Noble"
    power = 1
    toughness = 5
    oracleText = "Whenever Omo enters or attacks, put an everything counter on each of up to one target land and up " +
        "to one target creature.\n" +
        "Each land with an everything counter on it is every land type in addition to its other types.\n" +
        "Each nonland creature with an everything counter on it is every creature type."

    val everything = CounterType("EVERYTHING")

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val land = target(TargetFilter.Land, optional = true)
        val creature = target(TargetFilter.Creature, optional = true)
        effect = Effects.AddCounters(everything, 1, land) then Effects.AddCounters(everything, 1, creature)
    }

    staticAbility {
        ability = GrantAdditionalTypesToGroup(
            filter = GroupFilter(GameObjectFilter.Land.withCounter(everything)),
            addSubtypes = Subtype.ALL_LAND_TYPES.toList(),
        )
    }

    staticAbility {
        ability = IsAllCreatureTypes(GroupFilter((GameObjectFilter.Creature and GameObjectFilter.Nonland).withCounter(everything)))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Alex Brock"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5d1c814-4c22-4917-95ae-dffaf491db32.jpg?1783911439"
        ruling("2024-06-07", "Omo's second ability grants every land type to lands with everything counters on them, not just basic land types. The full list of land types can be found in the Comprehensive Rules of Magic.")
    }
}
