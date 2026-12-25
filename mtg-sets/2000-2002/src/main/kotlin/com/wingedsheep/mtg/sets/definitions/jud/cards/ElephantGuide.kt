package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ElephantGuide = card("Elephant Guide") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3.\n" +
        "When enchanted creature dies, create a 3/3 green Elephant creature token."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.CreateToken(
            power = 3, toughness = 3,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Elephant"),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d3a7226-f574-430e-9b8f-4e531a21540f.jpg"
        ruling("2016-06-08", "The Aura’s controller creates the Elephant, even if an opponent controlled the creature.")
    }
}
