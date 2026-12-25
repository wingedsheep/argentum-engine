package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RiseOfTheEldrazi = card("Rise of the Eldrazi") {
    manaCost = "{9}{C}{C}{C}"
    colorIdentity = ""
    typeLine = "Sorcery"
    oracleText = "This spell can't be countered.\n" +
        "Destroy target permanent. Target player draws four cards. Take an extra turn after this one.\n" +
        "Exile Rise of the Eldrazi."

    cantBeCountered = true

    spell {
        selfExile()
        val permanent = target(TargetFilter.Permanent)
        val player = target(Targets.Player)
        effect = Effects.Destroy(permanent) then Effects.DrawCards(4, player) then Effects.TakeExtraTurn()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "716"
        artist = "Eli Minaya"
        flavorText = "And still the titans were not sated."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a4d851b-1fa9-4f5d-a8f6-6967b1ee5b50.jpg?1783915486"
    }
}
