package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Gorger Wurm
 * {3}{R}{G}
 * Creature — Wurm
 * 5/5
 * Devour 1
 */
val GorgerWurm = card("Gorger Wurm") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Creature — Wurm"
    power = 5
    toughness = 5
    oracleText = "Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that many +1/+1 counters on it.)"

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(EntersWithDevour(multiplier = 1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Paolo Parente"
        flavorText = "In war-torn Alara, sometimes a wurm's gullet is the safest place to be."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00e5a9be-bfb2-466b-b0fe-3b24694e9f84.jpg"
    }
}
