package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OrzhovEuthanist = card("Orzhov Euthanist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 2
    toughness = 2
    oracleText = "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, destroy target creature that was dealt damage this turn."

    haunt {
        effect = Effects.Destroy(target(TargetFilter.Creature.wasDealtDamageThisTurn()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/104adc35-69fb-4b63-9b03-a71097e15652.jpg"
    }
}
