package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PathOfTheGhosthunter = card("Path of the Ghosthunter") {
    manaCost = "{X}{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Create X 1/1 white Spirit creature tokens with flying.\n" +
        "Will of the Planeswalkers — Starting with you, each player votes for planeswalk or chaos. If " +
        "planeswalk gets more votes, planeswalk. If chaos gets more votes or the vote is tied, chaos ensues."

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.xValue(),
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/4/7/476261b8-635c-4228-b5bf-ddc27157876e.jpg?1783916654"
        ) then
            // The vote happens even without a planar deck.
            Effects.Vote(listOf("Planeswalk", "Chaos"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a33b3de-a666-4ae0-9c82-c12d7887d7a1.jpg?1783917288"
    }
}
