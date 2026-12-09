package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

/**
 * Call the Skybreaker
 * {5}{U/R}{U/R}
 * Sorcery
 * Create a 5/5 blue and red Elemental creature token with flying.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 */
val CallTheSkybreaker = card("Call the Skybreaker") {
    manaCost = "{5}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Create a 5/5 blue and red Elemental creature token with flying.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLUE, Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/c/7/c702fc63-4a79-4c54-b22e-7e479b8354d2.jpg?1783942653",
        )
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Randy Gallegos"
        flavorText = "It hears and answers every orison across Shadowmoor."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/751db106-e9bc-4f16-97c6-f624eb1aa809.jpg?1783942672"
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
