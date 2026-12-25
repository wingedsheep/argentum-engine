package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JyotiMoagAncient = card("Jyoti, Moag Ancient") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Elemental"
    power = 2
    toughness = 4
    oracleText = "When Jyoti enters, create a 1/1 green Forest Dryad land creature token for each time you've cast " +
        "your commander from the command zone this game. (They're affected by summoning sickness.)\n" +
        "At the beginning of each combat, land creatures you control get +X/+X until end of turn, where X " +
        "is Jyoti's power."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = DynamicAmounts.commanderCastCount(),
            power = 1, toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Forest", "Dryad"),
            landToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/1/0/107be8ee-ee22-4d37-94f1-2a5b438fbe05.jpg?1783911122"
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val bonus = storeNumber(DynamicAmounts.sourcePower())
            run(Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.youControl() and GameObjectFilter.Land),
                Effects.ModifyStats(bonus.amount, bonus.amount, EffectTarget.IterationEntity)
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Brent Hollowell"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d2cb8d1-6aaa-487f-bf5a-89d657c0f37e.jpg?1783911437"
        ruling("2024-06-07", "If your commander was countered, that time you cast it still counts.")
        ruling("2024-06-07", "The value of X in Jyoti's last ability is calculated only once, as Jyoti's ability resolves.")
        ruling("2024-06-07", "If you have multiple commanders, Jyoti's first ability will create a 1/1 green Forest Dryad land creature token for each time you've cast either of them. For example, if you've cast one commander once and one twice, you'll create three Forest Dryads.")
    }
}
