package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Chooser

val ExtractBrain = card("Extract Brain") {
    manaCost = "{X}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Target opponent chooses X cards from their hand. Look at those cards. You may cast a spell from " +
        "among them without paying its mana cost."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val chosen = chooseExactly(DynamicAmounts.xValue(), from = hand, chooser = Chooser.TargetPlayer)
            castOneForFree(chosen, showAllCards = true, prompt = "Cast a spell from among those cards")
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Nicholas Gregory"
        flavorText = "No thought is as succulent as a secret."
        imageUri = "https://cards.scryfall.io/normal/front/3/4/344e9383-5481-4abe-a59d-3a0145b7cca2.jpg?1783926240"
    }
}
