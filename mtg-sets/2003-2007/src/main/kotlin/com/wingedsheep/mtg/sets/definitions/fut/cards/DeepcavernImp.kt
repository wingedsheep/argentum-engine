package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

/**
 * Deepcavern Imp
 * {2}{B}
 * Creature — Imp Rebel
 * 2/2
 * Flying, haste
 * Echo—Discard a card.
 */
val DeepcavernImp = card("Deepcavern Imp") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp Rebel"
    power = 2
    toughness = 2
    oracleText = "Flying, haste\n" +
        "Echo—Discard a card. (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.FLYING, Keyword.HASTE)
    echo(Costs.pay.Discard())

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Scott Altmann"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b66cc281-3fa9-4d7b-a32b-41c0a93059ba.jpg?1783943110"
    }
}
