package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TeferisCurse = card("Teferi's Curse") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact or creature\n" +
        "Enchanted permanent has phasing. (It phases in or out before its controller untaps during each of " +
        "their untap steps. While it's phased out, it's treated as though it doesn't exist.)"

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature))
    staticAbility { ability = GrantKeyword(Keyword.PHASING) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Robert Bliss"
        flavorText = "\"Stepping through time is like riding a camel. It may get you where you want to go, but the ride is rarely pleasant.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb813ef5-8441-4024-a585-1ea24145e1bd.jpg?1783947103"
    }
}
