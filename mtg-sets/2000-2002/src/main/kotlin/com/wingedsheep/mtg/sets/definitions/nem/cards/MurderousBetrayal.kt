package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val MurderousBetrayal = card("Murderous Betrayal") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{B}{B}, Pay half your life, rounded up: Destroy target nonblack creature. It can't be regenerated."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}{B}"), Costs.PayLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2))
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(t, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Randy Gallegos"
        flavorText = "In darkness, the assassin sneaked into the village and destroyed what Eladamri loved most: his daughter."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f13a3ed0-aa57-4082-b6b0-b1078c93c0b2.jpg?1783945826"
    }
}
