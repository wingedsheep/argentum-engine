package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShuttleCrew = card("Shuttle Crew") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Officer"
    power = 1
    toughness = 1
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When this creature enters, it deals 4 damage to target tapped creature an opponent controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.TappedCreature.opponentControls())
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Pierre Raveneau"
        flavorText = "Transporters aren't always reliable, especially when you're coming in hot."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5174a37-fbc7-4dbd-a5c2-e2f256ea7a6c.jpg?1785980986"
    }
}
