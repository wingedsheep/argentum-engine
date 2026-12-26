package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SaberAnts = card("Saber Ants") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature is dealt damage, you may create that many 1/1 green Insect creature tokens."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.May(Effects.CreateToken(
            count = DynamicAmounts.triggerDamageAmount(), power = 1, toughness = 1,
            colors = setOf(Color.GREEN), creatureTypes = setOf("Insect")
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "267"
        artist = "Greg Staples"
        flavorText = "They stay on the battlefield only long enough to consume the losers."
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9269f52-1002-475d-a0f3-d652630591ca.jpg?1783945920"
    }
}
