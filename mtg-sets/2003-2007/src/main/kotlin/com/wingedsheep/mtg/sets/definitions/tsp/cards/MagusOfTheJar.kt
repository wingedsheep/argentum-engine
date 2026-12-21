package com.wingedsheep.mtg.sets.definitions.tsp.cards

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

/**
 * Magus of the Jar — Time Spiral #67
 * {3}{U}{U}
 * Creature — Human Wizard
 * 3/3
 * {T}, Sacrifice this creature: Each player exiles all cards from their hand face down and draws seven
 * cards. At the beginning of the next end step, each player discards their hand and returns to their hand
 * each card they exiled this way.
 *
 * The creature copy of Memory Jar, scripted the same way: one gathered collection holds every player's
 * exiled hand, and the delayed end-step trigger carries it so each card returns to its owner's hand
 * after that player discards. `Costs.Tap` on a creature is subject to summoning sickness.
 */
val MagusOfTheJar = card("Magus of the Jar") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "{T}, Sacrifice this creature: Each player exiles all cards from their hand face down and " +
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
        description = "{T}, Sacrifice this creature: Each player exiles all cards from their hand face down " +
            "and draws seven cards. At the beginning of the next end step, each player discards their hand " +
            "and returns to their hand each card they exiled this way."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31961041-a9e6-4d96-bd4a-5c5f88a79e74.jpg?1783943242"
    }
}
