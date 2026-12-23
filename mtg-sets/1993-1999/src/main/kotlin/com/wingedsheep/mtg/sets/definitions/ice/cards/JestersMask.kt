package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

val JestersMask = card("Jester's Mask") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "{1}, {T}, Sacrifice this artifact: Target opponent puts the cards from their hand on top of their " +
        "library. Search that player's library for that many cards. That player puts those cards into " +
        "their hand, then shuffles."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, opponent.asPlayer)
            toLibraryTop(hand, opponent.asPlayer, order = CardOrder.OwnerChooses)
            val library = gather(CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer), search = true)
            val found = chooseExactly(hand.count, library, prompt = "Choose a new hand for the targeted opponent")
            toHand(found, opponent.asPlayer)
            run(Effects.ShuffleLibrary(opponent))
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "325"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daa1ba0c-cb89-4bb2-8a35-6a4a4eecccf7.jpg?1783947458"
    }
}
