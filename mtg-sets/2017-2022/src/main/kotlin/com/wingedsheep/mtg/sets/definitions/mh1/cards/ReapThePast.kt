package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReapThePast = card("Reap the Past") {
    manaCost = "{X}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Sorcery"
    oracleText = "Return X cards at random from your graveyard to your hand. Exile Reap the Past."

    spell {
        effect = Effects.Pipeline {
            val cards = chooseRandom(DynamicAmounts.xValue(), gather(Zone.GRAVEYARD))
            toHand(cards)
        } then Effects.Exile(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "211"
        artist = "John Severin Brassell"
        flavorText = "The ground cracked and unleashed a thousand years of history at once."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0b7e59a-5302-4a73-816a-b759adff3ee6.jpg?1783933079"
        ruling("2019-06-14", "No player may take actions between the time the cards are chosen at random and the time they’re returned to your hand.")
        ruling("2019-06-14", "If X is greater than or equal to the number of cards in your graveyard, you simply return your entire graveyard to your hand.")
        ruling("2019-06-14", "All players get to see which cards you chose at random as they’re returned to your hand.")
        ruling("2019-06-14", "Reap the Past is still on the stack while you return cards to your hand, so it can’t return itself.")
    }
}
