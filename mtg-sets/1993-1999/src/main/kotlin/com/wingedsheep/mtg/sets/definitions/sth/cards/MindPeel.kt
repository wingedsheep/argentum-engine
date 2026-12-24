package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val MindPeel = card("Mind Peel") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Buyback {2}{B}{B} (You may pay an additional {2}{B}{B} as you cast this spell. If you do, put " +
        "this card into your hand as it resolves.)\n" +
        "Target player discards a card."

    keywordAbility(KeywordAbility.buyback("{2}{B}{B}"))

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, target = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92bd531c-fdd1-4a22-816e-258b2975c1a3.jpg?1783946561"
    }
}
