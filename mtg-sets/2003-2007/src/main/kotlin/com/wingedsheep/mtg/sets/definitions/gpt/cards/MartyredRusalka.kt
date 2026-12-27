package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MartyredRusalka = card("Martyred Rusalka") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{W}, Sacrifice a creature: Target creature can't attack this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val creature = target(TargetFilter.Creature)
        effect = Effects.CantAttack(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Rakdos cultists hanged her for sport in the township square. Her ghost now stands vigil at what has become known as the Tree of Weeping."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81d7ad75-1fa9-4683-b0d0-737368de3796.jpg"
    }
}
