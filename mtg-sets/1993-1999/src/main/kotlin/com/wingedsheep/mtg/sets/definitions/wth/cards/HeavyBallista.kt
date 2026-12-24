package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HeavyBallista = card("Heavy Ballista") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 3
    oracleText = "{T}: This creature deals 2 damage to target attacking or blocking creature."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(2, creature)
        description = "{T}: This creature deals 2 damage to target attacking or blocking creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Ron Spencer"
        flavorText = "\"Archers, ballistae—you can't even get near the island of Avenant.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdfe3eed-e415-4b28-8b4d-e50a19235683.jpg?1783946748"
    }
}
