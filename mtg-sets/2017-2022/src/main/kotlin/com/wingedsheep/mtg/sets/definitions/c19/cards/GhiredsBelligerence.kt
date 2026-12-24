package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhiredsBelligerence = card("Ghired's Belligerence") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Ghired's Belligerence deals X damage divided as you choose among any number of target creatures. " +
        "Whenever a creature dealt damage this way dies this turn, populate. (Create a token that's a copy " +
        "of a creature token you control.)"

    spell {
        val struck = targets(
            filter = TargetFilter.Creature,
            unlimited = true,
            minCount = 0,
            dynamicMaxCount = DynamicAmounts.xValue(),
        )
        effect = Effects.Pipeline {
            val damaged = runStoringCollection {
                Effects.DividedDamage(dynamicTotal = DynamicAmounts.xValue(), among = struck, storeDamagedAs = it)
            }
            run(Effects.ForEachInCollection(damaged, Effects.CreateDelayedTrigger(
                trigger = Triggers.self.dies(),
                watchedTarget = EffectTarget.IterationEntity,
                fireOnce = true,
                effect = Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.token()),
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Izzy"
        flavorText = "\"Harmony is no longer an option.\"\n—Ghired, Conclave exile"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8348ef6-f2ae-4277-ae04-7849c508f0e4.jpg?1783932805"
        ruling("2019-08-23", "The delayed triggered ability will trigger if a creature dealt damage by Ghired's Belligerence dies for any reason this turn, not just due to lethal damage.")
        ruling("2019-08-23", "You choose how the damage will be divided as you cast Ghired's Belligerence. Each target creature must be assigned at least 1 damage.")
        ruling("2019-08-23", "If a target creature becomes an illegal target in response to Ghired's Belligerence, the damage that would have been dealt to that creature is lost. It can't be dealt instead to another legal target.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
    }
}
