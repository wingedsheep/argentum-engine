package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SoulChanneling = card("Soul Channeling") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Pay 2 life: Regenerate enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.PayLife(2)
        effect = Effects.Regenerate(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "DiTerlizzi"
        flavorText = "Driven by masters more terrible than the Mercadians could imagine, the dark overseers would pay any price to keep their shipwrights working."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55cd09ef-1655-4a62-b6c5-6eda33d2607a.jpg?1783945945"
    }
}
