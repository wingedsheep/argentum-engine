package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KrosanBeast = card("Krosan Beast") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Squirrel Beast"
    power = 1
    toughness = 1
    oracleText = "Threshold — This creature gets +7/+7 as long as there are seven or more cards in your graveyard."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(7, 7, GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "248"
        artist = "Kev Walker"
        flavorText = "Those who see the squirrels go underground in the winter aren't ready for what emerges in the spring."
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af822507-fd4c-454b-ab07-106c81c535bf.jpg?1783945217"
    }
}
