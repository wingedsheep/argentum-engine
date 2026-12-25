package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val ZenithFestival = card("Zenith Festival") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile the top X cards of your library. You may play them until the end of your next turn.\n" +
        "Harmonize {X}{R}{R} (You may cast this card from your graveyard for its harmonize cost. You may " +
        "tap a creature you control to reduce that cost by an amount of generic mana equal to its power. " +
        "Then exile this spell.)"

    spell {
        effect = Patterns.Exile.impulse(DynamicAmounts.xValue(), MayPlayExpiry.UntilEndOfNextTurn)
    }

    keywordAbility(KeywordAbility.harmonize("{X}{R}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8cffd86b-1f4a-4e1c-a5a0-f467ecd8f63b.jpg?1783907169"
        ruling("2025-04-04", "You pay all costs and follow all timing rules for cards played this way. For example, if one of the exiled cards is a land card, you may play it only during your main phase while the stack is empty.")
        ruling("2025-04-04", "If a card with harmonize is put into your graveyard during your turn, you can cast it if it’s legal to do so before any other player can take any actions.")
        ruling("2025-04-04", "You can cast a spell using harmonize even if it was somehow put into your graveyard without having been cast.")
        ruling("2025-04-04", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a harmonize cost) you’re paying, add any cost increases, then apply any cost reductions (such as the cost reduction from tapping a creature). The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2025-04-04", "“Harmonize [cost]” means “You may cast this card from your graveyard by paying [cost] and tapping up to one untapped creature you control rather than paying the spell’s mana cost,” “If you cast this spell using its harmonize ability, its total cost is reduced by an amount of generic mana equal to the tapped creature’s power,” and “If the harmonize cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2025-04-04", "Tapping a creature won’t reduce colored mana components of harmonize costs.")
        ruling("2025-04-04", "You must still follow any timing restrictions and permissions, including those based on the card’s type. For instance, you can cast a sorcery using harmonize only when you could normally cast a sorcery.")
        ruling("2025-04-04", "A spell cast using harmonize will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
    }
}
