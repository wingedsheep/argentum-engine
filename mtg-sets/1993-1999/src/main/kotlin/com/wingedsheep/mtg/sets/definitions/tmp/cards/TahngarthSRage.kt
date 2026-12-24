package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TahngarthSRage = card("Tahngarth's Rage") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+0 as long as it's attacking. Otherwise, it gets -2/-1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        condition = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.attacking())
        ability = ModifyStats(3, 0)
    }

    staticAbility {
        condition = Conditions.Not(Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.attacking()))
        ability = ModifyStats(-2, -1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "209"
        artist = "Hannibal King"
        flavorText = "\"Taste my horns!\"\n—Tahngarth of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36658368-88c8-4c55-8147-f6e581f6af36.jpg?1783946623"
        ruling("2004-10-04", "The effect does not receive a new timestamp when the creature goes from attacking to not attacking or the other way around.")
    }
}
