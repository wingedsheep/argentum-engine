package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

val DecayingTimeLoop = card("Decaying Time Loop") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Discard all the cards in your hand, then draw that many cards.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        effect = Patterns.Hand.discardHand() then Effects.DrawCards(Patterns.Hand.discardedHand.count)
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Alexander Gering"
        flavorText = "\"We try, it doesn't work, we try again. We learn, we improve, we fail again, but better.\"\n—The Thirteenth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0cedaa9-f08a-4d7b-8314-1d0a09a657bd.jpg?1783914654"
        ruling("2023-10-13", "A retrace card cast from your graveyard follows the normal timing rules for its card type.")
        ruling("2023-10-13", "When a retrace spell you cast from your graveyard resolves, fails to resolve, or is countered, it's put back into your graveyard. You may use the retrace ability to cast it again.")
        ruling("2023-10-13", "Casting a card by using its retrace ability works just like casting any other spell, with two exceptions: You're casting it from your graveyard rather than your hand, and you must discard a land card in addition to any other costs.")
        ruling("2023-10-13", "If the active player casts a spell that has retrace, that player may cast that card again after it resolves, before another player can remove the card from the graveyard. The active player has priority after the spell resolves, so they can immediately cast a new spell. Since casting a card with retrace from the graveyard moves that card onto the stack, no one else would have the chance to affect it while it's still in the graveyard.")
    }
}
