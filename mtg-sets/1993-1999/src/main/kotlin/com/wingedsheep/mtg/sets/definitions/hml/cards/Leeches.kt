package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity

val Leeches = card("Leeches") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Target player loses all poison counters. Leeches deals that much damage to that player."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val count = DynamicAmounts.playerCounterCount(CounterType.POISON, player.asPlayer)
            val before = storeNumber(count)
            run(Effects.RemoveAllCountersOfType(CounterType.POISON, player))
            run(Effects.DealDamage(before.amount - count, player))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Alan Rabinowitz"
        flavorText = "\"Where our potions and powders fail, perhaps nature will succeed.\"\n—Reyhan, Samite Alchemist"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90db206e-b254-476c-b2f3-1cd56bb5297d.jpg?1783947302"
    }
}
