package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PoisonTheBlade = card("Poison the Blade") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gains deathtouch until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "248"
        artist = "Matt Forsyth"
        flavorText = "\"Breath of basilisk, sting of scorpion, or medusa's tears? All may be distilled, for a price.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3de4bf10-a502-4748-9118-5459684542a7.jpg?1783922706"
    }
}
