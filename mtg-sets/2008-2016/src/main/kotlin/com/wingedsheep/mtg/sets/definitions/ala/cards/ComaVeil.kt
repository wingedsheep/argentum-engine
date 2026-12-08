package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Coma Veil — Shards of Alara #36
 * {4}{U} · Enchantment — Aura
 *
 * Enchant artifact or creature
 * Enchanted permanent doesn't untap during its controller's untap step.
 *
 * Malfunction's shape without the enter-tap trigger.
 */
val ComaVeil = card("Coma Veil") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact or creature\n" +
        "Enchanted permanent doesn't untap during its controller's untap step."

    auraTarget = TargetObject(filter = TargetFilter.CreatureOrArtifact)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Dan Murayama Scott"
        flavorText = "Etherium does not know sleep. Only magic can teach it the resting state of cold steel."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d5b820c-fd07-4e1f-9451-da9267347acd.jpg?1783942575"
        ruling("2008-10-01", "Coma Veil may target and may enchant an untapped artifact or creature.")
    }
}
