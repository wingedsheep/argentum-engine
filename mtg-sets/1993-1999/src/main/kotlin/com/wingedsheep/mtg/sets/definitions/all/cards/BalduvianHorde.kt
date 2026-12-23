package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val BalduvianHorde = card("Balduvian Horde") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 5
    toughness = 5
    oracleText = "When this creature enters, sacrifice it unless you discard a card at random."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(cost = Costs.pay.Discard(random = true), suffer = SacrificeSelfEffect)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Brian Snõddy"
        flavorText = "\"Peace will come only when we have taken Varchild's head.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e167a6c-05f8-4d90-9f6b-eb0f1046d54a.jpg?1783947180"
        ruling("2004-10-04", "You choose whether to discard or not on resolution. If not, then you sacrifice this card. You can choose to not discard even if you no longer control this card on resolution.")
    }
}
