package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GuardiansMagemark = card("Guardian's Magemark") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature\n" +
        "Creatures you control that are enchanted get +1/+1."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    val enchanted = GameObjectFilter.Creature.youControl().enchanted()

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(enchanted))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Brandon Kitkouski"
        flavorText = "The soldier moved with fluid poise, his awareness extending far beyond five senses."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86a688e9-28ec-4604-8705-46549402a6f8.jpg"
    }
}
