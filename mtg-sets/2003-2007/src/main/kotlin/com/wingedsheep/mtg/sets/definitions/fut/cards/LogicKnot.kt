package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Logic Knot
 * {X}{U}{U}
 * Instant
 *
 * Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)
 * Counter target spell unless its controller pays {X}.
 *
 * Delve pays only generic mana, and {X} is generic: exiled cards can pay for X.
 */
val LogicKnot = card("Logic Knot") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)\n" +
        "Counter target spell unless its controller pays {X}."

    keywords(Keyword.DELVE)

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e946be1-4ed6-4e2c-9782-3f630f8a8e1f.jpg"
    }
}
