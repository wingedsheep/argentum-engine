package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CopiedAbilities
import com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ExperimentKraj = card("Experiment Kraj") {
    manaCost = "{2}{G}{G}{U}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Ooze Mutant"
    power = 4
    toughness = 6
    oracleText = "Experiment Kraj has all activated abilities of each other creature with a +1/+1 counter on it.\n" +
        "{T}: Put a +1/+1 counter on target creature."

    staticAbility {
        ability = GainActivatedAbilitiesOfPermanents(
            grantedTo = GroupFilter.source(),
            sourceFilter = GameObjectFilter.Creature.notSourceItself().withCounter(CounterType.PLUS_ONE_PLUS_ONE),
            abilities = CopiedAbilities.ALL
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Mark Tedin"
        flavorText = "\"Of course it will grow beyond control—it was designed to choose its own evolution.\"\n—Momir Vig"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb7f42a1-0996-4799-ad3a-9525c8e31343.jpg?1783943401"
        ruling("2006-05-01", "Unlike with cards like Quicksilver Elemental, the costs of the activated abilities Experiment Kraj gains must be paid with the correct colors of mana.")
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
    }
}
