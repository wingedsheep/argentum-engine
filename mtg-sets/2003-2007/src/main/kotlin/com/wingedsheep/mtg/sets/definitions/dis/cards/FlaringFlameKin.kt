package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlaringFlameKin = card("Flaring Flame-Kin") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Warrior"
    power = 2
    toughness = 2
    oracleText = "As long as this creature is enchanted, it gets +2/+2, has trample, and has \"{R}: This creature " +
        "gets +1/+0 until end of turn.\""

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = Filters.Self)
    }

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantKeyword(Keyword.TRAMPLE, Filters.Self)
    }

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{R}")
                effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
                description = "{R}: This creature gets +1/+0 until end of turn."
            },
            filter = Filters.Self,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Brian Hagan"
        flavorText = "A flame-kin is always formidable, but feeding its fire with a sorcerous gift grants it the " +
            "power to devastate armies."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d98a6c69-4100-42fc-b71e-381696f73852.jpg?1783943423"
    }
}
