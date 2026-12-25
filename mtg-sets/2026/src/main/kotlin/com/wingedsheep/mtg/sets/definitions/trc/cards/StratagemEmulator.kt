package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StratagemEmulator = card("Stratagem Emulator") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Borg"
    power = 2
    toughness = 1
    oracleText = "When this creature dies, create X 1/1 colorless Borg artifact creature tokens, where X is its power."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.powerOf(EffectTarget.Self),
            creatureTypes = setOf("Borg"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Grant Griffin"
        flavorText = "Every officer assimilated adds to the Collective's tactical genius."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/981128b4-acc5-408c-b21b-7133b6c60cc6.jpg?1793020872"
        ruling("2026-10-07", "Use Stratagem Emulator's power as it last existed on the battlefield to determine the value of X.")
    }
}
