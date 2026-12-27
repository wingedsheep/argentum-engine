package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TrustworthyScout = card("Trustworthy Scout") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Scout"
    power = 2
    toughness = 2
    oracleText = "{1}{W}, Exile this card from your graveyard: Search your library for a card named Trustworthy Scout, reveal it, put it into your hand, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.ExileSelf)
        activateFromZone = Zone.GRAVEYARD
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.named("Trustworthy Scout"), reveal = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Joseph Meehan"
        flavorText = "\"Don't worry. If you lose me I'll be right behind you.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a65f118-3812-4698-8f43-669ceb6b7982.jpg?1783933152"
    }
}
