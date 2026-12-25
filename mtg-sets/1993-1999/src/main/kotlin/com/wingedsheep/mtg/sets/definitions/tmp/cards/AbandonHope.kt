package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AbandonHope = card("Abandon Hope") {
    manaCost = "{X}{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Look at target opponent's hand and choose X cards from it. That player discards those cards."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.LookAtHand(t))
            val hand = gather(Zone.HAND, t.asPlayer)
            val chosen = chooseExactly(DynamicAmounts.xValue(), hand, alwaysPrompt = true)
            discard(chosen, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "107"
        artist = "Alan Pollack"
        flavorText = "As Gerrard's form vanished into the maw of trees, Hanna mouthed a silent plea, mourning a crushed dream."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/942cf220-472c-48f6-8f60-993939ea5ab8.jpg?1783946646"
    }
}
