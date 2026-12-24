package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost

val VisionSpectralSynthezoid = card("Vision, Spectral Synthezoid") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Robot Hero"
    power = 2
    toughness = 5
    oracleText = "Flying\n" +
        "Once during each of your turns, you may cast a noncreature or Robot spell from your hand without " +
        "paying its mana cost."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MayCastWithoutPayingManaCost(
            controllerOnly = true, spellFilter = GameObjectFilter.Noncreature or GameObjectFilter.Any.withSubtype("Robot"),
            oncePerTurn = true, duringYourTurnOnly = true, fromZones = setOf(Zone.HAND)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "644"
        artist = "Aleksi Briclot"
        flavorText = "\"If I am to be called 'The Vision,' is it not logical for me to look the part? Spectral . . . unearthly . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3da7f82-d2f7-4aaa-b62a-238b3e3e4871.jpg?1783903066"
    }
}
