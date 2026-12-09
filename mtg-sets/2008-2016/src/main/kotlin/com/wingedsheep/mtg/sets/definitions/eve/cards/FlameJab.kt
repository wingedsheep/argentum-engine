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
 * Flame Jab
 * {R}
 * Sorcery
 * Flame Jab deals 1 damage to any target.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 *
 * - Retrace (CR 702.81a) is a self-zone cast permission from the graveyard whose additional cost is
 *   discarding a land card — jump-start's shape with a land filter on the discard and no exile
 *   rider, so a retraced Flame Jab returns to the graveyard and can be retraced again.
 */
val FlameJab = card("Flame Jab") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Flame Jab deals 1 damage to any target.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "rk post"
        flavorText = "\"Fire's out. Should be safe now.\"\n—Gnarltrunk"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06c2b6b2-485e-41e6-b106-4f6f402e0ec3.jpg?1783942683"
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
