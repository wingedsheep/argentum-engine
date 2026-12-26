package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Circular Logic — Torment #33
 * {2}{U} · Instant
 *
 * Counter target spell unless its controller pays {1} for each card in your graveyard.
 * Madness {U}
 *
 * "Your" is this spell's controller, not the player asked to pay. The cards are counted as it
 * resolves (CR 608.2h), while it is still on the stack, so it doesn't count itself. An empty
 * graveyard makes the cost {0}, which still has to be paid and may be declined (CR 118.5).
 */
val CircularLogic = card("Circular Logic") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {1} for each card in your graveyard.\n" +
        "Madness {U} (If you discard this card, discard it into exile. When you do, cast it for its madness " +
        "cost or put it into your graveyard.)"

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.cardsInYourGraveyard())
    }

    madness("{U}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd9198d6-201d-4175-8f70-eef92d7d5bb5.jpg?1783945164"

        ruling(
            "2022-12-08",
            "Casting a spell with madness ignores the timing rules based on the card's card type. For example, " +
                "you can cast a sorcery with madness if you discard it during an opponent's turn."
        )
        ruling(
            "2022-12-08",
            "Count the number of cards in your graveyard as Circular Logic resolves to determine how much the " +
                "controller of the target spell has to pay. Circular Logic is still on the stack at that time. It " +
                "doesn't count itself."
        )
        ruling(
            "2022-12-08",
            "A card with madness that's discarded counts as having been discarded even though it's put into exile " +
                "rather than a graveyard. If it was discarded to pay a cost, that cost is still paid. Abilities that " +
                "trigger when a card is discarded will still trigger."
        )
        ruling(
            "2022-12-08",
            "If you discard a card with madness to pay the cost of a spell or activated ability, that card's " +
                "madness triggered ability (and the spell that card becomes, if you choose to cast it) will resolve " +
                "before the spell or ability the discard paid for."
        )
        ruling(
            "2022-12-08",
            "If you discard a card with madness while a spell or ability is resolving, it moves immediately to " +
                "exile. Continue resolving that spell or ability, noting that the card you discarded is not in your " +
                "graveyard at this time. Its madness triggered ability will be placed onto the stack once that spell " +
                "or ability has completely resolved."
        )
    }
}
