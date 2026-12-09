package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Invert the Skies
 * {3}{G/U}
 * Instant
 *
 * Creatures your opponents control lose flying until end of turn if {G} was spent to cast this spell,
 * and creatures you control gain flying until end of turn if {U} was spent to cast this spell. (Do both
 * if {G}{U} was spent.)
 *
 * Two independent `ManaSpentToCastIncludes` riders, checked on resolution against the whole cost's
 * payment. Each half is a `ForEachInGroup` over the creatures on the battlefield as it resolves, so a
 * creature arriving later in the turn is unaffected.
 */
val InvertTheSkies = card("Invert the Skies") {
    manaCost = "{3}{G/U}"
    typeLine = "Instant"
    oracleText = "Creatures your opponents control lose flying until end of turn if {G} was spent to cast this spell, " +
        "and creatures you control gain flying until end of turn if {U} was spent to cast this spell. " +
        "(Do both if {G}{U} was spent.)"

    spell {
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredGreen = 1),
            then = Patterns.Group.removeKeywordFromAll(Keyword.FLYING, Filters.Group.creaturesOpponentsControl),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlue = 1),
            then = Patterns.Group.grantKeywordToAll(Keyword.FLYING, Filters.Group.creaturesYouControl),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6d0a6f9-478f-43c7-8591-3b601c12ed01.jpg?1783942660"
    }
}
