package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val RejuvenationChamber = card("Rejuvenation Chamber") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Fading 2 (This artifact enters with two fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "{T}: You gain 2 life."

    keywordAbility(KeywordAbility.fading(2))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b97f86ce-4758-4ae3-af29-b08a4d771652.jpg?1783945807"
    }
}
