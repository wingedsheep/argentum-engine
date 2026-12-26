package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Demoralize = card("Demoralize") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "All creatures gain menace until end of turn. (They can't be blocked except by two or more " +
        "creatures.)\n" +
        "Threshold — If there are seven or more cards in your graveyard, creatures can't block this turn."

    spell {
        effect = Patterns.Group.grantKeywordToAll(Keyword.MENACE, GroupFilter.AllCreatures) then
            Effects.If(
                Conditions.CardsInGraveyardAtLeast(7),
                Effects.CantBlockGroup(GroupFilter.AllCreatures)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "184"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e2f16f9-4980-45e9-99bf-0e00e3008b1d.jpg?1783945233"
    }
}
