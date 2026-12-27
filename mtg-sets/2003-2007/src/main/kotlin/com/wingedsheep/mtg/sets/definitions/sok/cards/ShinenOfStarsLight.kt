package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShinenOfStarsLight = card("Shinen of Stars' Light") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "Channel — {1}{W}, Discard this card: Target creature gains first strike until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.DiscardSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, t)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Jeremy Jarvis"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64cd3ee0-d893-4346-98b6-7d7896ad7663.jpg?1783944167"
    }
}
