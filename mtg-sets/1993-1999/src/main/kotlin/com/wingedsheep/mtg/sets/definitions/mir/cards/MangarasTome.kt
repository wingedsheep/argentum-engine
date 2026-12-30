package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val MangarasTome = card("Mangara's Tome") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "When this artifact enters, search your library for five cards, exile them in a face-down pile, " +
        "and shuffle that pile. Then shuffle your library.\n" +
        "{2}: The next time you would draw a card this turn, instead put the top card of the exiled pile " +
        "into its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true)
            val found = chooseExactly(5, from = library, prompt = "Search your library for five cards to exile face down")
            move(
                found,
                CardDestination.ToZone(Zone.EXILE),
                order = CardOrder.Random,
                linkToSource = true,
                faceDown = FaceDownMode.HIDDEN, asPile = true
            )
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ReplaceNextDraw(Effects.Pipeline {
            val card = gather(CardSource.FromLinkedExile(count = 1))
            move(
                card,
                CardDestination.ToZone(Zone.HAND, Player.OwnerOf("it", card.asTarget)),
                unlinkFromSource = true
            )
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "309"
        artist = "John Bolton"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/557ebacf-4a8f-4548-a142-533b7adfdac3.jpg?1783947041"
        ruling("2004-10-04", "The ability is a replacement effect that replaces a draw.")
        ruling("2004-10-04", "If there are no cards left, you can still use the ability to turn a draw into a “do nothing”.")
    }
}
