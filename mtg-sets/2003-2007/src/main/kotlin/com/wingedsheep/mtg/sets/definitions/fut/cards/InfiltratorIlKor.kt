package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Infiltrator il-Kor
 * {4}{U}
 * Creature — Kor Rogue
 * 3/1
 *
 * Shadow (This creature can block or be blocked by only creatures with shadow.)
 * Suspend 2—{1}{U} (Rather than cast this card from your hand, you may pay {1}{U} and exile it with two time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)
 */
val InfiltratorIlKor = card("Infiltrator il-Kor") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kor Rogue"
    power = 3
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Suspend 2—{1}{U} (Rather than cast this card from your hand, you may pay {1}{U} and exile it with two time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)"

    keywords(Keyword.SHADOW)

    keywordAbility(KeywordAbility.suspend("{1}{U}", 2))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Jon Foster"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fa2e4b5-aec8-43e0-9ef3-d9cbe1072f18.jpg"
    }
}
