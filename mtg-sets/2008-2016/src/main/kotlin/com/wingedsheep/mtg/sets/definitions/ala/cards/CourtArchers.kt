package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Court Archers — Shards of Alara #126 (canonical printing)
 * {2}{G} · Creature — Human Archer · 1/3
 *
 * Reach
 * Exalted
 */
val CourtArchers = card("Court Archers") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Archer"
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"
    power = 1
    toughness = 3

    keywords(Keyword.REACH, Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "126"
        artist = "Randy Gallegos"
        flavorText = "The Sun-Dappled Court of Valeron stands secure behind a wall of steel-tipped arrows."
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3776b1c-4a3f-43b9-962e-64010f286ba5.jpg?1783942556"
    }
}
