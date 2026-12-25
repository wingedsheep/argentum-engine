package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AvacynsMemorial = card("Avacyn's Memorial") {
    manaCost = "{5}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact"
    oracleText = "Indestructible\n" +
        "Other legendary permanents you control have indestructible."

    keywords(Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Permanent.legendary().youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "31"
        artist = "Kasia 'Kafis' Zielińska"
        flavorText = "They had no marble, so the faithful repaired her likeness with wood, straw, twine, and clay."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8134a08-4c7f-419e-940d-95bc9f630ae2.jpg?1783925373"
    }
}
