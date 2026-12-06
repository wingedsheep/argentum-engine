package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Bold Defense
 * {2}{W}
 * Instant
 * Kicker {3}{W}
 * Creatures you control get +1/+1 until end of turn. If this spell was kicked, instead creatures
 * you control get +2/+2 and gain first strike until end of turn.
 *
 * "Instead" is the `otherwise` branch of [Effects.If]: kicked runs only the +2/+2 and first strike,
 * unkicked runs only the +1/+1.
 */
val BoldDefense = card("Bold Defense") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Kicker {3}{W} (You may pay an additional {3}{W} as you cast this spell.)\n" +
        "Creatures you control get +1/+1 until end of turn. If this spell was kicked, instead " +
        "creatures you control get +2/+2 and gain first strike until end of turn."

    keywordAbility(KeywordAbility.kicker("{3}{W}"))

    spell {
        effect = Effects.If(
            condition = WasKicked,
            then = Patterns.Group.modifyStatsForAll(2, 2, Filters.Group.creaturesYouControl) then
                Patterns.Group.grantKeywordToAll(Keyword.FIRST_STRIKE, Filters.Group.creaturesYouControl),
            otherwise = Patterns.Group.modifyStatsForAll(1, 1, Filters.Group.creaturesYouControl)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f657723-dd5d-4786-9d9b-ac7ed279615a.jpg?1783942176"
    }
}
