package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RescuePepperPotts = card("Rescue, Pepper Potts") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 2
    toughness = 1
    oracleText = "Flash\n" +
        "Flying\n" +
        "When Rescue enters, return up to one other target artifact or creature you control to its owner's " +
        "hand. If it was an artifact, put a +1/+1 counter on Rescue."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact.youControl()).other(), optional = true)
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Artifact, t),
            Effects.ReturnToHand(t) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            Effects.ReturnToHand(t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "755"
        artist = "Julia Vasilyeva"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/476f75a4-a4e0-4d09-9756-f1001ebabc84.jpg?1783903026"
    }
}
