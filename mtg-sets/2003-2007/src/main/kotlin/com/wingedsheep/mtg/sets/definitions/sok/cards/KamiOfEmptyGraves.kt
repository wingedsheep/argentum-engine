package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val KamiOfEmptyGraves = card("Kami of Empty Graves") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 1
    oracleText = "Soulshift 3 (When this creature dies, you may return target Spirit card with mana value 3 or less from your graveyard to your hand.)"

    soulshift(3)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30502f07-760c-46d1-8b4a-d4bd4a23201f.jpg?1783944155"
    }
}
