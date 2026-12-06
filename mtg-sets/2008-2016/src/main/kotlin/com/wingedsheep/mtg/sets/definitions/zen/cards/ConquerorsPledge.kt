package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Conqueror's Pledge
 * {2}{W}{W}{W}
 * Sorcery
 * Kicker {6}
 * Create six 1/1 white Kor Soldier creature tokens. If this spell was kicked, create twelve of
 * those tokens instead.
 *
 * "Instead" is one token creation whose count is [DynamicAmounts.conditional] over
 * [Conditions.WasKicked] — twelve kicked, six otherwise — so the kicked cast never makes eighteen.
 */
val ConquerorsPledge = card("Conqueror's Pledge") {
    manaCost = "{2}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Kicker {6} (You may pay an additional {6} as you cast this spell.)\n" +
        "Create six 1/1 white Kor Soldier creature tokens. If this spell was kicked, create twelve of those tokens instead."

    keywordAbility(KeywordAbility.kicker("{6}"))

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.conditional(Conditions.WasKicked, 12, 6),
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Kor", "Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/d/9/d9623e74-3b94-4842-903f-ed52931bdf6a.jpg?1783942179"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1af1844a-601a-48c1-bf96-921d2d2e2aa1.jpg?1783942175"
    }
}
