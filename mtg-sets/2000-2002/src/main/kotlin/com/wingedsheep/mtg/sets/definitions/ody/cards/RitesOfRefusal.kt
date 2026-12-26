package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RitesOfRefusal = card("Rites of Refusal") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Discard any number of cards. Counter target spell unless its controller pays {3} for each card " +
        "discarded this way."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Patterns.Hand.discardAnyNumber() then
            Effects.CounterUnlessDynamicPays(Patterns.Hand.discarded.count * 3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa88f595-1b6f-4af0-bc50-bd07c8be431f.jpg?1783945256"
    }
}
