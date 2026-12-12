package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Gift of Granite
 * {W}
 * Enchantment — Aura
 *
 * Flash (You may cast this spell any time you could cast an instant.)
 * Enchant creature
 * Enchanted creature gets +0/+2.
 */
val GiftOfGranite = card("Gift of Granite") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +0/+2."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(0, 2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Hideaki Takamura"
        flavorText = "The blessing adds both protection to the recipient and weightlessness to the stone."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7b5231b-aed9-4b88-aba5-43e57a705dc5.jpg"
    }
}
