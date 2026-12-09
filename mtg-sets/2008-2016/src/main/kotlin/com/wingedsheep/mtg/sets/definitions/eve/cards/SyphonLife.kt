package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

/**
 * Syphon Life
 * {1}{B}{B}
 * Sorcery
 * Target player loses 2 life and you gain 2 life.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 */
val SyphonLife = card("Syphon Life") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player loses 2 life and you gain 2 life.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        val t = target(Targets.Player)
        effect = Effects.LoseLife(2, t) then Effects.GainLife(2)
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Dan Seagrave"
        flavorText = "Leeches never tire of feeding."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/225cd8bf-fd0e-4cab-903b-10c6d0dd4741.jpg?1783942685"
        ruling(
            "2008-08-01",
            "Casting a card by using its retrace ability works just like casting any other spell, with two " +
                "exceptions: You're casting it from your graveyard rather than your hand, and you must discard " +
                "a land card in addition to any other costs."
        )
        ruling("2008-08-01", "A retrace card cast from your graveyard follows the normal timing rules for its card type.")
        ruling(
            "2008-08-01",
            "When a retrace card you cast from your graveyard resolves, fails to resolve, or is countered, it's " +
                "put back into your graveyard. You may use the retrace ability to cast it again."
        )
        ruling(
            "2008-08-01",
            "If the active player casts a spell that has retrace, that player may cast that card again after it " +
                "resolves, before another player can remove the card from the graveyard. The active player has " +
                "priority after the spell resolves, so they can immediately cast a new spell. Since casting a card " +
                "with retrace from the graveyard moves that card onto the stack, no one else would have the chance " +
                "to affect it while it's still in the graveyard."
        )
    }
}
