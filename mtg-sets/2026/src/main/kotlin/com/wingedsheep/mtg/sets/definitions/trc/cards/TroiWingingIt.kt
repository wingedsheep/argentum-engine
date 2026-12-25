package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TroiWingingIt = card("Troi, Winging It") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Betazoid Human Advisor"
    power = 3
    toughness = 2
    oracleText = "Whenever an opponent draws a card during your turn, create a 1/1 blue Faerie creature token with " +
        "flying."

    triggeredAbility {
        trigger = Triggers.anOpponent.draws()
        triggerRestriction = Conditions.IsYourTurn
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Faerie"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/1/d1c0556e-ba3c-4a8e-b704-8eaa7c4dba1c.jpg?1783908591"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "191"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc44fff5-a58d-4da9-88cf-d23414885791.jpg?1793187688"
    }
}
