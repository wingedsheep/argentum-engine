package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Dregscape Zombie
 * {1}{B}
 * Creature — Zombie
 * 2/1
 * Unearth {B}
 */
val DregscapeZombie = card("Dregscape Zombie") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 1
    oracleText = "Unearth {B} ({B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    unearth("{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b65b7ad-4ab0-4622-81f4-434254625a1e.jpg?1783942567"
    }
}
