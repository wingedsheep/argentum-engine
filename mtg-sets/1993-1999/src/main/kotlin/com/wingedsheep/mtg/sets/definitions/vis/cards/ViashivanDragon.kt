package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViashivanDragon = card("Viashivan Dragon") {
    manaCost = "{2}{R}{R}{G}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "{R}: This creature gets +1/+0 until end of turn.\n" +
        "{G}: This creature gets +0/+1 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        description = "{R}: This creature gets +1/+0 until end of turn."
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
        description = "{G}: This creature gets +0/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Ian Miller"
        flavorText = "The Viashivan understand that cruelty arises from opportunity."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/7172ef0b-ca9e-47cf-8ec6-2d8cb18f2283.jpg?1783946975"
    }
}
