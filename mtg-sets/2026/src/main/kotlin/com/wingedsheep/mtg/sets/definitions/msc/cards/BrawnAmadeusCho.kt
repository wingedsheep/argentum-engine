package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BrawnAmadeusCho = card("Brawn, Amadeus Cho") {
    manaCost = "{1}{G/U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Gamma Scientist Hero"
    power = 1
    toughness = 1
    oracleText = "When Brawn enters, draw a card.\n" +
        "Power-up — {4}{G/U}: Put a +1/+1 counter on Brawn for each card in your hand. (Activate each " +
        "power-up ability only once. Reduce the cost by his mana cost if he entered this turn.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Mana("{4}{G/U}")
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.cardsInYourHand(), EffectTarget.Self)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "567"
        artist = "Wisnu Tan"
        flavorText = "\"I'm totally awesome!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/1/813ef553-28f2-46d5-b14b-76ebcbe061d4.jpg?1783903093"
    }
}
