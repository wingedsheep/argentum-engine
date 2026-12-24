package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Torment = card("Torment") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -3/-0."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(-3, 0)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Paolo Parente"
        flavorText = "\"Volrath has killed me. All that remains of me is the scar!\"\n—Tahngarth"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe74a415-ea8f-4f16-8889-ae649f1483b2.jpg?1783946559"
    }
}
