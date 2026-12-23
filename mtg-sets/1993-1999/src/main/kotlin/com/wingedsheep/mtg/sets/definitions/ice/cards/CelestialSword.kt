package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CelestialSword = card("Celestial Sword") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Target creature you control gets +3/+3 until end of turn. Its controller sacrifices it " +
        "at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(3, 3, creature) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.SacrificeTarget(creature, sacrificedByItsController = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "314"
        artist = "Amy Weber"
        flavorText = "\"So great is its power, only the chosen can wield it and live.\"\n—Avram Garrisson, Leader of the Knights of Stromgald"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bc0e8d3-633b-4281-863f-c51c69eed0b6.jpg?1783947461"
    }
}
