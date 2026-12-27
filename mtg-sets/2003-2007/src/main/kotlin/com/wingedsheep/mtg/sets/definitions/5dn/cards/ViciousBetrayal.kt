package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ViciousBetrayal = card("Vicious Betrayal") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice any number of creatures.\n" +
        "Target creature gets +2/+2 until end of turn for each creature sacrificed this way."

    additionalCost(Costs.additional.SacrificePermanents(GameObjectFilter.Creature))

    spell {
        val creature = target(TargetFilter.Creature)
        val bonus = DynamicAmounts.permanentsSacrificedThisWay() * 2
        effect = Effects.ModifyStats(bonus, bonus, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Tomas Giorello"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75ca003f-dc03-4533-a245-fde836aab5eb.jpg?1783944397"
    }
}
