package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val HornOfPlenty = card("Horn of Plenty") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a player casts a spell, they may pay {1}. If the player does, they draw a card at the " +
        "beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.Pipeline {
            val payer = storePlayer(Player.TriggeringPlayer)
            forEachPlayer(Player.TriggeringPlayer) {
                run(Effects.MayPay(
                    cost = Effects.PayMana("{1}"),
                    then = Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.DrawCards(1, payer.asTarget))
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "298"
        artist = "Brian Despain"
        flavorText = "\"This horn is an exact replica of the fabled Horn of Ramos, except mine is more lavish.\"\n—Mercadian magistrate"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5e04462-1d10-47df-b456-211dd0a87891.jpg?1783945912"
    }
}
