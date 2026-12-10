package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Memory Plunder — Shadowmoor #169
 * {U/B}{U/B}{U/B}{U/B} · Instant
 *
 * You may cast target instant or sorcery card from an opponent's graveyard without paying its
 * mana cost.
 *
 * Wrexial, the Risen Deep's shape without the exile rider: the targeted card is offered during
 * resolution through [Effects.May] around [Effects.CastFromCollectionWithoutPayingCost]. A cast
 * spell goes to its owner's graveyard as normal afterwards.
 */
val MemoryPlunder = card("Memory Plunder") {
    manaCost = "{U/B}{U/B}{U/B}{U/B}"
    typeLine = "Instant"
    oracleText = "You may cast target instant or sorcery card from an opponent's graveyard without " +
        "paying its mana cost."

    spell {
        target(TargetFilter(GameObjectFilter.InstantOrSorcery.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val spell = gather(CardSource.ChosenTargets)
            run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(from = spell)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "169"
        artist = "Dan Murayama Scott"
        flavorText = "\"Vengeance is the echo of the victim's own crime.\"\n—Grensch, merrow cutthroat"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9ca6808a-1816-4ac7-bbb2-c7a5a47428d6.jpg?1783942731"
        ruling("2008-05-01", "If you want to cast the card, you cast it as part of the resolution of Memory Plunder. Timing restrictions based on the card's type are ignored if it's a sorcery. Other casting restrictions are not (such as \"Cast [this card] only during combat\").")
        ruling("2008-05-01", "If you are unable to cast the card (there are no legal targets for the spell, for example), nothing happens when Memory Plunder resolves, and the card remains in its owner's graveyard.")
        ruling("2008-05-01", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. On the other hand, if the card has additional costs (such as conspire), you may pay those.")
    }
}
