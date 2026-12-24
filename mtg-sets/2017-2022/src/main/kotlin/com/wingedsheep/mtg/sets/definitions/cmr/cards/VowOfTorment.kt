package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VowOfTorment = card("Vow of Torment") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2, has menace, and can't attack you or planeswalkers you control. (It " +
        "can't be blocked except by two or more creatures.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EnchantedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, Filters.EnchantedCreature)
    }

    staticAbility {
        ability = CantAttackYou(Filters.EnchantedCreature, coversPlaneswalkers = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "159"
        artist = "Taylor Ingvarsson"
        flavorText = "\"Peace is a privilege you haven't earned.\"\n—Tevesh Szat"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae74624e-3850-4153-b682-d044272269c1.jpg?1783928823"
    }
}
