package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

val Erithizon = card("Erithizon") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, put a +1/+1 counter on target creature of defending player's choice."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature, chooser = TargetChooser.DefendingPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "244"
        artist = "Scott M. Fischer"
        flavorText = "Unlike scorpions, the erithizon isn't immune to its own weaponry."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec4ea4e2-2102-4b99-bea5-6fc4203f2b26.jpg?1783945927"
        ruling("2004-10-04", "Erithizon’s controller controls the triggered ability, but their opponent chooses the target.")
    }
}
