package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Great Sable Stag
 * {1}{G}{G}
 * Creature — Elk
 * 3/3
 * This spell can't be countered.
 * Protection from blue and from black (This creature can't be blocked, targeted, dealt damage, or enchanted by anything blue or black.)
 */
val GreatSableStag = card("Great Sable Stag") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elk"
    power = 3
    toughness = 3
    oracleText = "This spell can't be countered.\n" +
        "Protection from blue and from black (This creature can't be blocked, targeted, dealt damage, or enchanted by anything blue or black.)"

    cantBeCountered = true

    keywordAbility(KeywordAbility.protectionFrom(Color.BLUE))
    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "186"
        artist = "Matt Cavotta"
        flavorText = "Ineffable and incorruptible."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/451c8a79-1e8a-437d-836f-31155914c551.jpg"
    }
}
