package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CaptainAmericasMotorcycle = card("Captain America's Motorcycle") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Vehicle"
    power = 3
    toughness = 1
    oracleText = "Flash\n" +
        "When this Vehicle enters, target creature or Vehicle gets +2/+0 until end of turn.\n" +
        "Crew 1 (Tap any number of creatures you control with total power 1 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature or GameObjectFilter.Any.withSubtype("Vehicle")))
        effect = Effects.ModifyStats(2, 0, t)
    }

    keywordAbility(KeywordAbility.crew(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "681"
        artist = "Maxim Ruabtsev"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efc25013-9477-4eb7-8b16-87e5685876ca.jpg?1783903052"
    }
}
