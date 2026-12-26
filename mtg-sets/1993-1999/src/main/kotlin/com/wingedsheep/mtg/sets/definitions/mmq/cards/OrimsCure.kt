package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val OrimsCure = card("Orim's Cure") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If you control a Plains, you may tap an untapped creature you control rather than pay this " +
        "spell's mana cost.\n" +
        "Prevent the next 4 damage that would be dealt to any target this turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(Costs.additional.TapPermanents()),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.PLAINS))
    )

    spell {
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/754ae359-363b-456a-bbca-52fbfbaa86b8.jpg?1783945978"
    }
}
