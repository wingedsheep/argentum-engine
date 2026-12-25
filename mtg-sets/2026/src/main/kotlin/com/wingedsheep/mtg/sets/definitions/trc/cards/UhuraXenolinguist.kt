package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val UhuraXenolinguist = card("Uhura, Xenolinguist") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Officer"
    power = 3
    toughness = 4
    oracleText = "Whenever a non-Human creature enters, you may pay {1}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.notSubtype(Subtype.HUMAN)).enters()
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "182"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e89c267-84af-415c-b255-7ef16102ea35.jpg?1793187635"
    }
}
