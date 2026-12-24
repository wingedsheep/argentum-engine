package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RealityAnchor = card("Reality Anchor") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature loses shadow until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.RemoveKeyword(Keyword.SHADOW, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "246"
        artist = "Randy Gallegos"
        flavorText = "\"See how *you* like it.\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21204f62-c253-4d88-a4cd-7c0f6f0513e0.jpg?1783946614"
    }
}
