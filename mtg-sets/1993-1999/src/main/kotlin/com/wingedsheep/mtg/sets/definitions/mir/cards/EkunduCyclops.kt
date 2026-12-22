package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val EkunduCyclops = card("Ekundu Cyclops") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Cyclops"
    power = 3
    toughness = 4
    oracleText = "If a creature you control attacks, this creature also attacks if able."

    flags(AbilityFlag.MUST_ATTACK_WITH_OTHERS)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "171"
        artist = "Robert Bliss"
        flavorText = "\"Big one I, One big eye. One-eye see Two-eye die!\"\n—Traditional cyclops chant"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9047d292-8f5c-4a6b-b74e-c8dbf3e0ab24.jpg?1783947080"
    }
}
