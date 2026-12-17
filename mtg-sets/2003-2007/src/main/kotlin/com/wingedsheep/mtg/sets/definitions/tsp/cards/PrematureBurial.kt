package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Premature Burial
 * {1}{B}
 * Sorcery
 * Destroy target nonblack creature that entered since your last turn ended.
 */
val PrematureBurial = card("Premature Burial") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target nonblack creature that entered since your last turn ended."
    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK).enteredSinceYourLastTurnEnded())
        effect = Effects.Destroy(t)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Clint Langley"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e96cea6a-fea6-4a6b-84b2-7b57237be96a.jpg?1783943229"
    }
}
