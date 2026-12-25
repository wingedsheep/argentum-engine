package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KaimaTheFracturedCalm = card("Kaima, the Fractured Calm") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your end step, goad each creature your opponents control that's enchanted by " +
        "an Aura you control. Put a +1/+1 counter on Kaima for each creature goaded this way. (Until your " +
        "next turn, the goaded creatures attack each combat if able and attack a player other than you if " +
        "able.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val enchanted = GroupFilter(GameObjectFilter.Creature.opponentControls().enchantedByAura())
            val (goaded) = forEachInGroupCollecting(enchanted) {
                listOf(goad(EffectTarget.IterationEntity))
            }
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, goaded.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/467033f7-8d59-4b80-8c2e-c36f3ad93438.jpg?1783923999"
        ruling("2022-02-18", "The set of creatures that are goaded by this ability are locked in when it resolves. A creature becoming enchanted later or an Aura being removed from a creature later won't change whether it is goaded.")
    }
}
