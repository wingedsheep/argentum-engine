package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val MemoryJar = card("Memory Jar") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Each player exiles all cards from their hand face down and " +
        "draws seven cards. At the beginning of the next end step, each player discards their hand and " +
        "returns to their hand each card they exiled this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val jarExiled = gather(CardSource.FromZone(Zone.HAND, Player.Each, GameObjectFilter.Any))
            exile(jarExiled, faceDown = FaceDownMode.HIDDEN)
            run(Effects.ForEachPlayer(Player.Each, Effects.DrawCards(7)))
            run(
                Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.Pipeline {
                        run(Effects.ForEachPlayer(Player.Each, Patterns.Hand.discardHand()))
                        toHand(jarExiled)
                    },
                    carryCollections = listOf(jarExiled.key),
                )
            )
        }
        description = "{T}, Sacrifice this artifact: Each player exiles all cards from their hand face down " +
            "and draws seven cards. At the beginning of the next end step, each player discards their hand " +
            "and returns to their hand each card they exiled this way."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a15d33d6-7213-4482-a1be-ac0a73644af6.jpg?1783946221"
        ruling("2004-10-04", "You can't look at the cards you exiled until they return to your hand.")
    }
}
