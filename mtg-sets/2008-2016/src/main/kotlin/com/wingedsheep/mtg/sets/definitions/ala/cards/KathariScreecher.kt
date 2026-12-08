package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Kathari Screecher
 * {2}{U}
 * Creature — Bird Soldier
 * 2/2
 * Flying
 * Unearth {2}{U}
 */
val KathariScreecher = card("Kathari Screecher") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Soldier"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Unearth {2}{U} ({2}{U}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.FLYING)

    unearth("{2}{U}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/150cf865-79e2-4f74-a872-44e1e5bc73c4.jpg?1783942573"
    }
}
