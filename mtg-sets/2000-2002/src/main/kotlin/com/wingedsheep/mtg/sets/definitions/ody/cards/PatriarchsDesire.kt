package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PatriarchsDesire = card("Patriarch's Desire") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/-2.\n" +
        "Threshold — Enchanted creature gets an additional +2/-2 as long as there are seven or more cards " +
        "in your graveyard."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, -2)
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(2, -2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "156"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/309bc2e7-bece-493d-b7ab-0e08a9f40909.jpg?1783945240"
    }
}
