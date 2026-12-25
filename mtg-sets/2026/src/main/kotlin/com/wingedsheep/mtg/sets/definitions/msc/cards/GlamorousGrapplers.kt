package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GlamorousGrapplers = card("Glamorous Grapplers") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Performer Villain"
    power = 3
    toughness = 3
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)"

    keywords(Keyword.MENACE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "536"
        artist = "Marco Turini"
        flavorText = "\"Let's see if you still believe wrestling is all fake once we're through with you.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b87066d0-6206-4ea3-87dc-04e4f06d013b.jpg?1783903102"
    }
}
