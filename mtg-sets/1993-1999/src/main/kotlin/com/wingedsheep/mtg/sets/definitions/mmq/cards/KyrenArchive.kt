package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.LookAudience

val KyrenArchive = card("Kyren Archive") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "At the beginning of your upkeep, you may exile the top card of your library face down.\n" +
        "{5}, Discard your hand, Sacrifice this artifact: Put all cards exiled with this artifact into " +
        "their owner's hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None)
            exile(top, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
        })
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.DiscardHand, Costs.SacrificeSelf)
        effect = Effects.ReturnLinkedExileToHand()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "302"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e65a06a-e7af-422a-9481-446731009935.jpg?1783945911"
    }
}
