package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Griffin Guide — Time Spiral #21
 * {2}{W} · Enchantment — Aura · Uncommon
 *
 * Enchant creature
 * Enchanted creature gets +2/+2 and has flying.
 * When enchanted creature dies, create a 2/2 white Griffin creature token with flying.
 */
val GriffinGuide = card("Griffin Guide") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2 and has flying.\n" +
        "When enchanted creature dies, create a 2/2 white Griffin creature token with flying."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Griffin"),
            keywords = setOf(Keyword.FLYING),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e19a15d9-5899-4b84-9c00-345b19df53ae.jpg?1783943253"
        ruling("2022-12-08", "If Griffin Guide and the enchanted creature go to the graveyard at the same time, Griffin Guide's last ability will trigger.")
    }
}
