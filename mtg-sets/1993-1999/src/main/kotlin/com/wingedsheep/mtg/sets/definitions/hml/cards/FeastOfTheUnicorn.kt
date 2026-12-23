package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FeastOfTheUnicorn = card("Feast of the Unicorn") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +4/+0."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        ability = ModifyStats(4, 0)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47a"
        artist = "Dennis Detwiller"
        flavorText = "\"Some delicacies are not to be savored, save by the callous.\"\n—Baron Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/096e41d6-79c3-463f-ae63-872c3d8729a7.jpg?1783947293"
    }
}
