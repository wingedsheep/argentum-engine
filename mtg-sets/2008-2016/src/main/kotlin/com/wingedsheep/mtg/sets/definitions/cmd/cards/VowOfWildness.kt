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

val VowOfWildness = card("Vow of Wildness") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3, has trample, and can't attack you or planeswalkers you control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3, Filters.EnchantedCreature)
    }
    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, Filters.EnchantedCreature)
    }
    staticAbility {
        ability = CantAttackYou(Filters.EnchantedCreature, coversPlaneswalkers = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "178"
        artist = "Jim Pavelec"
        flavorText = "\"Savagery is the birthright of every creature that draws breath—or wishes it could.\"\n—Karador, Ghost Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5138692-4308-431d-8700-e256886fc03e.jpg?1783941186"
    }
}
