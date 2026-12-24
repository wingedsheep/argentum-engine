package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val AncestralMask = card("Ancestral Mask") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2 for each other enchantment on the battlefield."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val bonus = DynamicAmount.Multiply(
        DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Enchantment, excludeSelf = true).count(), 2
    )

    staticAbility {
        ability = GrantDynamicStats(Filters.EnchantedCreature, bonus, bonus)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "229"
        artist = "Massimiliano Frezzato"
        flavorText = "The masks, like the ancient trees they're grown from, lend strength to the dryads."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1203f98a-fb6e-4f16-88e3-553eba177450.jpg?1783945930"
    }
}
