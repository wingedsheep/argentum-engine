package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Sailmonger = card("Sailmonger") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Monger"
    power = 3
    toughness = 3
    oracleText = "{2}: Target creature gains flying until end of turn. Any player may activate this ability."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Michael Sutfin"
        flavorText = "Clients who cheat the sailmonger make an impact on the rest."
        imageUri = "https://cards.scryfall.io/normal/front/1/4/142479d8-8956-44a2-8c54-9dd6dc1774c0.jpg?1783945962"
    }
}
