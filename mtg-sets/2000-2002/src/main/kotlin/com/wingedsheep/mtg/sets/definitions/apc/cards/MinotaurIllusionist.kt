package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinotaurIllusionist = card("Minotaur Illusionist") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Minotaur Wizard"
    power = 3
    toughness = 4
    oracleText = "{1}{U}: This creature gains shroud until end of turn. (It can't be the target of spells or " +
        "abilities.)\n" +
        "{R}, Sacrifice this creature: It deals damage equal to its power to target creature."

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Effects.GrantKeyword(Keyword.SHROUD, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8a49d29-6d01-4b1d-80c8-9e5378a76878.jpg?1783945332"
    }
}
