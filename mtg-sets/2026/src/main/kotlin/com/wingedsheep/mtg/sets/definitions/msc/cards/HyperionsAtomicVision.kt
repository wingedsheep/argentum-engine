package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HyperionsAtomicVision = card("Hyperion's Atomic Vision") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, you may behold a Hero. (You may choose a Hero you " +
        "control or reveal a Hero card from your hand.)\n" +
        "Destroy target tapped creature. If a Hero was beheld, scry 2. (Look at the top two cards of your " +
        "library, then put any number of them on the bottom and the rest on top in any order.)"

    keywordAbility(KeywordAbility.optionalAdditionalCost(
        Costs.additional.Behold(filter = GameObjectFilter.Any.withSubtype("Hero"))
    ))

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.tapped()))
        effect = Effects.Destroy(t) then Effects.If(Conditions.AdditionalCostWasPaid, Effects.Scry(2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "600"
        artist = "Justine Cruz"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13940d64-16f6-473b-9b6c-80a187c3d4fa.jpg?1783903082"
    }
}
