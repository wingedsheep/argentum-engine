package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CloudDjinn = card("Cloud Djinn") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn"
    power = 5
    toughness = 4
    oracleText = "Flying\n" +
        "This creature can block only creatures with flying."

    keywords(Keyword.FLYING)
    staticAbility {
        ability = CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Mike Dringenberg"
        flavorText = "As elusive as the footprint of a djinn\n—Suq'Ata expression"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c857a151-45fe-43af-a9be-a93d26f220f3.jpg?1783946742"
    }
}
