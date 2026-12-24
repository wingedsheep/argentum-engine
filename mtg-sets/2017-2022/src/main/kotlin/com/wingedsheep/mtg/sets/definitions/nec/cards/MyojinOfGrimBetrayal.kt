package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val MyojinOfGrimBetrayal = card("Myojin of Grim Betrayal") {
    manaCost = "{5}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit"
    power = 5
    toughness = 2
    oracleText = "Myojin of Grim Betrayal enters with an indestructible counter on it if you cast it from your hand.\n" +
        "Remove an indestructible counter from Myojin of Grim Betrayal: Put onto the battlefield under " +
        "your control all creature cards in all graveyards that were put there from anywhere this turn."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.INDESTRUCTIBLE,
            count = 1,
            selfOnly = true,
            condition = Conditions.YouCastIt(Zone.HAND)
        )
    )

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.INDESTRUCTIBLE)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(
                Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature.putIntoGraveyardThisTurn()
            ))
            move(cards, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fa18695-e10f-4dd5-b116-8a9891e58c20.jpg?1783923987"
    }
}
