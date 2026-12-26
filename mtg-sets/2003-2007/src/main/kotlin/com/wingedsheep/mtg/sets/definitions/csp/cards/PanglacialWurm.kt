package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

val PanglacialWurm = card("Panglacial Wurm") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    oracleText = "Trample\nWhile you're searching your library, you may cast this card from your library."
    power = 9
    toughness = 5

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = MayCastSelfFromZones(listOf(Zone.LIBRARY), whileSearching = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Jim Pavelec"
        flavorText = "\"Step lightly and we might be able to use it as a bridge.\"\n—Ib Halfheart, goblin tactician"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/063bb28b-5e32-4f31-a208-16b653edf413.jpg?1783943328"
        ruling("2006-07-15", "Panglacial Wurm's ability works only while you're searching your own library. The effect that caused you to search needs to say \"search\" and \"library,\" and you need to be looking through your own library for this to work. Examples of effects that let you cast Panglacial Wurm are Rampant Growth and Gifts Ungiven. Examples of effects that don't are Bribery and Sage Owl.")
        ruling("2006-07-15", "After you cast Panglacial Wurm, you pick up the search effect where you left off. When the search effect finishes resolving, the active player gets priority with Panglacial Wurm on the stack. Any abilities that triggered when the spell was cast are put on the stack now.")
        ruling("2006-07-15", "A Panglacial Wurm that you cast while searching your library can't be found by the search effect.")
        ruling("2006-07-15", "If you want to cast Panglacial Wurm while searching your library, you must do so before you find any cards with the search effect.")
    }
}
