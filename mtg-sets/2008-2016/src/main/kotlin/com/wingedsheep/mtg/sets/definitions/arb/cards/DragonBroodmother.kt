package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour

/**
 * Dragon Broodmother
 * {2}{R}{R}{R}{G}
 * Creature — Dragon
 * 4/4
 * Flying
 * At the beginning of each upkeep, create a 1/1 red and green Dragon creature token with flying
 * and devour 2.
 */
val DragonBroodmother = card("Dragon Broodmother") {
    manaCost = "{2}{R}{R}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of each upkeep, create a 1/1 red and green Dragon creature token with " +
        "flying and devour 2. (As the token enters, you may sacrifice any number of creatures. It " +
        "enters with twice that many +1/+1 counters on it.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED, Color.GREEN),
            creatureTypes = setOf("Dragon"),
            keywords = setOf(Keyword.FLYING),
            devour = EntersWithDevour(multiplier = 2),
            imageUri = "https://cards.scryfall.io/normal/front/0/b/0bb628da-a02f-4d3e-b919-0c03821dd5f2.jpg?1783942408"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "53"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7f99431-ae43-4b68-82f0-faf940216c91.jpg?1783942432"
    }
}
