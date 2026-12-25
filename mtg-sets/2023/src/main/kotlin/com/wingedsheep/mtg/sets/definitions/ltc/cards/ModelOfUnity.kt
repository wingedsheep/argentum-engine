package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.IterationSpace

val ModelOfUnity = card("Model of Unity") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever players finish voting, you and each opponent who voted for a choice you voted for may " +
        "scry 2.\n" +
        "{T}: Add one mana of any color."

    triggeredAbility {
        trigger = Triggers.votingFinished()
        effect = Effects.May(Effects.Scry(2)) then
            Effects.ForEachPlayer(CollectionSlot(IterationSpace.VOTED_TOGETHER).asPlayers, Effects.May(Effects.Scry(2)))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Yuriy Chemezov"
        flavorText = "\"Rivendell is a perfect house, whether you like food or sleep or storytelling or singing, or a pleasant mixture of them all.\"\n—Bilbo"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d804d47-1f7b-47bd-9eac-aa539eda9af7.jpg?1783916009"
        ruling("2023-06-16", "If multiple players are instructed to scry at once, those players each look at the top cards of their library at the same time, then they choose in turn order whether to put those cards on the top or bottom of their library and in what order.")
    }
}
