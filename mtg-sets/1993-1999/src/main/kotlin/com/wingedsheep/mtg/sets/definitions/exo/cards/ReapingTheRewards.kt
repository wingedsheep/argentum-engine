package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val ReapingTheRewards = card("Reaping the Rewards") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Buyback—Sacrifice a land. (You may sacrifice a land in addition to any other costs as you cast " +
        "this spell. If you do, put this card into your hand as it resolves.)\n" +
        "You gain 2 life."

    keywordAbility(KeywordAbility.buyback(Costs.additional.SacrificePermanent(GameObjectFilter.Land)))

    spell {
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/379b0495-8795-4b21-9d0a-dc4e10098de2.jpg?1783946529"
    }
}
