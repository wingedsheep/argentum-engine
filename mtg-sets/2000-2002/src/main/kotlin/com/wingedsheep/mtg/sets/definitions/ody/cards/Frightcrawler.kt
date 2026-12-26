package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Frightcrawler = card("Frightcrawler") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 1
    toughness = 1
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +2/+2 " +
        "and can't block."

    keywords(Keyword.FEAR)

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(2, 2, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = CantBlock(GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "138"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d79129e7-6cc4-4060-8b76-3afbd2e0d456.jpg?1783945247"
    }
}
