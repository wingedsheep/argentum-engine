package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinTinkerer = card("Goblin Tinkerer") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer"
    power = 1
    toughness = 2
    oracleText = "{R}, {T}: Destroy target artifact. That artifact deals damage equal to its mana value to this " +
        "creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.Pipeline {
            val mana = storeNumber(DynamicAmounts.manaValueOf(artifact))
            run(Effects.Destroy(artifact))
            run(Effects.DealDamage(mana.amount, EffectTarget.Self, damageSource = artifact))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "180"
        artist = "Hannibal King"
        flavorText = "\"Can they *do* that?\"\n—Imwita, Zhalfirin artificer, last words"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6529852-8b3e-4a70-a4a1-029e012231c6.jpg?1783947075"
    }
}
