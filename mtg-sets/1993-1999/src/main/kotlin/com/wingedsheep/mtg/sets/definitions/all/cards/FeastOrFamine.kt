package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FeastOrFamine = card("Feast or Famine") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Create a 2/2 black Zombie creature token.\n" +
        "• Destroy target nonartifact, nonblack creature. It can't be regenerated."

    spell {
        modal(chooseCount = 1) {
            mode("Create a 2/2 black Zombie creature token") {
                effect = Effects.CreateToken(
                    power = 2,
                    toughness = 2,
                    colors = setOf(Color.BLACK),
                    creatureTypes = setOf("Zombie"),
                )
            }
            mode("Destroy target nonartifact, nonblack creature. It can't be regenerated.") {
                val creature = target(TargetFilter.Creature.nonartifact().notColor(Color.BLACK))
                effect = Effects.Destroy(creature, noRegenerate = true)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49a"
        artist = "Pete Venters"
        flavorText = "\"We are not yet free of Lim-Dûl's terrors.\"\n—Halvor Arensson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c185b4d-8da5-4b8a-85f0-5f0622c7bade.jpg?1783947191"
    }
}
