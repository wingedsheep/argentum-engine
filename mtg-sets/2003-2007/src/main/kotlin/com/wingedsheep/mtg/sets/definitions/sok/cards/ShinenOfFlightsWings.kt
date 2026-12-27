package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShinenOfFlightsWings = card("Shinen of Flight's Wings") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Channel — {U}, Discard this card: Target creature gains flying until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.DiscardSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67cdad5d-5979-4bbd-90a4-00173d23707b.jpg?1783944159"
    }
}
