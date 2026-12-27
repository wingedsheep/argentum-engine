package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Overrule = card("Overrule") {
    manaCost = "{X}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {X}. You gain X life."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.xValue()) then
            Effects.GainLife(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Alan Pollack"
        flavorText = "With one commanding word, the spell was put down and a fine collected for its casting."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22b83a31-f974-4a49-b9ee-92f7767f11e0.jpg?1783943399"
        ruling("2006-05-01", "You gain the life whether or not the spell's controller pays {X} and whether or not the spell is countered.")
    }
}
