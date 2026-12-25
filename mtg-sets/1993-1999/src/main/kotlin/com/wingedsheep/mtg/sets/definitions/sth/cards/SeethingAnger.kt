package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SeethingAnger = card("Seething Anger") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Target creature gets +3/+0 until end of turn."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 0, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6f1edb8-fff4-4f84-944c-fa5a032f4fb1.jpg?1783946553"
    }
}
