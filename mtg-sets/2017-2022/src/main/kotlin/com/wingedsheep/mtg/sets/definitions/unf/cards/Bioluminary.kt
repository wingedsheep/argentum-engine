package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Bioluminary = card("Bioluminary") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Performer"
    power = 1
    toughness = 3
    oracleText = "Whenever Bioluminary deals combat damage to a player, you get {TK}{TK}, then you may put a sticker on a nonland permanent you own."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Vincent Christiaens"
        flavorText = "The Gargantikari astroserpent hated the taste of merfolk, but the audience didn't need to know that."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccd3293a-35f4-4ae3-8d88-ae4dbfb38012.jpg?1783920600"
    }
}
