package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ElvishFury = card("Elvish Fury") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Buyback {4} (You may pay an additional {4} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Target creature gets +2/+2 until end of turn."

    keywordAbility(KeywordAbility.buyback("{4}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "226"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f99c10b5-b93b-40c3-936c-d1b81b49c5a4.jpg?1783946619"
        ruling("2019-06-14", "If the target creature is an illegal target by the time Elvish Fury tries to resolve, the spell doesn’t resolve. If its buyback cost was paid, you won’t return it to your hand.")
    }
}
