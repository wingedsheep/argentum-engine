package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KnightOfTheMists = card("Knight of the Mists") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)\n" +
        "When this creature enters, you may pay {U}. If you don't, destroy target Knight and it can't be " +
        "regenerated."

    keywords(Keyword.FLANKING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val knight = target(TargetFilter.Permanent.withSubtype("Knight"))
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{U}"),
            suffer = Effects.Destroy(knight, noRegenerate = true),
            consequenceDescription = "destroy the targeted Knight without regeneration"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Harold McNeill"
        flavorText = "Fear the mists, for they are armed."
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37924cbc-fb9d-4906-9ad2-9b6d4ccfff0f.jpg?1783946999"
        ruling("2004-10-04", "If no other Knights are on the battlefield, pay the mana or destroy this card.")
        ruling("2004-10-04", "Can destroy an opponent’s knight.")
    }
}
