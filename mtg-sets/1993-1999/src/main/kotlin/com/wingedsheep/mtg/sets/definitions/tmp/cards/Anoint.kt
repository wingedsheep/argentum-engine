package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Anoint = card("Anoint") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Prevent the next 3 damage that would be dealt to target creature this turn."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Eric David Anderson"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca65ee0f-fdd7-4a5e-a4a3-5dd9c62096ab.jpg?1783946670"
    }
}
