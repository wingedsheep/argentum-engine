package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DeathmaskNezumi = card("Deathmask Nezumi") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat Shaman"
    power = 2
    toughness = 2
    oracleText = "As long as you have seven or more cards in hand, this creature gets +2/+1 and has fear. (It can't be blocked except by artifact creatures and/or black creatures.)"

    val active = Conditions.CardsInHandAtLeast(7)

    staticAbility {
        condition = active
        ability = ModifyStats(2, 1, GroupFilter.source())
    }

    staticAbility {
        condition = active
        ability = GrantKeyword(Keyword.FEAR, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Daren Bader"
        flavorText = "\"We had him cornered, we did . . . and, well, you know what they say about rats.\"\n—Araba patrol survivor"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/743e38d1-b1cd-4828-ad3d-529a9f882115.jpg?1783944156"
    }
}
