package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val BloodClock = card("Blood Clock") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of each player's upkeep, that player returns a permanent they control to its owner's hand unless they pay 2 life."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.PayOrSuffer(
                cost = Costs.pay.PayLife(2),
                suffer = Effects.Pipeline {
                    val candidates = gather(GameObjectFilter.Permanent, player = Player.You)
                    val returned = chooseExactly(
                        1,
                        from = candidates,
                        prompt = "Return a permanent you control to its owner's hand",
                        useTargetingUI = true
                    )
                    toHand(returned)
                }
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Keith Garletts"
        flavorText = "In an age of war, time is measured not by sand but by blood."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28328b4d-99d1-4460-9bbe-a64c6c0b6cb2.jpg?1783944132"
        ruling("2005-06-01", "A player with less than 2 life can’t pay 2 life and must return a permanent.")
        ruling("2005-06-01", "The choice of which permanent to return or whether to pay life is made as the triggered ability resolves.")
        ruling("2005-06-01", "A player who controls no permanents doesn’t need to pay 2 life (although that player can choose to do so).")
    }
}
