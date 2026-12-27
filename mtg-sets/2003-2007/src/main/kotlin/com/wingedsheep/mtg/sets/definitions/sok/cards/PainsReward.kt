package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val PainsReward = card("Pain's Reward") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player may bid life. You start the bidding with a bid of any number. In turn order, each player may top the high bid. The bidding ends if the high bid stands. The high bidder loses life equal to the high bid and draws four cards."

    spell {
        effect = Effects.OpenLifeBid(
            onWin = Effects.DrawCards(4),
            participant = Player.Each,
            openingBid = null,
            anyWinner = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d16da68-85f6-4d54-9751-9cf046f5e99a.jpg?1783944152"
        ruling("2005-06-01", "Bidding continues until all players except the one with the current high bid have declined to top that bid.")
        ruling("2005-06-01", "A player may bid more life than they have.")
    }
}
