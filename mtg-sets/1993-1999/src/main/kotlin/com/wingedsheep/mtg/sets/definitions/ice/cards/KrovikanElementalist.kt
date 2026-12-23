package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KrovikanElementalist = card("Krovikan Elementalist") {
    manaCost = "{B}{B}"
    colorIdentity = "UBR"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{R}: Target creature gets +1/+0 until end of turn.\n" +
        "{U}{U}: Target creature you control gains flying until end of turn. Sacrifice it at the beginning " +
        "of the next end step."

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, creature)
    }

    activatedAbility {
        cost = Costs.Mana("{U}{U}")
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.FLYING, creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.SacrificeTarget(creature)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Douglas Shuler"
        flavorText = "\"The Elementalists' talents could be useful if turned to other purposes.\"\n—Zur the Enchanter"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbedca18-a074-4441-b0a9-7b14fdb07412.jpg?1783947500"
    }
}
