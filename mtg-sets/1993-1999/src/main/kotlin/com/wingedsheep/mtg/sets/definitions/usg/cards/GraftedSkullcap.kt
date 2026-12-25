package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GraftedSkullcap = card("Grafted Skullcap") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your draw step, draw an additional card.\n" +
        "At the beginning of your end step, discard your hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.DRAW)
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Patterns.Hand.discardHand()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "296"
        artist = "Brian Despain"
        flavorText = "\"Let go your mind. Mine is fitter.\"\n—Gix, Yawgmoth praetor"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b8424e6-4a92-4be3-b69e-49ac9a736f94.jpg?1783946305"
    }
}
