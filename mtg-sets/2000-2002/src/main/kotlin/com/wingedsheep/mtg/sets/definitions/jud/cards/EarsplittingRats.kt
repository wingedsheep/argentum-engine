package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EarsplittingRats = card("Earsplitting Rats") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, each player discards a card.\n" +
        "Discard a card: Regenerate this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.EachPlayerDiscards(1)
    }

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5dad63b5-ced3-4150-ad84-1ca05a892840.jpg"
    }
}
