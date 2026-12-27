package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CallForBlood = card("Call for Blood") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Arcane"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Target creature gets -X/-X until end of turn, where X is the sacrificed creature's power."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val creature = target(TargetFilter.Creature)
        val x = DynamicAmounts.nonNegative(DynamicAmounts.sacrificedPower())
        effect = Effects.ModifyStats(-x, -x, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be04ed26-8036-4505-83d3-b782e7e1fb45.jpg?1783944201"
        ruling("2005-02-01", "You may sacrifice the creature chosen as the target for Call for Blood (if you control it) when you pay the additional cost for the spell. If you do, Call for Blood doesn’t resolve.")
        ruling("2005-02-01", "Uses last known information for the sacrificed creature’s power.")
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
