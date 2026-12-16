package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Aether Web — Time Spiral #189
 * {1}{G}
 * Enchantment — Aura
 * Flash
 * Enchant creature
 * Enchanted creature gets +1/+1, has reach, and can block creatures with shadow as though they
 * didn't have shadow.
 *
 * The block permission names its blockers explicitly (`attachedCreature()`): combat statics default
 * to the source, which on an Aura would be inert.
 */
val AetherWeb = card("Aether Web") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +1/+1, has reach, and can block creatures with shadow as though they didn't have shadow. " +
        "(Creatures with reach can block creatures with flying.)"

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 1)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.REACH)
    }

    staticAbility {
        ability = CanBlockAsThough(
            GameObjectFilter.Creature.withKeyword(Keyword.SHADOW),
            BlockingAssumption.AttackerLacks(Keyword.SHADOW),
            GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "189"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce9a6af9-1b39-41e1-bd71-210700b7608b.jpg?1783943214"
    }
}
