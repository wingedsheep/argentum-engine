package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject


/**
 * Treetop Bracers
 * {1}{G}
 * Enchantment — Aura
 * Enchant creature (Target a creature as you cast this. This card enters attached to that creature.)
 * Enchanted creature gets +1/+1 and can't be blocked except by creatures with flying.
 */
val TreetopBracers = card("Treetop Bracers") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature (Target a creature as you cast this. This card enters attached to that creature.)\nEnchanted creature gets +1/+1 and can't be blocked except by creatures with flying."
    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        ability = ModifyStats(1, 1)
    }
    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING),
            filter = GroupFilter.attachedCreature()
        )
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Heather Hudson"
        flavorText = "Gravity is truly what you make of it."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6d85032-26e9-44af-ab52-56d9c24e337d.jpg"
    }
}
