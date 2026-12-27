package com.wingedsheep.mtg.sets.definitions.oana.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val InspiringCommander = card("Inspiring Commander") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 4
    oracleText = "Whenever another creature you control with power 2 or less enters, you gain 1 life and draw a card."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.powerAtMost(2).youControl()).enters()
        effect = Effects.GainLife(1) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f88ad29-5398-468f-843d-06ec80a9ec9a.jpg?1783934412"
    }
}
