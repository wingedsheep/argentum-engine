package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AegisOfTheMeek = card("Aegis of the Meek") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Target 1/1 creature gets +1/+2 until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.Creature.power(1).toughnessAtLeast(1).toughnessAtMost(1)))
        effect = Effects.ModifyStats(1, 2, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "307"
        artist = "Allen Williams"
        flavorText = "\"With this marvel, even the weak have a fighting chance!\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d272051-f442-4f6e-8c64-df28b398d2e8.jpg?1783947462"
    }
}
