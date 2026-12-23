package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GuardianAugmenter = card("Guardian Augmenter") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Commander creatures you control get +2/+2.\n" +
        "Commanders you control have hexproof."

    keywords(Keyword.FLASH)

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.commander().youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, GroupFilter(GameObjectFilter.Permanent.commander().youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Uros Sljivic"
        flavorText = "After years of research, he finally unlocked the formula for the perfect punch."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49b75001-edb5-4b07-87a8-3acd274da2f4.jpg?1796556295"
        ruling("2021-04-16", "Being a commander is not a copiable characteristic; these effects do not apply to copies of a player's commander.")
        ruling("2021-04-16", "These effects apply to any commanders you control, not just your own commander.")
    }
}
