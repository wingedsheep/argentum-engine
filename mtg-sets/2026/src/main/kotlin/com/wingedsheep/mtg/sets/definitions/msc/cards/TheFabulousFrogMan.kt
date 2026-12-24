package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TheFabulousFrogMan = card("The Fabulous Frog-Man") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)"

    keywords(Keyword.REACH)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "559"
        artist = "Dan Brereton"
        flavorText = "\"Shove off, Spider-Man! Step aside, Torch! There's a new Super Hero in town! I'm gonna make Dad so proud.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/3/9307100e-2d7e-42a9-9951-24af01ab9ded.jpg?1783903096"
    }
}
