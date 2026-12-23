package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PyricSalamander = card("Pyric Salamander") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Salamander"
    power = 1
    toughness = 1
    oracleText = "{R}: This creature gets +1/+0 until end of turn. Sacrifice this creature at the beginning of the " +
        "next end step."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "187"
        artist = "Tony Roberts"
        flavorText = "When you've been chased by a dragon, you run from every lizard.\n—Suq'Ata saying"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f2dc1a7-4b70-4643-90a8-fdc7877c01ca.jpg?1783947074"
    }
}
