package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinotaurDeForce = card("Minotaur de Force") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Performer"
    power = 2
    toughness = 1
    oracleText = "Haste\n" +
        "When this creature enters, you get {TK}, then you may put a sticker on a nonland permanent you own."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Gaboleps"
        flavorText = "\"If I ever need a haircut, I just fall a little to the left.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8994e99-2a63-4b2f-906f-373065aa3319.jpg?1783920565"
    }
}
