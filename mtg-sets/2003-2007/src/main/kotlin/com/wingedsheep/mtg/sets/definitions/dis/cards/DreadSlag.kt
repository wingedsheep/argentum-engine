package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DreadSlag = card("Dread Slag") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Horror"
    power = 9
    toughness = 9
    oracleText = "Trample\n" +
        "This creature gets -4/-4 for each card in your hand."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.cardsInYourHand() * -4,
            toughnessBonus = DynamicAmounts.cardsInYourHand() * -4
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Anthony S. Waters"
        flavorText = "A thousand phobias sopped from the city and wrung from Rix Maadi as one."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3cdad60-3a73-49ac-bbbd-679254b6ba9e.jpg?1783943403"
    }
}
