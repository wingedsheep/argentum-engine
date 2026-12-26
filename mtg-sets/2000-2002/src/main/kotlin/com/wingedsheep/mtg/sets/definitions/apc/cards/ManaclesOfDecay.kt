package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ManaclesOfDecay = card("Manacles of Decay") {
    manaCost = "{1}{W}"
    colorIdentity = "WBR"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack.\n" +
        "{B}: Enchanted creature gets -1/-1 until end of turn.\n" +
        "{R}: Enchanted creature can't block this turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(GroupFilter.attachedCreature())
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(-1, -1, EffectTarget.EnchantedCreature)
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.CantBlock(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3da5010-78b6-426f-aeb4-73c21d2af581.jpg?1783945356"
    }
}
