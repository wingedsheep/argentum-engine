package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Claws of Valakut — Worldwake #75 (canonical printing)
 * {1}{R}{R} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +1/+0 for each Mountain you control and has first strike.
 */
val ClawsOfValakut = card("Claws of Valakut") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+0 for each Mountain you control and has first strike."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)
            ).count(),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Igor Kieryluk"
        flavorText = "\"Swords may sunder. Shields may fail. My will is stronger than steel, and my flesh and bone far more deadly.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c85fb3ef-be24-4ea4-9f0e-0bb73f8baf90.jpg?1783942052"
    }
}
