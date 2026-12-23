package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VisceridDrone = card("Viscerid Drone") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Homarid Drone"
    power = 1
    toughness = 2
    oracleText = "{T}, Sacrifice a creature and a Swamp: Destroy target nonartifact creature. It can't be " +
        "regenerated.\n" +
        "{T}, Sacrifice a creature and a snow Swamp: Destroy target creature. It can't be regenerated."

    val swamp = GameObjectFilter.Land.withSubtype("Swamp")
    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature), Costs.Sacrifice(swamp))
        val creature = target(TargetFilter.Creature.nonartifact())
        effect = Effects.Destroy(creature, noRegenerate = true)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature), Costs.Sacrifice(swamp.snow()))
        val creature = target(TargetFilter.Creature)
        effect = Effects.Destroy(creature, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Heather Hudson"
        flavorText = "Not all of Terisiare's flooding was natural . . . ."
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2ccd245f-e374-4bb8-8ac9-743b27ecf817.jpg?1783947190"
    }
}
