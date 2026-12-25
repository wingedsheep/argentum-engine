package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Rebuild = card("Rebuild") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return all artifacts to their owners' hands.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    spell {
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.Artifact))
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4dc1613c-a149-4f04-9950-41637d35d675.jpg?1783946245"
        ruling("2019-06-14", "Artifact cards not on the battlefield won't be returned by Rebuild.")
    }
}
