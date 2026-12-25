package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val Manabond = card("Manabond") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, you may reveal your hand and put all land cards from it onto " +
        "the battlefield. If you do, discard your hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.May(Effects.Pipeline {
            val hand = gather(Zone.HAND)
            reveal(hand)
            val lands = gather(Zone.HAND, Player.You, GameObjectFilter.Land)
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Patterns.Hand.discardHand())
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Stephen Daniele"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/212ca7e7-5ba3-4da7-a2f0-16c721004bac.jpg?1783946505"
        ruling("2004-10-04", "The lands are put onto the battlefield during the resolution of the ability.")
        ruling("2004-10-04", "You discard all the cards still in your hand after you put the lands onto the battlefield.")
        ruling("2004-10-04", "Putting a land onto the battlefield does not count as playing a land.")
    }
}
