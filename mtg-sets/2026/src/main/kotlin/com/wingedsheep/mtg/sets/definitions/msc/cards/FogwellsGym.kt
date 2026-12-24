package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FogwellsGym = card("Fogwell's Gym") {
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "{T}: Add {R}. This land deals 1 damage to you.\n" +
        "{2}{R}, {T}, Discard a card: Draw a card."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED) then Effects.DealDamage(1, EffectTarget.Controller)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "754"
        artist = "Pace Wilder"
        flavorText = "\"You trained here, Father. You trained and made me promise to stay away. I came here anyway. I became a fighter just like you. Endless hours. On the ropes. At the bag.\"\n—Matt Murdock"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e63523d5-0f2c-436a-b411-662eb11fd150.jpg?1783903029"
    }
}
