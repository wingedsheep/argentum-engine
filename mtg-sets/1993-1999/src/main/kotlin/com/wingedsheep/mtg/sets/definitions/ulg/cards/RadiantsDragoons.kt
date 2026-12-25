package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val RadiantsDragoons = card("Radiant's Dragoons") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 5
    oracleText = "Echo {3}{W} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, you gain 5 life."

    echo(ManaCost.parse("{3}{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(5)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a0f39de-6ad2-410c-bc6c-75fd3c8d159b.jpg?1783946249"
    }
}
