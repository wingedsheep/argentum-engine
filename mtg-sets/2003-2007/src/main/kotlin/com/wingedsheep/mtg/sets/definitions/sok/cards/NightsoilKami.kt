package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val NightsoilKami = card("Nightsoil Kami") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 6
    toughness = 4
    oracleText = "Soulshift 5 (When this creature dies, you may return target Spirit card with mana value 5 or less from your graveyard to your hand.)"

    soulshift(5)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5902f863-171e-4bb2-9d48-2c679d41f1a9.jpg?1783944136"
    }
}
