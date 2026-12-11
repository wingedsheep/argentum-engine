package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Yavimaya Enchantress — Urza's Destiny #125
 * {2}{G}
 * Creature — Human Druid
 * 2/2
 * This creature gets +1/+1 for each enchantment on the battlefield.
 */
val YavimayaEnchantress = card("Yavimaya Enchantress") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 2
    toughness = 2
    oracleText = "This creature gets +1/+1 for each enchantment on the battlefield."

    staticAbility {
        val enchantments = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Enchantment).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = enchantments,
            toughnessBonus = enchantments
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Matthew D. Wilson"
        flavorText = "From each seed, a world. From each world, a thousand seeds."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9e3934e-6169-416e-92bb-359e41900c3b.jpg?1783946058"
    }
}
