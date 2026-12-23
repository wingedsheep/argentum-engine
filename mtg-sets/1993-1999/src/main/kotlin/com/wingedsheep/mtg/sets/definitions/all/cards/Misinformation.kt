package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Misinformation = card("Misinformation") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put up to three target cards from an opponent's graveyard on top of their library in any order."

    spell {
        targets(
            TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD),
            count = 3, optional = true, sameOwner = true
        )
        effect = Effects.Pipeline {
            val cards = gather(CardSource.ChosenTargets)
            toLibraryTop(cards, player = Player.OwnerOf("target card", cards.asTarget), order = CardOrder.ControllerChooses)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Richard Kane Ferguson"
        flavorText = "\"When you cannot rely on your sources, trust your own senses. When you cannot trust those, you must follow your instincts.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f8638df-7915-4867-882a-95439486bd7b.jpg?1783947184"
        ruling("2008-10-01", "You target the cards, but not the opponent.")
        ruling("2008-10-01", "You don’t need to show the opponent what order you put the cards on top of their library.")
    }
}
