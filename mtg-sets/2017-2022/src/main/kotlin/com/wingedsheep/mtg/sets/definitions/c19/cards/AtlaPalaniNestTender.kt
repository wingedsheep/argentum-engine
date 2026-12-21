package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder

val AtlaPalaniNestTender = card("Atla Palani, Nest Tender") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "RGW"
    typeLine = "Legendary Creature — Human Shaman"
    power = 2
    toughness = 3
    val createEgg = "{2}, {T}: Create a 0/1 green Egg creature token with defender."
    val hatchEgg = "Whenever an Egg you control dies, reveal cards from the top of your library until you reveal a " +
        "creature card. Put that card onto the battlefield and the rest on the bottom of your library in a " +
        "random order."
    oracleText = "$createEgg\n$hatchEgg"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Egg"),
            keywords = setOf(Keyword.DEFENDER),
            imageUri = "https://cards.scryfall.io/normal/front/b/b/bb66de6b-8815-4e6c-a093-18607b003b88.jpg?1783932828"
        )
        description = createEgg
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.withSubtype("Egg").youControl()).dies()
        effect = Effects.Pipeline {
            val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
            reveal(revealed, fromZone = Zone.LIBRARY, toZone = Zone.BATTLEFIELD)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(exclude(revealed, minus = creature), order = CardOrder.Random)
        }
        description = hatchEgg
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "38"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6aa473b-85cd-431d-844b-218368fe955e.jpg?1783932800"
        ruling("2019-08-23", "If Atla Palani dies at the same time as one or more Eggs you control, its last ability triggers for each of those Eggs.")
        ruling("2019-08-23", "If there are no creature cards in your library as Atla Palani's last ability resolves, you reveal your library then put it back in a random order.")
    }
}
