package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val HeraldOfSerra = card("Herald of Serra") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 4
    oracleText = "Flying, vigilance\n" +
        "Echo {2}{W}{W} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    echo(ManaCost.parse("{2}{W}{W}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22a2b882-d616-495e-99f6-196031235f93.jpg?1783946375"
    }
}
