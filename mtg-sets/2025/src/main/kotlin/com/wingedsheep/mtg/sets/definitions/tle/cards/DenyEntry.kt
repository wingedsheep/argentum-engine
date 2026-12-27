package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DenyEntry = card("Deny Entry") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target creature spell. Draw a card, then discard a card."

    spell {
        val t = target(TargetFilter.CreatureSpellOnStack)
        effect = Effects.CounterSpell() then Effects.DrawCards(1) then Effects.Discard(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "222"
        artist = "Robin Olausson"
        flavorText = "Her judgment was swift and final... and rather rude."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c6a20a8-7869-4b5d-aa22-acf232cc2d41.jpg?1783904784"
    }
}
