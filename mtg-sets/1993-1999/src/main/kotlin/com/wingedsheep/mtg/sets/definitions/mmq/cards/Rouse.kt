package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Rouse = card("Rouse") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "If you control a Swamp, you may pay 2 life rather than pay this spell's mana cost.\n" +
        "Target creature gets +2/+0 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.SWAMP)),
        additionalCosts = listOf(Costs.additional.PayLife(2))
    )

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 0, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "157"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad01a8e2-5dc5-49a3-ad1c-7d5bf006b774.jpg?1783945946"
    }
}
