package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ImpsTaunt = card("Imps' Taunt") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Target creature attacks this turn if able."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.MarkMustAttackThisTurn(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Colin MacNeil"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79d6ed64-9f5c-4233-85a9-028b8e5949c3.jpg?1783946638"
    }
}
