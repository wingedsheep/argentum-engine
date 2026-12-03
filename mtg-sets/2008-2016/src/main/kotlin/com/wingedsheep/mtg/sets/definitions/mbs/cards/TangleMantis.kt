package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Tangle Mantis
 * {2}{G}{G}
 * Creature — Insect
 * 3/4
 * Trample
 */
val TangleMantis = card("Tangle Mantis") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 3
    toughness = 4
    oracleText = "Trample"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Chris Rahn"
        flavorText = "The fiercest hunters in the Tangle don't seek out the mantises. They *are* the mantises."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0e4d333-78f7-4710-9b26-36e285c0d9f8.jpg?1783941373"
    }
}
