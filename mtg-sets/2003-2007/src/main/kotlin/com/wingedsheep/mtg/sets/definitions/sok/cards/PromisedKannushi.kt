package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val PromisedKannushi = card("Promised Kannushi") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "Soulshift 7 (When this creature dies, you may return target Spirit card with mana value 7 or less from your graveyard to your hand.)"

    soulshift(7)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "Matt Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7aac4236-9573-4cff-88d9-711a56da4346.jpg?1783944136"
        ruling("2005-06-01", "Yes, Soulshift 7. Promised Kannushi can return any Spirit with mana value of 7 or less. However, Promised Kannushi is a Human Druid, not a Spirit.")
    }
}
