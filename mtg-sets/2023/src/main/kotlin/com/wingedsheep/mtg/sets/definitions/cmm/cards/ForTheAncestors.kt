package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val ForTheAncestors = card("For the Ancestors") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose a creature type. Look at the top six cards of your library. You may reveal any number of " +
        "cards of the chosen type from among them and put the revealed cards into your hand. Put the rest " +
        "on the bottom of your library in a random order.\n" +
        "Flashback {3}{G} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.Pipeline {
            val type = noteCreatureType()
            val top = gather(CardSource.TopOfLibrary(6))
            val chosen = chooseAnyNumber(
                top, filter = GameObjectFilter.Any.withSubtypeFromVariable(type.key),
                prompt = "Choose cards of the chosen type to reveal and put into your hand",
                showAllCards = true
            )
            toHand(chosen, revealed = true)
            toLibraryBottom(exclude(top, chosen), order = CardOrder.Random)
        }
    }

    keywordAbility(KeywordAbility.flashback("{3}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "740"
        artist = "Hristo D. Chukov"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0da1b0a5-b6ca-41f8-be1c-05a56383c9a9.jpg?1783915479"
        ruling("2023-07-28", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2023-07-28", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2023-07-28", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2023-07-28", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2023-07-28", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2023-07-28", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
    }
}
