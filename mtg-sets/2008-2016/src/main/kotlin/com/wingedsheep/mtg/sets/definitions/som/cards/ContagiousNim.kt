package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Contagious Nim
 * {2}{B}
 * Creature — Phyrexian Zombie
 * 2/2
 *
 * Infect
 */
val ContagiousNim = card("Contagious Nim") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie"
    power = 2
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Efrem Palacios"
        flavorText = "\"This species has grown to be my preferred receptacle for our divine message.\"\n—Sheoldred, Whispering One"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e83a9dea-2aa1-48cd-afe2-f98057b95f6e.jpg?1783941733"
    }
}
