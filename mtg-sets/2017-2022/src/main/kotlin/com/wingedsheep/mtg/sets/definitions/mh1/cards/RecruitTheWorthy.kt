package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val RecruitTheWorthy = card("Recruit the Worthy") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Create a 1/1 white Soldier creature token."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            colors = setOf(Color.WHITE), creatureTypes = setOf("Soldier")
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Joe Slucher"
        flavorText = "For peace of mind, they mustered for war."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb025c0c-7fdf-4f71-afd5-ef11cd2804eb.jpg?1783933157"
    }
}
