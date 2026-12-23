package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val AllianceOfArms = card("Alliance of Arms") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Join forces — Starting with you, each player may pay any amount of mana. Each player creates X " +
        "1/1 white Soldier creature tokens, where X is the total amount of mana paid this way."

    spell {
        effect = Patterns.Mechanic.joinForces { total ->
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Effects.CreateToken(
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Soldier"),
                    count = total,
                    imageUri = "https://cards.scryfall.io/normal/front/c/8/c8ae31d1-9a6e-43f3-9b04-bd15699f73d6.jpg?1783943087"
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eeb1f8ff-c32f-4d75-8c04-f97d05ba47d6.jpg?1783941258"
    }
}
