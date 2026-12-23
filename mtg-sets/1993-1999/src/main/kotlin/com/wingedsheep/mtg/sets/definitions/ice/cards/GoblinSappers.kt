package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinSappers = card("Goblin Sappers") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "{R}{R}, {T}: Target creature you control can't be blocked this turn. Destroy it and this creature " +
        "at end of combat.\n" +
        "{R}{R}{R}{R}, {T}: Target creature you control can't be blocked this turn. Destroy it at end of " +
        "combat."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{R}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END_COMBAT,
                effect = Effects.Destroy(creature) then Effects.Destroy(EffectTarget.Self)
            )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{R}{R}{R}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END_COMBAT,
                effect = Effects.Destroy(creature)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "189"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de839540-a7b9-4f91-91df-3fd4f5c0bc4e.jpg?1783947490"
        ruling("2013-04-15", "If you activate the ability during the end of combat step, the creature will be destroyed at the beginning of the next end of combat step, even if that step occurs during a different turn.")
    }
}
