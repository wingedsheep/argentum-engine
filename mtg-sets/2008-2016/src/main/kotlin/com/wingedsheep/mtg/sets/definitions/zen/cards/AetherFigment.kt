package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Aether Figment
 * {1}{U}
 * Creature — Illusion
 * 1/1
 *
 * Kicker {3} (You may pay an additional {3} as you cast this spell.)
 * If this creature was kicked, it enters with two +1/+1 counters on it.
 * This creature can't be blocked.
 *
 * The kicked counters are a replacement effect (it enters with them), not an enters trigger.
 */
val AetherFigment = card("Aether Figment") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 1
    oracleText = "Kicker {3} (You may pay an additional {3} as you cast this spell.)\n" +
        "If this creature was kicked, it enters with two +1/+1 counters on it.\n" +
        "This creature can't be blocked."

    keywordAbility(KeywordAbility.kicker("{3}"))
    flags(AbilityFlag.CANT_BE_BLOCKED)

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        count = 2,
        selfOnly = true,
        condition = WasKicked,
    ))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73a4657b-98de-4f4c-b921-46d15a8e6f5a.jpg?1783942166"
    }
}
