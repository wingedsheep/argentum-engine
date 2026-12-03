package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Bonds of Quicksilver
 * {3}{U}
 * Enchantment — Aura
 * Flash
 * Enchant creature
 * Enchanted creature doesn't untap during its controller's untap step.
 *
 * The lock is [AbilityFlag.DOESNT_UNTAP] granted to the enchanted creature (Bitter Chill's shape,
 * without the tap on entry).
 */
val BondsOfQuicksilver = card("Bonds of Quicksilver") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Steven Belledin"
        flavorText = "The sea's reach extends beyond its shores."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c071dca0-fccb-48b8-b65a-74741b12e3f0.jpg?1783941740"
    }
}
