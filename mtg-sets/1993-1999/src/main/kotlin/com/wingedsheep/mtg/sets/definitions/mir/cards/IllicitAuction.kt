package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val IllicitAuction = card("Illicit Auction") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player may bid life for control of target creature. You start the bidding with a bid of 0. " +
        "In turn order, each player may top the high bid. The bidding ends if the high bid stands. The " +
        "high bidder loses life equal to the high bid and gains control of the creature. (This effect " +
        "lasts indefinitely.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.OpenLifeBid(
            onWin = Effects.GainControl(creature),
            participant = Player.Each,
            openingBid = 0,
            anyWinner = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c3f633f-538c-4581-b3cc-9285ed6bc4fe.jpg?1783947076"
        ruling("2004-10-04", "This is a life loss and not a life payment so you can bid more life than you have.")
    }
}
