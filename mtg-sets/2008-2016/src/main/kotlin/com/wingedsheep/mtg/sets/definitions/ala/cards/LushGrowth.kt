package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Lush Growth — Shards of Alara #136
 * {G} · Enchantment — Aura
 *
 * Enchant land
 * Enchanted land is a Mountain, Forest, and Plains.
 *
 * Spreading Seas' land-type overwrite with three types: a [SetLandTypesForGroup] scoped to the
 * enchanted land. The land loses its other land types and printed abilities (CR 305.7) and taps
 * for {R}, {G}, or {W} through the intrinsic mana abilities of its new types.
 */
val LushGrowth = card("Lush Growth") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\nEnchanted land is a Mountain, Forest, and Plains."

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = SetLandTypesForGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            landTypes = setOf("Mountain", "Forest", "Plains"),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Jesper Ejsing"
        flavorText = "Naya's bounty spills over upon itself. Each leaf and flower struggles against the next with thrashing thorns, acidic pollen, and strangling roots."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d62047f2-a41f-44b5-a6bc-28e35fad093b.jpg?1783942552"
        ruling("2008-10-01", "The enchanted land loses its existing land types and any abilities printed on it. It now has the ability to tap to add {R}, {G}, or {W}. Lush Growth doesn't change the enchanted land's name or whether it's legendary or basic.")
    }
}
