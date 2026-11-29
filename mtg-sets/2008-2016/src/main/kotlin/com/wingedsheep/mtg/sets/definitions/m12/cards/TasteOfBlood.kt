package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Taste of Blood
 * {B}
 * Sorcery
 *
 * Taste of Blood deals 1 damage to target player or planeswalker and you gain 1 life.
 */
val TasteOfBlood = card("Taste of Blood") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Taste of Blood deals 1 damage to target player or planeswalker and you gain 1 life."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, t) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Howard Lyon"
        flavorText = "\"How blessed are some people, whose lives have no fears, no dreads, to whom sleep is a blessing that comes nightly, and brings nothing but sweet dreams.\"\n—Bram Stoker, *Dracula*"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29268cef-da18-4c1d-9066-e0d513a61bf9.jpg"
    }
}
