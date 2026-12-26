package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SilkenfistOrder = card("Silkenfist Order") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 3
    toughness = 5
    oracleText = "Whenever this creature becomes blocked, untap it."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "Hands weave life and death;\nIntertwining spirits knit\nTapestries and shrouds."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93741517-90ed-46fe-a505-fe6299f188bf.jpg?1783945840"
    }
}
