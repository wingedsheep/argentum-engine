package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val EmbraceTheUnknown = card("Embrace the Unknown") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile the top two cards of your library. Until the end of your next turn, you may play those cards.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        effect = Patterns.Exile.impulse(2, MayPlayExpiry.UntilEndOfNextTurn)
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Quintin Gleim"
        flavorText = "\"Everyone's gotta die somehow. I'll be damned if I meet my end cowering in some cellar.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5aea4066-4f67-4a3d-b65d-04f74e1aaa76.jpg?1783911965"
        ruling("2024-04-12", "If the active player casts a spell that has retrace, that player may cast that card again after it resolves, before another player can remove the card from the graveyard. The active player has priority after the spell resolves, so they can immediately cast a new spell. Since casting a card with retrace from the graveyard moves that card onto the stack, no one else would have the chance to affect it while it’s still in the graveyard.")
        ruling("2024-04-12", "You pay all costs and follow all normal timing rules for cards played from exile this way. For example, if an exiled card is a land card, you may play it only during your main phase while the stack is empty.")
        ruling("2024-04-12", "Casting a card by using its retrace ability works just like casting any other spell, with two exceptions: You’re casting it from your graveyard rather than your hand, and you must discard a land card in addition to any other costs.")
        ruling("2024-04-12", "When a retrace spell you cast from your graveyard resolves, fails to resolve, or is countered, it’s put back into your graveyard. You may use the retrace ability to cast it again.")
        ruling("2024-04-12", "A retrace card cast from your graveyard follows the normal timing rules for its card type.")
    }
}
