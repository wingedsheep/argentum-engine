package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TidalCourier = card("Tidal Courier") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 1
    toughness = 2
    oracleText = "When this creature enters, reveal the top four cards of your library. Put all Merfolk cards " +
        "revealed this way into your hand and the rest on the bottom of your library in any order.\n" +
        "{3}{U}: This creature gains flying until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.revealTopPutAllMatchingToHand(
            count = 4,
            filter = GameObjectFilter.Any.withSubtype(Subtype("Merfolk")),
            restOrder = CardOrder.ControllerChooses
        )
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80b7cd5d-e81a-4729-b5d3-45587756413a.jpg?1783945351"
    }
}
