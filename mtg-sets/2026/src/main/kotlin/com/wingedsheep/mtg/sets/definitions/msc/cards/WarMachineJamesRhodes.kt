package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WarMachineJamesRhodes = card("War Machine, James Rhodes") {
    manaCost = "{3}{W/U}"
    colorIdentity = "WU"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 3
    toughness = 2
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Whenever War Machine attacks, tap up to one target creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "572"
        artist = "Paolo Rivera"
        flavorText = "\"Stay down, there's a hundred more where that came from.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78bb5ed6-bb29-49a9-be0d-d9934f00dddd.jpg?1783903092"
    }
}
