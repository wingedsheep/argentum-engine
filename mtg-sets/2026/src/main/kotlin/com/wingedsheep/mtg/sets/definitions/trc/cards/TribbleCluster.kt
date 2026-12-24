package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TribbleCluster = card("Tribble Cluster") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Tribble"
    power = 1
    toughness = 1
    oracleText = "At the beginning of combat on your turn, put a +1/+1 counter on this creature.\n" +
        "When this creature dies, create X 1/1 white Tribble creature tokens with \"This token can't " +
        "block,\" where X is this creature's power."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.powerOf(EffectTarget.Self),
            creatureTypes = setOf("Tribble"),
            colors = setOf(Color.WHITE),
            staticAbilities = listOf(CantBlock()),
            imageUri = "https://cards.scryfall.io/normal/front/8/1/81d2498f-ee5e-4d8d-80f8-eb71c3755faa.jpg?1793363514"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Leesha Hannigan"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f00ed9b5-a8dc-4774-af85-ea6be45ac9f3.jpg?1793281181"
        ruling("2026-10-07", "Use Tribble Cluster's power as it last existed on the battlefield to determine the value of X.")
    }
}
