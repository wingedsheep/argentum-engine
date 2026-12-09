package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

/**
 * Cenn's Enlistment
 * {3}{W}
 * Sorcery
 * Create two 1/1 white Kithkin Soldier creature tokens.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 */
val CennsEnlistment = card("Cenn's Enlistment") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Create two 1/1 white Kithkin Soldier creature tokens.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Kithkin", "Soldier"),
            count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/a/d/ad29eb21-7ee3-4a67-9601-a62ea0cbe4c0.jpg?1783942839",
        )
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Matt Cavotta"
        flavorText = "\"The more the scarier.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab1c1375-9908-4fe8-960a-595b9b58cd10.jpg?1783942695"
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
