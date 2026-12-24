package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VowOfMalice = card("Vow of Malice") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2, has intimidate, and can't attack you or planeswalkers you control. " +
        "(A creature with intimidate can't be blocked except by artifact creatures and/or creatures that " +
        "share a color with it.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EnchantedCreature)
    }
    staticAbility {
        ability = GrantKeyword(Keyword.INTIMIDATE, Filters.EnchantedCreature)
    }
    staticAbility {
        ability = CantAttackYou(Filters.EnchantedCreature, coversPlaneswalkers = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "107"
        artist = "Jesper Ejsing"
        flavorText = "\"I grant you blades—on the condition that they are not pointed at me.\"\n—Damia, Sage of Stone"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d56090e-afae-4d5a-9213-186d0e867bd0.jpg?1783941215"
    }
}
