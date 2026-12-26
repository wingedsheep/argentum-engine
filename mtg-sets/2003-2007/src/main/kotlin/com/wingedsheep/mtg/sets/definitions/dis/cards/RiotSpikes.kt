package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RiotSpikes = card("Riot Spikes") {
    manaCost = "{B/R}"
    colorIdentity = "BR"
    typeLine = "Enchantment — Aura"
    oracleText = "({B/R} can be paid with either {B} or {R}.)\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +2/-1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, -1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Christopher Moeller"
        flavorText = "Most auramancers would have let the spikes hover just above the skin. Having the spikes rip through the skin from beneath was a touch added by Rakdos himself."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63d0f909-9906-4ff7-9b10-9d817f20d8a9.jpg?1783943387"
    }
}
