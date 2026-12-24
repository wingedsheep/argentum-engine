package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FlowstoneBlade = card("Flowstone Blade") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{R}: Enchanted creature gets +1/-1 until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Allen Williams"
        flavorText = "\"Remember the fable of the elf who came upon a cave of gold. In trying to free the largest piece, she was crushed by its weight.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab9781fd-10c9-4790-8279-51c3cc6653cf.jpg?1783946557"
    }
}
