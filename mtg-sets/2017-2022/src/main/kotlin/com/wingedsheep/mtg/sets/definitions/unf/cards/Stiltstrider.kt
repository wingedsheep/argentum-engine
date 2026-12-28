package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Stiltstrider = card("Stiltstrider") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rhino Performer"
    power = 5
    toughness = 4
    oracleText = "Reach\n" +
        "When Stiltstrider enters, you get {TK}{TK}, then you may put a sticker on a nonland permanent you own."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "157"
        artist = "Leonardo Santanna"
        flavorText = "Impossibly tall, improbably elegant."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd16fe9d-9f31-4fe8-941e-f5728cd394a9.jpg?1783920545"
    }
}
