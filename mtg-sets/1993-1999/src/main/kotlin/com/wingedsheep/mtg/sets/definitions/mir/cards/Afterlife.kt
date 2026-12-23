package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Afterlife = card("Afterlife") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy target creature. It can't be regenerated. Its controller creates a 1/1 white Spirit " +
        "creature token with flying."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val controller = storePlayer(Player.ControllerOf("that creature", creature))
            run(Effects.Destroy(creature, noRegenerate = true))
            forEachPlayer(controller.asPlayers) {
                run(Effects.CreateToken(
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Spirit"),
                    keywords = setOf(Keyword.FLYING)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Pete Venters"
        flavorText = "Facets of life, reflections of the soul."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/4644694d-52e6-4d00-8cad-748899eeea84.jpg?1783947127"
    }
}
