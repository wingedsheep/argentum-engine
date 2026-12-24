package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PathOfTheEnigma = card("Path of the Enigma") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player draws four cards.\n" +
        "Will of the Planeswalkers — Starting with you, each player votes for planeswalk or chaos. If " +
        "planeswalk gets more votes, planeswalk. If chaos gets more votes or the vote is tied, chaos ensues."

    spell {
        val t = target(Targets.Player)
        effect = Effects.DrawCards(4, t) then
            // The vote happens even without a planar deck.
            Effects.Vote(listOf("Planeswalk", "Chaos"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Jeremy Wilson"
        flavorText = "\"We were caught unprepared once. I won't let it happen again.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0873cc1c-1285-4c39-936b-78fd8f93f3ad.jpg?1783917288"
    }
}
