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
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RamosianRally = card("Ramosian Rally") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If you control a Plains, you may tap an untapped creature you control rather than pay this " +
        "spell's mana cost.\n" +
        "Creatures you control get +1/+1 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(Costs.additional.TapPermanents()),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.PLAINS))
    )

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.ModifyStats(1, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fc0ff04-43e7-4a0d-b7e2-8bab72cc6cc0.jpg?1783945976"
    }
}
