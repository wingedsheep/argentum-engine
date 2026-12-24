package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCastKeyword

val ReturnThePast = card("Return the Past") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "During your turn, each instant and sorcery card in your graveyard has flashback. Its flashback " +
        "cost is equal to its mana cost."

    staticAbility {
        ability = GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, GameObjectFilter.InstantOrSorcery, duringYourTurnOnly = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Irina Nordsol"
        flavorText = "\"You're back! You're in my head. All my memories... are back.\"\n—The Twelfth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74de4341-d10a-47c6-8a60-9dfa491f1d02.jpg?1783914649"
        ruling("2023-10-13", "If a card with no mana cost gains flashback, it has no flashback cost. It can't be cast this way.")
        ruling("2023-10-13", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2023-10-13", "If a split card gains flashback, you pay only the cost of the half you're casting.")
        ruling("2023-10-13", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2023-10-13", "If a card has multiple instances of flashback, you may choose any of its flashback costs to pay.")
        ruling("2023-10-13", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2023-10-13", "If you cast a spell with flashback, you can't pay any alternative costs such as overload costs. You can pay additional costs such as kicker costs. If the spell has any mandatory additional costs, you must pay those to cast the spell with flashback.")
        ruling("2023-10-13", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2023-10-13", "If a card is put into your graveyard during your turn, you can cast it with flashback if it's legal to do so before any other player can take any actions.")
        ruling("2023-10-13", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2023-10-13", "If you cast an instant or sorcery with {X} in its mana cost this way, you still choose the value of X as part of casting the spell and pay that cost.")
    }
}
