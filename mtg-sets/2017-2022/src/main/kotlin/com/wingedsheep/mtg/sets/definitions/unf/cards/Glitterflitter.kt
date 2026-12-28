package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Glitterflitter = card("Glitterflitter") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Performer"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When Glitterflitter enters, you get {TK}, then you may put a sticker on a nonland permanent you own."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Yangtian Li"
        flavorText = "There are no small parts, only small performers."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e03dfb51-c0df-4cb7-8e42-57d52cec4e89.jpg?1783920594"
    }
}
