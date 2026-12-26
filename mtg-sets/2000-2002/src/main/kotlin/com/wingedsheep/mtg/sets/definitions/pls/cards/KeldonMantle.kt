package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KeldonMantle = card("Keldon Mantle") {
    manaCost = "{1}{R}"
    colorIdentity = "BRG"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{B}: Regenerate enchanted creature.\n" +
        "{R}: Enchanted creature gets +1/+0 until end of turn.\n" +
        "{G}: Enchanted creature gains trample until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.EnchantedCreature)
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.EnchantedCreature)
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35bb73df-f488-468c-a9ad-72f52c8da3dc.jpg?1783945616"
    }
}
