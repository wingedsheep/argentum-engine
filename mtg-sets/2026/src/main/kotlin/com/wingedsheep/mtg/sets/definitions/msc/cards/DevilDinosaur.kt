package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DevilDinosaur = card("Devil Dinosaur") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Dinosaur"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Other Dinosaurs you control get +1/+1 and have hexproof. (They can't be the targets of spells or " +
        "abilities your opponents control.)"

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur"), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "719"
        artist = "Wero Gallo"
        flavorText = "\"His kind was never known to run from danger.\"\n—Moon-Boy"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fcb4c268-441f-41cf-8c25-538eefc6a710.jpg?1783903041"
    }
}
