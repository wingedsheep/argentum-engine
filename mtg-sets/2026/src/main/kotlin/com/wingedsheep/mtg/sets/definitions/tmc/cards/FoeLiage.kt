package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FoeLiage = card("Foe-liage") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Mutant"
    power = 3
    toughness = 3
    oracleText = "Whenever a land enters during your turn, put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land).enters()
        triggerRestriction = Conditions.IsYourTurn
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Villarrte"
        flavorText = "\"Wilcox said a weed is but an unloved flower, but this is the kind of flower only his mother could love!\"\n—Donatello"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d54cd688-8950-4a84-a74f-5f31b344b6c9.jpg?1783904134"
    }
}
