package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BurningTreeBloodscale = card("Burning-Tree Bloodscale") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Lizard Berserker"
    power = 2
    toughness = 2
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1 counter on it.)\n" +
        "{2}{R}: Target creature can't block this creature this turn.\n" +
        "{2}{G}: Target creature blocks this creature this turn if able."

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.CantBlock(target = creature, attacker = EffectTarget.Self)
        description = "{2}{R}: Target creature can't block this creature this turn."
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.ForceBlock(creature)
        description = "{2}{G}: Target creature blocks this creature this turn if able."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6492648-8115-41ff-a184-08efebae28b1.jpg"
        ruling("2006-02-01", "If both abilities are used on the same creature, it can't block Burning-Tree Bloodscale.")
    }
}
