package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PlayersPlayWithHandsRevealed
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ZursWeirding = card("Zur's Weirding") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Players play with their hands revealed.\n" +
        "If a player would draw a card, they reveal it instead. Then any other player may pay 2 life. If a " +
        "player does, put that card into its owner's graveyard. Otherwise, that player draws a card."

    staticAbility {
        ability = PlayersPlayWithHandsRevealed
    }

    replacementEffect(
        ReplaceDrawWith(
            appliesTo = EventPattern.DrawEvent(player = Player.Each),
            replacementEffect = Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1), revealed = true)
                ifNotEmpty(top) {
                    run(Effects.AnyPlayerMayPay(
                        cost = Costs.pay.PayLife(2),
                        prompt = "Pay 2 life to put the revealed card into its owner's graveyard instead of letting that player draw it?",
                        eligiblePlayers = Player.EachOtherPlayer,
                        consequence = Effects.Pipeline { toGraveyard(top) },
                        otherwise = Effects.DrawCards(1)
                    ))
                } orElse { run(Effects.DrawCards(1)) }
            }
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1f8531f-19ca-48a2-baf2-c5dc6f18d79c.jpg?1783947506"
        ruling("2006-04-01", "When using Dredge with this, you have two choices. You can immediately replace the draw with Dredge, or you can apply Zur’s Weirding’s replacement. If the latter, you first resolve Zur’s Weirding’s ability, then if you’re going to draw the card, decide whether or not to replace that draw with Dredge.")
        ruling("2004-10-04", "If someone pays the cost, then the card was never drawn or discarded. It just gets put into the graveyard directly from the library.")
        ruling("2004-10-04", "This is a continuous replacement effect that modifies a draw.")
        ruling("2004-10-04", "If a spell or ability causes more than one card to be drawn, draw the cards one at a time and deal with this replacement before drawing the next card.")
    }
}
