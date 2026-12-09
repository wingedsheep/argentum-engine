package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grazing Kelpie
 * {3}{G/U}
 * Creature — Beast
 * 2/3
 * {G/U}, Sacrifice this creature: Put target card from a graveyard on the bottom of its owner's library.
 * Persist
 *
 * Sacrificing it is a death, so persist returns it once (with a -1/-1 counter) to be used again.
 */
val GrazingKelpie = card("Grazing Kelpie") {
    manaCost = "{3}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 3
    oracleText = "{G/U}, Sacrifice this creature: Put target card from a graveyard on the bottom of its owner's library.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.PERSIST)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G/U}"), Costs.SacrificeSelf)
        val cardInGraveyard = target(TargetFilter.CardInGraveyard)
        effect = Effects.Move(
            target = cardInGraveyard,
            destination = Zone.LIBRARY,
            placement = ZonePlacement.Bottom
        )
        description = "{G/U}, Sacrifice this creature: Put target card from a graveyard on the bottom of its owner's library."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "153"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68ccef2d-9a1f-4011-89e1-911bcc109b9d.jpg?1783942660"
    }
}
