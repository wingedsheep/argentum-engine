package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Fylgja = card("Fylgja") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "This Aura enters with four healing counters on it.\n" +
        "Remove a healing counter from this Aura: Prevent the next 1 damage that would be dealt to " +
        "enchanted creature this turn.\n" +
        "{2}{W}: Put a healing counter on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(EntersWithCounters(counterType = CounterType.HEALING, count = 4, selfOnly = true))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.HEALING)
        effect = Effects.PreventNextDamage(1, EffectTarget.EnchantedCreature)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        effect = Effects.AddCounters(CounterType.HEALING, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c6358a1-37f0-4b40-93d4-4f1652c38404.jpg?1783947525"
    }
}
