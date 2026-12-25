package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CrownOfFlames = card("Crown of Flames") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{R}: Enchanted creature gets +1/+0 until end of turn.\n" +
        "{R}: Return this Aura to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.EnchantedCreature)
        description = "{R}: Enchanted creature gets +1/+0 until end of turn."
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
        description = "{R}: Return this Aura to its owner's hand."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "169"
        artist = "William O'Connor"
        flavorText = "It is the forge of kings."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2c82741-2869-41f9-82f4-6ed88756e2fd.jpg?1783946631"
    }
}
