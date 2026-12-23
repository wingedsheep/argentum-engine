package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SpectralShield = card("Spectral Shield") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +0/+2 and can't be the target of spells."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(0, 2)
    }

    staticAbility {
        ability = CardsInZonesCantBeTargeted(
            zones = setOf(Zone.BATTLEFIELD),
            filter = GameObjectFilter.Any.attachedToBySource(),
            spellFilter = GameObjectFilter.Any
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "302"
        artist = "Margaret Organ-Kean"
        flavorText = "\"What can be a stronger shield than concealment? Have you ever defeated an enemy you didn't know existed?\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fe0a783-d086-4dc8-ae4a-59f3c2daaca0.jpg?1783947464"
        ruling("2009-10-01", "The enchanted creature can still be the target of abilities.")
    }
}
