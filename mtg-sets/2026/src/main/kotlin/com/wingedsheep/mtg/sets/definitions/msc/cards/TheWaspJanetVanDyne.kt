package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheWaspJanetVanDyne = card("The Wasp, Janet Van Dyne") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 1
    toughness = 1
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When The Wasp enters, she deals 4 damage to target tapped creature an opponent controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls().tapped()))
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "844"
        artist = "Jessica Fong"
        flavorText = "\"Careful, wasps are known to sting.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd009478-6df9-4ebc-b0a4-0c50da82ad11.jpg?1783902996"
    }
}
