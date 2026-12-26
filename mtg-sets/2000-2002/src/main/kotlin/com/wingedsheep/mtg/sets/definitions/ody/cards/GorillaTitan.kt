package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GorillaTitan = card("Gorilla Titan") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "This creature gets +4/+4 as long as there are no cards in your graveyard."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(4, 4, GroupFilter.source()),
            condition = Conditions.Not(Conditions.CardsInGraveyardAtLeast(1))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "241"
        artist = "Heather Hudson"
        flavorText = "\"I want a banana *this* big!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/3/435d9562-8f2b-43fe-ba21-8f5896378280.jpg?1783945218"
    }
}
