package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

/**
 * Uktabi Drake
 * {G}
 * Creature — Drake
 * 2/1
 * Flying, haste
 * Echo {1}{G}{G}
 */
val UktabiDrake = card("Uktabi Drake") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 1
    oracleText = "Flying, haste\n" +
        "Echo {1}{G}{G} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.FLYING, Keyword.HASTE)
    echo(ManaCost.parse("{1}{G}{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ed3fcd5-0e84-4332-ac84-19b75265ab52.jpg?1783943138"
    }
}
