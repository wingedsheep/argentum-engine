package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Amok = card("Amok") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{1}, Discard a card at random: Put a +1/+1 counter on target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.DiscardAtRandom(1))
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Dermot Power"
        flavorText = "Crovax's rage was horrifying. Within moments only blood and shreds of flesh remained of the shapeshifter."
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c5bdb8c-2a2e-47cf-a502-2d62f9ada3fa.jpg?1783946559"
    }
}
