package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType

val TourachsCanticle = card("Tourach's Canticle") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a card from it. That player discards that card, then discards a card at random."

    spell {
        val x = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, x.asPlayer), revealed = true)
            val discard = chooseExactly(1, hand, prompt = "Choose a card for that opponent to discard")
            move(discard, CardDestination.ToZone(Zone.GRAVEYARD, x.asPlayer), moveType = MoveType.Discard)
            run(Patterns.Hand.discardRandom(1, x))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Bastien L. Deharme"
        flavorText = "The same hymns Tourach sang to praise the Ebon Praetor would later be adapted to glorify Tourach himself."
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d97fd7d-c29f-4db0-b909-2f6aa9c39d65.jpg?1783926854"
        ruling("2021-06-18", "If a player discards two cards with madness due to Tourach's Canticle, the madness triggered abilities may be put on the stack in either order.")
    }
}
