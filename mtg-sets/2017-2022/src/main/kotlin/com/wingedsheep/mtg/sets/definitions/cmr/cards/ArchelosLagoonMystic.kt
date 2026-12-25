package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersUntapped
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped

val ArchelosLagoonMystic = card("Archelos, Lagoon Mystic") {
    manaCost = "{1}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Turtle Shaman"
    power = 2
    toughness = 4
    oracleText = "As long as Archelos is tapped, other permanents enter tapped.\n" +
        "As long as Archelos is untapped, other permanents enter untapped."

    replacementEffect(PermanentsEnterTapped(condition = Conditions.SourceIsTapped))
    replacementEffect(EntersUntapped(condition = Conditions.SourceIsUntapped))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "268"
        artist = "Dan Murayama Scott"
        flavorText = "\"Life ... is not ... a race.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eafb8740-1bab-4f5e-96d1-79f1f04cc0d8.jpg?1783928780"
        ruling("2020-11-10", "Archelos's abilities don't apply to itself as it enters the battlefield, nor do they apply to any permanents entering the battlefield at the same time.")
        ruling("2020-11-10", "If more than one Archelos is on the battlefield, the controller of an entering permanent chooses how to order the replacement effects.")
        ruling("2020-11-10", "If another replacement effect says that a permanent enters the battlefield tapped while Archelos is untapped, the entering permanent's controller chooses whether the permanent enters tapped or untapped. If a permanent is simply put onto the battlefield tapped without a replacement effect being applied, it always enters untapped if Archelos is untapped.")
    }
}
