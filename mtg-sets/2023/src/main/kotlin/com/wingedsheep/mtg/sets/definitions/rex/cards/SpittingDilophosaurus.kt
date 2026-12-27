package com.wingedsheep.mtg.sets.definitions.rex.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpittingDilophosaurus = card("Spitting Dilophosaurus") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dinosaur"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature enters or attacks, put a -1/-1 counter on up to one target creature.\n" +
        "Creatures your opponents control with -1/-1 counters on them can't block."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t)
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter(GameObjectFilter.Creature.opponentControls().withCounter(CounterType.MINUS_ONE_MINUS_ONE)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Francisco Badilla"
        flavorText = "\"Nice boy . . . nice boy. Nice dinosaur!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4f0c479-5fd1-45c2-af3f-15b6e5811b0f.jpg?1783913640"
    }
}
