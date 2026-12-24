package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val Lictor = card("Lictor") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Pheromone Trail — When this creature enters, if a creature entered the battlefield under an " +
        "opponent's control this turn, create a 3/3 green Tyranid Warrior creature token with trample."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.CreaturesEnteredThisTurn(player = Player.EachOpponent)
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Tyranid", "Warrior"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.TRAMPLE),
            imageUri = "https://cards.scryfall.io/normal/front/6/9/691979ab-e0d7-4e74-84da-77d09dc038a3.jpg?1783920658"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c4d8f36-461f-48a6-a4e4-9ddfb388de19.jpg?1783920875"
    }
}
