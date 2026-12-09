package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spitting Image
 * {4}{G/U}{G/U}
 * Sorcery
 * Create a token that's a copy of target creature.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 *
 * - The token copies the target's copiable values via `Effects.CreateTokenCopyOfTarget`
 *   (counters and non-copy effects are not copied).
 * - Retrace is the graveyard self-cast permission with a land-card discard as its additional cost,
 *   as on [FlameJab].
 */
val SpittingImage = card("Spitting Image") {
    manaCost = "{4}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Sorcery"
    oracleText = "Create a token that's a copy of target creature.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Jim Nelson"
        flavorText = "Spitting is the customary greeting between a creature and its magical impostor."
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3d60c0c-1bc8-4962-9205-4645db7fb26e.jpg?1783942658"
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
        ruling(
            "2008-08-01",
            "As the token is created, it checks the printed values of the creature it's copying — or, if that " +
                "creature is itself a token, the original characteristics of that token as stated by the effect " +
                "that put it onto the battlefield — as well as any copy effects that have been applied to it. It " +
                "won't copy counters on the creature, nor will it copy other effects that have changed the " +
                "creature's power, toughness, types, color, or so on."
        )
    }
}
