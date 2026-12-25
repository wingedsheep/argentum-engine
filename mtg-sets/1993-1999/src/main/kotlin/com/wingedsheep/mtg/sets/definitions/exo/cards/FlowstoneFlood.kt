package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlowstoneFlood = card("Flowstone Flood") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Buyback—Pay 3 life, Discard a card at random. (You may pay 3 life and discard a card at random in " +
        "addition to any other costs as you cast this spell. If you do, put this card into your hand as it " +
        "resolves.)\n" +
        "Destroy target land."

    keywordAbility(KeywordAbility.buyback(Costs.additional.Composite(listOf(
        Costs.additional.PayLife(3),
        Costs.additional.DiscardCards(random = true)
    ))))

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bcda003-6fac-4879-87e6-ec0c115630ba.jpg?1783946512"
        ruling("2004-10-04", "You can’t pay the Buyback cost unless you have at least one card in your hand to discard.")
    }
}
