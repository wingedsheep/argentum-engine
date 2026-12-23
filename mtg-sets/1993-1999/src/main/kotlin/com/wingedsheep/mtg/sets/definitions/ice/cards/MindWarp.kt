package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val MindWarp = card("Mind Warp") {
    manaCost = "{X}{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Look at target player's hand and choose X cards from it. That player discards those cards."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.LookAtHand(player))
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val chosen = chooseExactly(
                DynamicAmounts.xValue(), hand,
                prompt = "Choose cards for that player to discard",
                alwaysPrompt = true, showAllCards = true
            )
            discard(chosen, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de150cd6-0bbc-47f7-a781-cd1aa10eabc6.jpg?1783947497"
        ruling("2004-10-04", "The target player decides what order to put the cards in the graveyard. You decide which cards, but they do the discarding.")
    }
}
