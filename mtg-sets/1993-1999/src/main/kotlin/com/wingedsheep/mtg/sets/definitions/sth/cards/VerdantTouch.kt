package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VerdantTouch = card("Verdant Touch") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Target land becomes a 2/2 creature that's still a land. (This effect lasts indefinitely.)"

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.AnimateLand(t, 2, 2, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "M. W. Kaluta & DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7079bf55-4827-4b8b-a178-8c7b903d93b9.jpg?1783946546"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
        ruling("2004-10-04", "The land is still a land and retains all its abilities, plus any other characteristics.")
    }
}
