package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MaryReadAndAnneBonny = card("Mary Read and Anne Bonny") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Creature — Human Assassin Pirate"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "{T}: Draw a card, then discard a card.\n" +
        "Whenever you discard an Island, Pirate, or Vehicle card, create a tapped Treasure token."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DrawCards(1) then Effects.Discard(1)
    }

    triggeredAbility {
        trigger = Triggers.you.discards(GameObjectFilter.Any.withAnySubtype("Island", "Pirate", "Vehicle"))
        effect = Effects.CreateTreasure(tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Wangjie Li"
        flavorText = "\"Pirating might be seen as a man's life, but I guarantee: it's the most liberty a woman's going to find in this world.\"\n—Anne Bonny"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/116bf8c6-8488-4eff-b350-b3ea821353b1.jpg?1783910969"
        ruling("2024-07-05", "If you discard a card with one or more of the types  listed in Mary Read and Anne Bonny’s last ability, the ability will still trigger only once for that discarded card.")
    }
}
