package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BrokersConfluence = card("Brokers Confluence") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Instant"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Proliferate. (Choose any number of permanents and/or players, then give each another counter of " +
        "each kind already there.)\n" +
        "• Target creature phases out. (Treat it and anything attached to it as though they don't exist " +
        "until its controller's next turn.)\n" +
        "• Counter target activated or triggered ability."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Proliferate") {
                effect = Effects.Proliferate()
            }
            mode("Target creature phases out") {
                val t = target(TargetFilter.Creature)
                effect = Effects.PhaseOut(t)
            }
            mode("Counter target activated or triggered ability") {
                target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.CounterAbility()
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/657ff5fc-1a95-46f9-85f7-fc1ad757c8c4.jpg?1783923352"
        ruling("2022-04-29", "If you choose the first mode and also the second or third mode as you cast Brokers Confluence and all targets are illegal as it attempts to resolve, you won't get to proliferate.")
    }
}
