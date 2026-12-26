package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val InfiltratorsMagemark = card("Infiltrator's Magemark") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Creatures you control that are enchanted get +1/+1 and can't be blocked except by creatures with defender."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    val enchanted = GameObjectFilter.Creature.youControl().enchanted()

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(enchanted))
    }

    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER),
            filter = GroupFilter(enchanted),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Brandon Kitkouski"
        flavorText = "\"In secrecy is strength. None can oppose one who cannot be found.\"\n—Szadek"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e63a62b7-7c66-422d-8588-d48ec49de127.jpg"
    }
}
