package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Entangling Vines
 * {3}{G}
 * Enchantment — Aura
 * Enchant tapped creature
 * Enchanted creature doesn't untap during its controller's untap step.
 */
val EntanglingVines = card("Entangling Vines") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant tapped creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step."

    auraTarget = TargetObject(filter = TargetFilter.TappedCreature)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "181"
        artist = "Thomas M. Baxa"
        flavorText = "Every living thing has roots in nature. Sometimes nature gets its roots into you."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f717a468-696c-4a84-b943-75046138f2bf.jpg"
    }
}
