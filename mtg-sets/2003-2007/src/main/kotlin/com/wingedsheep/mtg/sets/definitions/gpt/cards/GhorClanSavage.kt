package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GhorClanSavage = card("Ghor-Clan Savage") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Berserker"
    power = 2
    toughness = 3
    oracleText = "Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with three +1/+1 counters on it.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(3))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Greg Staples"
        flavorText = "The snap of sinew. The crunch of bone. A cry for mercy. These are the music of the Gruul."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d77ad353-7543-4d65-bf02-33f66abaf14b.jpg"
    }
}
