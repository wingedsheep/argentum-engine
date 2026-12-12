package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Flowstone Embrace
 * {1}{R}
 * Enchantment — Aura
 *
 * Enchant creature
 * {T}: Enchanted creature gets +2/-2 until end of turn.
 *
 * The {T} cost taps the Aura itself, never the enchanted creature.
 */
val FlowstoneEmbrace = card("Flowstone Embrace") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{T}: Enchanted creature gets +2/-2 until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ModifyStats(2, -2, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Vance Kovacs"
        flavorText = "\"The seventh symbol, the Mark of Stone, stores the power of ancient Rath.\"\n—*Tome of Elemental Mastery*"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3969cc7-92b9-45cd-9a4f-d94c2178a04d.jpg"
    }
}
