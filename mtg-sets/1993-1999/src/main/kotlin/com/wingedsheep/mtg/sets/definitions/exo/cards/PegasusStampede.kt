package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val PegasusStampede = card("Pegasus Stampede") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Buyback—Sacrifice a land. (You may sacrifice a land in addition to any other costs as you cast " +
        "this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Create a 1/1 white Pegasus creature token with flying."

    keywordAbility(KeywordAbility.buyback(Costs.additional.SacrificePermanent(GameObjectFilter.Land)))

    spell {
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Pegasus"), keywords = setOf(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b941576-8254-4d69-85ae-c748c7921ce5.jpg?1783946529"
    }
}
