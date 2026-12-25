package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val CradleGuard = card("Cradle Guard") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "Echo {1}{G}{G} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.TRAMPLE)

    echo(ManaCost.parse("{1}{G}{G}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "245"
        artist = "Mark Zug"
        flavorText = "Mother, sleep / Dream our lives\nOur roots your soul / Our leaves your bed."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b659c1c-cc0b-40f0-87b4-aeddb44dfac5.jpg?1783946318"
    }
}
