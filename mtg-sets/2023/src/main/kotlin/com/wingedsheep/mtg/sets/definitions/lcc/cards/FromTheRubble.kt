package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FromTheRubble = card("From the Rubble") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a creature type.\n" +
        "At the beginning of your end step, return target creature card of the chosen type from your " +
        "graveyard to the battlefield with a finality counter on it. (If a creature with a finality " +
        "counter on it would die, exile it instead.)"

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter(GameObjectFilter.Creature.withChosenSubtype().ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.FINALITY)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Ryan Valle"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84c55b5e-fdc2-4796-8c50-62715b8b15a3.jpg?1783913922"
        ruling("2023-11-10", "Finality counters don't stop permanents from going to zones other than the graveyard from the battlefield. For example, if a permanent with a finality counter on it would be put into its owner's hand from the battlefield, it does so normally.")
        ruling("2023-11-10", "Finality counters aren't keyword counters, and a finality counter doesn't give any abilities to the permanent it's on. If that permanent loses its abilities and then would go to a graveyard, it will still be exiled instead.")
        ruling("2023-11-10", "Finality counters work on any permanent, not only creatures. If a permanent with a finality counter on it would be put into a graveyard from the battlefield, exile it instead.")
        ruling("2023-11-10", "Multiple finality counters on a single permanent are redundant.")
    }
}
