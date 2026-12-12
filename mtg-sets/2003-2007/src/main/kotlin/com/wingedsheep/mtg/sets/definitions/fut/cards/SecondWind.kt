package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Second Wind
 * {2}{U}
 * Enchantment — Aura
 *
 * Enchant creature
 * {T}: Tap enchanted creature.
 * {T}: Untap enchanted creature.
 *
 * The {T} costs tap the Aura itself, so it needs its own untap before it can be used again.
 */
val SecondWind = card("Second Wind") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{T}: Tap enchanted creature.\n" +
        "{T}: Untap enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Tap(EffectTarget.EnchantedCreature)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Untap(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Matt Stewart"
        flavorText = "Vindr stormchasers believe that the same ancient forces that move the winds can also move mortal minds and hearts."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/061d2f8f-1166-4579-9609-d8ba5db79172.jpg"
    }
}
