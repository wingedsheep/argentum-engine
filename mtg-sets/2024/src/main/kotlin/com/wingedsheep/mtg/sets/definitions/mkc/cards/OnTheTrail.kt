package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OnTheTrail = card("On the Trail") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever you draw your second card each turn, you may put a land card from your hand onto the " +
        "battlefield tapped."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, entersTapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Erikas Perl"
        flavorText = "Where the victim's journey ends, the investigator's begins."
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5cf1f9f-2e35-49b1-af47-75fbe11f7b7e.jpg?1783913041"
    }
}
