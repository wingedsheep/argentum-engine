package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SearingTouch = card("Searing Touch") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Buyback {4} (You may pay an additional {4} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Searing Touch deals 1 damage to any target."

    keywordAbility(KeywordAbility.buyback("{4}"))

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "201"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9091667-d5a8-4978-9023-032ff65f9642.jpg?1783946624"
    }
}
