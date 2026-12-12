package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Emblem of the Warmind
 * {1}{R}
 * Enchantment — Aura
 *
 * Enchant creature you control
 * Creatures you control have haste.
 *
 * The haste goes to every creature its controller has, not just the enchanted one.
 */
val EmblemOfTheWarmind = card("Emblem of the Warmind") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Creatures you control have haste."

    auraTarget = TargetObject(filter = TargetFilter.Creature.youControl())

    staticAbility {
        ability = GrantKeyword(
            keyword = Keyword.HASTE,
            filter = GroupFilter(GameObjectFilter.Creature.youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "Paolo Parente"
        flavorText = "\"It takes but one spark to ignite a parched forest. Our hearts, I fear, are too dry for this new visitor.\"\n—Elek Longbeard"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03ab2a41-315b-439c-b02c-f12335fc903a.jpg"
    }
}
