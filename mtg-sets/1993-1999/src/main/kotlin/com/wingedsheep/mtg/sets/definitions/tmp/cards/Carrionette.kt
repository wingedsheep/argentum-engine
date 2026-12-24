package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Carrionette = card("Carrionette") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton"
    power = 1
    toughness = 1
    oracleText = "{2}{B}{B}: Exile this card and target creature unless that creature's controller pays {2}. " +
        "Activate only if this card is in your graveyard."

    activatedAbility {
        cost = Costs.Mana("{2}{B}{B}")
        val t = target(TargetFilter.Creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            player = EffectTarget.TargetController,
            suffer = Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD) then Effects.Exile(t)
        )
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/884e19fb-67a4-42d8-b163-720a99cb8506.jpg?1783946645"
        ruling("2004-10-04", "Since it is exiled as part of the effect and not part of the cost, you can activate its ability more than once.")
        ruling("2004-10-04", "A creature with Protection from Creatures can't be targeted by this card's ability.")
    }
}
