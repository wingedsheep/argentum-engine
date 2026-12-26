package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MetamorphicWurm = card("Metamorphic Wurm") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant Wurm"
    power = 3
    toughness = 3
    oracleText = "Threshold — This creature gets +4/+4 as long as there are seven or more cards in your graveyard."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(4, 4, GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "250"
        artist = "Thomas M. Baxa"
        flavorText = "Only a handful have seen it transform. Or, from the wurm's perspective, only a mouthful."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f47e020a-ed73-465a-b7eb-a4eeccd096cc.jpg?1783945216"
    }
}
