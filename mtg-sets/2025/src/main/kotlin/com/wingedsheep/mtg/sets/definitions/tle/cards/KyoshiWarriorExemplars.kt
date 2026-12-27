package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KyoshiWarriorExemplars = card("Kyoshi Warrior Exemplars") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior Ally"
    power = 4
    toughness = 3
    oracleText = "Whenever this creature attacks, if you control eight or more lands, creatures you control get " +
        "+2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.YouControlAtLeast(8, GameObjectFilter.Land)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.ModifyStats(2, 2, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Enishi"
        flavorText = "Like the Avatar that is their namesake, the Kyoshi Warriors fight with dedication, strategy, and ferocity."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/052c27d2-1aa4-44be-b0eb-39f413a7205d.jpg?1783904812"
    }
}
