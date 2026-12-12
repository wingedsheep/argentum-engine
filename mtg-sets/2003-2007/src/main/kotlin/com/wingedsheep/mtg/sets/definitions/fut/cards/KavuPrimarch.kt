package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Kavu Primarch
 * {3}{G}
 * Creature — Kavu
 * 3/3
 *
 * Kicker {4} (You may pay an additional {4} as you cast this spell.)
 * Convoke (Your creatures can help cast this spell. Each creature you tap while casting this spell pays for {1} or one mana of that creature's color.)
 * If this creature was kicked, it enters with four +1/+1 counters on it.
 */
val KavuPrimarch = card("Kavu Primarch") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Kavu"
    power = 3
    toughness = 3
    oracleText = "Kicker {4} (You may pay an additional {4} as you cast this spell.)\n" +
        "Convoke (Your creatures can help cast this spell. Each creature you tap while casting this spell pays for {1} or one mana of that creature's color.)\n" +
        "If this creature was kicked, it enters with four +1/+1 counters on it."

    keywordAbility(KeywordAbility.kicker("{4}"))

    keywords(Keyword.CONVOKE)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = 4,
            selfOnly = true,
            condition = WasKicked
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d19216a1-4fe2-496e-9ef4-6ac652e5b7ca.jpg"
    }
}
