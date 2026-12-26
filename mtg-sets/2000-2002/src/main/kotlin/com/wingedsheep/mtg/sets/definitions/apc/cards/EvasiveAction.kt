package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EvasiveAction = card("Evasive Action") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Domain — Counter target spell unless its controller pays {1} for each basic land type among lands " +
        "you control."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.domain())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Brian Snõddy"
        flavorText = "Effective use of terrain is a lesson good commanders learn quickly."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d0b4f29-ada4-41d2-8292-b5af537c6fd2.jpg?1783945354"
        ruling("2021-06-18", "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type.")
        ruling("2021-06-18", "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities.")
    }
}
