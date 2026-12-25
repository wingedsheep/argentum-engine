package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Forbid = card("Forbid") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Buyback—Discard two cards. (You may discard two cards in addition to any other costs as you cast " +
        "this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Counter target spell."

    keywordAbility(KeywordAbility.buyback(Costs.additional.DiscardCards(2)))

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29df5ef7-d679-4543-bdb7-3984155c87e0.jpg?1783946524"
    }
}
