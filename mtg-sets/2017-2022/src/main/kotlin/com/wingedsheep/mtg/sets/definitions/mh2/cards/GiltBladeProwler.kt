package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val GiltBladeProwler = card("Gilt-Blade Prowler") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 3
    oracleText = "{1}, {T}, Pay 1 life: Draw a card. Activate only if you've discarded a card this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.PayLife(1))
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouDiscardedACardThisTurn))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Evyn Fong"
        flavorText = "\"Let's just say my people are in the business of capital acquisition and intellectual property speculation.\"\n—Er-Miral"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32a8cf47-cfe4-4a11-a57d-bebeb2fae437.jpg?1783926861"
    }
}
