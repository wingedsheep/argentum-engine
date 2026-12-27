package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDraw
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.CardSource

val PossessedPortal = card("Possessed Portal") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If a player would draw a card, that player skips that draw instead.\n" +
        "At the beginning of each end step, each player sacrifices a permanent of their choice unless they " +
        "discard a card."

    replacementEffect(PreventDraw(appliesTo = EventPattern.DrawEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val (discards, declined) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val choice = chooseUpTo(
                    1, gather(Zone.HAND), prompt = "Discard a card or sacrifice a permanent",
                    selectedLabel = "Discard"
                )
                listOf(choice, storePlayer(onlyIf = Conditions.Not(Conditions.CollectionContainsMatch(choice))))
            }
            val sacrifices = collectFrom(declined.asPlayers) {
                val eligible = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Permanent, forSacrifice = true))
                chooseExactly(1, eligible, prompt = "Choose a permanent to sacrifice", useTargetingUI = true)
            }
            // Every choice is made before anything is discarded or sacrificed.
            discard(discards)
            sacrifice(sacrifices)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/616836e6-caf4-4398-a772-9c67f84c73c5.jpg?1783944376"
    }
}
