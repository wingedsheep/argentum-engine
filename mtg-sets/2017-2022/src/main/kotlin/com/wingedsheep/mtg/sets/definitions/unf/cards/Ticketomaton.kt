package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Ticketomaton = card("Ticketomaton") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Robot"
    power = 2
    toughness = 2
    oracleText = "When Ticketomaton enters, you get {TK}, then you may put a sticker on a nonland permanent you own."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "195"
        artist = "Michael Phillippi"
        flavorText = "\"Please do not engage in debates on the nature of reality with the robot staff.\"\n—Astrotorium sign"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4906051-0f74-4a0c-9508-2fa52d98b618.jpg?1783920530"
    }
}
