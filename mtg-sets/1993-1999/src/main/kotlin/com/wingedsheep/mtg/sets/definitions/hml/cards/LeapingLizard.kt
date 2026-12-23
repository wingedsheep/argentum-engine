package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeapingLizard = card("Leaping Lizard") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard"
    power = 2
    toughness = 3
    oracleText = "{1}{G}: This creature gets -0/-1 and gains flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.ModifyStats(0, -1, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Amy Weber"
        flavorText = "\"I never question the Autumn Willow about her motives, not even when she turns people into Lizards. It's her way.\"\n—Devin, Faerie Noble"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b0e4744-4d73-4e6e-950b-bb4c83229499.jpg?1783947278"
    }
}
