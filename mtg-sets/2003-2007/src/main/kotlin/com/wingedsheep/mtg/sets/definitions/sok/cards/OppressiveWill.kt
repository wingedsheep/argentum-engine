package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OppressiveWill = card("Oppressive Will") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {1} for each card in your hand."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.cardsInYourHand())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Pat Lee"
        flavorText = "When Minamo was abandoned, its younger students found themselves thrust into a war beyond their skill with talents beyond their control."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abcb5e75-c7a1-41de-a952-05aefb115270.jpg?1783944160"
    }
}
