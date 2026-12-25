package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WarriorsOfWakanda = card("Warriors of Wakanda") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior"
    power = 4
    toughness = 4
    oracleText = "Trample (This creature can deal excess combat damage to the player it's attacking.)"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "565"
        artist = "Andreia Ugrai"
        flavorText = "The Five Tribes are not without internal strife. But to outside invaders, they show only one face: Wakanda."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8a5b28b-ff0d-4680-81cd-0d61e0e55e8e.jpg?1783903095"
    }
}
