package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BetrothedOfFire = card("Betrothed of Fire") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Sacrifice an untapped creature: Enchanted creature gets +2/+0 until end of turn.\n" +
        "Sacrifice enchanted creature: Creatures you control get +2/+0 until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature.untapped())
        effect = Effects.ModifyStats(2, 0, EffectTarget.EnchantedCreature)
        description = "Sacrifice an untapped creature: Enchanted creature gets +2/+0 until end of turn."
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature.attachedToBySource())
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.ModifyStats(2, 0, EffectTarget.IterationEntity)
        )
        description = "Sacrifice enchanted creature: Creatures you control get +2/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "Clint Langley"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e517aa4-d8ba-4a49-bf9f-172bf029fa52.jpg?1783946729"
        ruling("2008-04-01", "If you control Betrothed of Fire, but it’s attached to a creature you don’t control, no one can activate the last ability. The creature’s controller can’t activate it because that player doesn’t control the Aura. You can’t activate it because you can’t pay the cost — you can’t sacrifice a creature you don’t control.")
    }
}
