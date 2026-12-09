package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Unnerving Assault
 * {2}{U/R}
 * Instant
 *
 * Creatures your opponents control get -1/-0 until end of turn if {U} was spent to cast this spell, and
 * creatures you control get +1/+0 until end of turn if {R} was spent to cast this spell. (Do both if
 * {U}{R} was spent.)
 *
 * Two independent `ManaSpentToCastIncludes` riders, checked on resolution against the whole cost's
 * payment. Each half is a `ForEachInGroup` over the creatures on the battlefield as it resolves, so a
 * creature arriving later in the turn is unaffected.
 */
val UnnervingAssault = card("Unnerving Assault") {
    manaCost = "{2}{U/R}"
    typeLine = "Instant"
    oracleText = "Creatures your opponents control get -1/-0 until end of turn if {U} was spent to cast this spell, " +
        "and creatures you control get +1/+0 until end of turn if {R} was spent to cast this spell. " +
        "(Do both if {U}{R} was spent.)"

    spell {
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlue = 1),
            then = Patterns.Group.modifyStatsForAll(-1, 0, Filters.Group.creaturesOpponentsControl),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredRed = 1),
            then = Patterns.Group.modifyStatsForAll(1, 0, Filters.Group.creaturesYouControl),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/109eccfd-19d0-48cc-8b27-9027e4911fee.jpg?1783942669"
    }
}
