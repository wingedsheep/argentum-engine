package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity

/**
 * Arrogant Wurm — Torment #120
 * {3}{G}{G} · Creature — Wurm · 4/4
 *
 * Trample
 * Madness {2}{G}
 */
val ArrogantWurm = card("Arrogant Wurm") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "Madness {2}{G} (If you discard this card, discard it into exile. When you do, cast it " +
        "for its madness cost or put it into your graveyard.)"

    keywords(Keyword.TRAMPLE)

    madness("{2}{G}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11b849c7-c91d-4c67-a357-f7d17f9b187a.jpg?1783945144"
    }
}
