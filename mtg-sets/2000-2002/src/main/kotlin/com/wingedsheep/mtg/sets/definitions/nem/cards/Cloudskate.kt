package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Cloudskate = card("Cloudskate") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Fading 3 (This creature enters with three fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)"

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.fading(3))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7f97e50-3aeb-4c79-81b1-505a2f32d8ac.jpg?1783945837"
    }
}
