package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val RakdosHeadliner = card("Rakdos Headliner") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Devil"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "Echo—Discard a card. (At the beginning of your upkeep, if this came under your control since the beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.HASTE)
    echo(Costs.pay.Discard())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "210"
        artist = "Ekaterina Burmak"
        flavorText = "Caution: Audience in front row may have throats ripped out."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aad6576b-605c-4007-a2a7-0d7550520d6d.jpg?1783926811"
        ruling("2021-06-18", "Your permanent's echo ability will trigger at the beginning of your upkeep if it entered the battlefield since the beginning of your last upkeep, or if you gained control of it since the beginning of your last upkeep.")
        ruling("2021-06-18", "Paying for echo is always optional. When the echo triggered ability resolves, if you can't pay the echo cost or choose not to, you sacrifice that permanent.")
    }
}
