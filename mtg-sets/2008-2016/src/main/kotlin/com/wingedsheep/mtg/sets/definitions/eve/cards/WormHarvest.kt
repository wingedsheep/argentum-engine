package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Worm Harvest
 * {2}{B/G}{B/G}{B/G}
 * Sorcery
 * Create a 1/1 black and green Worm creature token for each land card in your graveyard.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 *
 * The count is read on resolution, so a land discarded to retrace is already counted.
 */
val WormHarvest = card("Worm Harvest") {
    manaCost = "{2}{B/G}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "Create a 1/1 black and green Worm creature token for each land card in your graveyard.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land),
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLACK, Color.GREEN),
            creatureTypes = setOf("Worm"),
            imageUri = "https://cards.scryfall.io/normal/front/0/7/0788f7a4-793a-42f4-a7c9-05e4b4587897.jpg?1783942652",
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
        collectorNumber = "131"
        artist = "Chuck Lukacs"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78f48156-a7db-4d96-981e-a288cfaa67e7.jpg?1783942665"
        ruling(
            "2008-08-01",
            "If you cast Worm Harvest from your graveyard by using retrace, the land you discard as an additional " +
                "cost will be counted by Worm Harvest when it resolves."
        )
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
    }
}
