package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MendingHands = card("Mending Hands") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 4 damage that would be dealt to any target this turn."

    spell {
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Douglas Shuler"
        flavorText = "\"I can staunch their blood, mend their flesh, and knit their bones. But I cannot restore their hope.\"\n—Tender-Hand, kitsune healer"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b6ba253-fb50-4240-8129-6b86895d1ff9.jpg?1783944212"
    }
}
