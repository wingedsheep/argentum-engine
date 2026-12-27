package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TuiAndLaMoonAndOcean = card("Tui and La, Moon and Ocean") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Fish Spirit"
    power = 3
    toughness = 3
    oracleText = "Whenever Tui and La become tapped, draw a card.\n" +
        "Whenever Tui and La become untapped, put a +1/+1 counter on them."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.self.becomesUntapped()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Douzen"
        flavorText = "\"Our strength comes from the spirit of the moon; our life comes from the spirit of the ocean. They work together to keep balance.\"\n—Princess Yue"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edf0d06a-4eef-40cb-951c-74d7e0ffae13.jpg?1783904828"
    }
}
