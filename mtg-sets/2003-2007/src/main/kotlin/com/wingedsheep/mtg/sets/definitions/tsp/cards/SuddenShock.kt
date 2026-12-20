package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sudden Shock — Time Spiral #179
 * {1}{R}
 * Instant
 * Split second
 * Sudden Shock deals 2 damage to any target.
 */
val SuddenShock = card("Sudden Shock") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Sudden Shock deals 2 damage to any target."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "179"
        artist = "Vance Kovacs"
        flavorText = "Arc mages aren't known for their patience."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d2691ee-8eec-437d-9bc1-113264525fb8.jpg?1783943216"
        ruling("2021-03-19", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-03-19", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
        ruling("2021-03-19", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
    }
}
