package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Aerialephant = card("Aerialephant") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elephant Performer"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "When Aerialephant enters, you get {TK}, then you may put a sticker on a nonland permanent you own."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Yangtian Li"
        flavorText = "Everyone wants to talk about the elephant in this room."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a2f4abd-089e-4015-a207-8a62616668b1.jpg?1783920619"
    }
}
