package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SokkaWolfCoveSProtector = card("Sokka, Wolf Cove's Protector") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Ally"
    power = 3
    toughness = 3
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)"

    keywords(Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "219"
        artist = "Kinota Eishi"
        flavorText = "\"It's important that you show no fear when you face a Firebender.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/039cb105-f8f7-4d04-a137-34b13491ee9a.jpg?1783904785"
    }
}
