package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShadowRift = card("Shadow Rift") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gains shadow until end of turn. (It can block or be blocked by only creatures " +
        "with shadow.)\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.SHADOW, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57c11175-9feb-4801-9b46-d577d5ecef40.jpg?1783946651"
    }
}
