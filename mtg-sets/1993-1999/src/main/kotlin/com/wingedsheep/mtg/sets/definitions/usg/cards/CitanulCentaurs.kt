package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val CitanulCentaurs = card("Citanul Centaurs") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur"
    power = 6
    toughness = 3
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "Echo {3}{G} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.SHROUD)

    echo(ManaCost.parse("{3}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "243"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a3ac987-7906-4159-a007-ed409baea9d7.jpg?1783946318"
    }
}
