package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PhyrexianBoon = card("Phyrexian Boon") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+1 as long as it's black. Otherwise, it gets -1/-2."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isBlack = Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.withColor(Color.BLACK))
    staticAbility {
        ability = ModifyStats(2, 1)
        condition = isBlack
    }
    staticAbility {
        ability = ModifyStats(-1, -2)
        condition = Conditions.Not(isBlack)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58a"
        artist = "Mark Tedin"
        flavorText = "\"Phyrexia's touch is painful to all but the blackest of hearts.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9734708-d8e3-4d72-86b9-dd91fcfab5b4.jpg?1783947185"
    }
}
