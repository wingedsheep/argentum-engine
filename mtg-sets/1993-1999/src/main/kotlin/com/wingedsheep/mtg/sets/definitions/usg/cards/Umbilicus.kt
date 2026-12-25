package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val Umbilicus = card("Umbilicus") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of each player's upkeep, that player may pay 2 life. If they don't, they return " +
        "a permanent they control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.PayOrSuffer(
            cost = Costs.pay.PayLife(2),
            suffer = Effects.Pipeline {
                val permanents = gather(GameObjectFilter.Permanent, player = Player.You)
                val chosen = chooseExactly(
                    1, permanents, prompt = "Choose a permanent to return to its owner's hand"
                )
                move(chosen, CardDestination.ToZone(Zone.HAND), underOwnersControl = true)
            },
            consequenceDescription = "return a permanent you control to its owner's hand"
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "312"
        artist = "Dermot Power"
        flavorText = "It was the explorers' only tether to reality."
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29a6db88-a11d-49b4-8692-28b24d23f3c7.jpg?1783946301"
        ruling("2022-12-08", "The player makes all choices as the triggered ability resolves. They permanent they choose to return to its owner’s hand, if any, isn’t targeted by the ability.")
    }
}
