package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Moonhold
 * {2}{R/W}
 * Instant
 *
 * Target player can't play lands this turn if {R} was spent to cast this spell and can't cast
 * creature spells this turn if {W} was spent to cast this spell. (Do both if {R}{W} was spent.)
 *
 * Each half is a `ManaSpentToCastIncludes` rider checked on resolution against the whole cost's
 * payment (a copy has no mana spent, so does nothing). The land half is the turn-long
 * `CantPlayLandsThisTurn` lock, so extra land drops don't get around it; the creature half is a
 * forward-looking cast ban, not a counterspell.
 */
val Moonhold = card("Moonhold") {
    manaCost = "{2}{R/W}"
    typeLine = "Instant"
    oracleText = "Target player can't play lands this turn if {R} was spent to cast this spell and can't cast " +
        "creature spells this turn if {W} was spent to cast this spell. (Do both if {R}{W} was spent.)"

    spell {
        val player = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredRed = 1),
            then = Effects.CantPlayLandsThisTurn(player),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredWhite = 1),
            then = Effects.CantCastSpells(player, spellFilter = GameObjectFilter.Creature),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c72245a8-6f5e-4564-804f-30407c1c4e57.jpg?1783942662"
    }
}
