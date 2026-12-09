package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Pyrrhic Revival
 * {3}{W/B}{W/B}{W/B}
 * Sorcery
 *
 * Each player returns each creature card from their graveyard to the battlefield with an
 * additional -1/-1 counter on it.
 *
 * Twilight's Call's mass reanimation with `addCounterType`: the -1/-1 counter is placed as part of
 * each card's entry (as it enters, not after), so a 1-toughness creature enters with 0 toughness,
 * still triggers its enters abilities, and is put into the graveyard by state-based actions.
 */
val PyrrhicRevival = card("Pyrrhic Revival") {
    manaCost = "{3}{W/B}{W/B}{W/B}"
    colorIdentity = "BW"
    typeLine = "Sorcery"
    oracleText = "Each player returns each creature card from their graveyard to the battlefield " +
        "with an additional -1/-1 counter on it."

    spell {
        effect = Effects.Pipeline {
            val graveyardCreatures = gather(
                CardSource.FromZone(
                    zone = Zone.GRAVEYARD,
                    player = Player.Each,
                    filter = GameObjectFilter.Creature
                )
            )
            move(
                graveyardCreatures,
                CardDestination.ToZone(Zone.BATTLEFIELD),
                underOwnersControl = true,
                addCounterType = CounterType.MINUS_ONE_MINUS_ONE
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Richard Kane Ferguson"
        flavorText = "They found themselves alive again, still bearing their mortal wounds."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fae92d23-2028-450c-9598-6932a71f8c32.jpg?1783942675"
        ruling(
            "2008-08-01",
            "Pyrrhic Revival can cause creatures to be put onto the battlefield that have 0 toughness due to " +
                "the -1/-1 counter from this effect. Those creatures are put right back into their owners' " +
                "graveyards as a state-based action. No spells or abilities that would remove counters or " +
                "otherwise affect those creatures can be cast or activated before that happens. Still, the " +
                "creatures did momentarily pop onto the battlefield, so any relevant triggered abilities " +
                "(including their own \"enters\" or leaves-the-battlefield abilities) will trigger. They'll " +
                "be put on the stack after state-based actions are checked."
        )
    }
}
