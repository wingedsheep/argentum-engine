package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GoliathTruck = card("Goliath Truck") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 4
    toughness = 4
    oracleText = "Stowage — Whenever this Vehicle attacks, put two +1/+1 counters on another target attacking " +
        "creature.\n" +
        "Crew 2 (Tap any number of creatures you control with total power 2 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.AttackingCreature.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t)
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "Diego Gisbert"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/347a5d65-ef0f-4859-b433-807af500f52d.jpg?1783920819"
    }
}
