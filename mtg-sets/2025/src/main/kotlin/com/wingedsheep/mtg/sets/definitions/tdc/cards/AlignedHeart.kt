package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AlignedHeart = card("Aligned Heart") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Flurry — Whenever you cast your second spell each turn, put a rally counter on this enchantment. " +
        "Then create a 1/1 white Monk creature token with prowess for each rally counter on it. (Whenever " +
        "you cast a noncreature spell, the token gets +1/+1 until end of turn.)"

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        effect = Effects.AddCounters(CounterType.RALLY, 1, EffectTarget.Self) then
            Effects.CreateToken(
                power = 1, toughness = 1, count = DynamicAmounts.countersOnSelf(CounterType.RALLY),
                creatureTypes = setOf("Monk"),
                colors = setOf(Color.WHITE),
                keywords = setOf(Keyword.PROWESS),
                imageUri = "https://cards.scryfall.io/normal/front/6/3/633d2d10-def7-426f-8496-ed6b45684299.jpg?1783906788"
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Aurore Folny"
        flavorText = "When hearts and minds align, so too do actions."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a235cbda-3dc3-4aed-a911-90f26c330157.jpg?1783907184"
        ruling("2025-04-04", "Spells that were cast before a permanent with flurry count. If that permanent was the first spell you cast that turn, the next spell you cast that turn is your second spell.")
    }
}
