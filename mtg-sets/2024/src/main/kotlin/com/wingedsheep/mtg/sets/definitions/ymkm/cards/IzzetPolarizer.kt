package com.wingedsheep.mtg.sets.definitions.ymkm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val IzzetPolarizer = card("Izzet Polarizer") {
    manaCost = "{U}{R}"
    colorIdentity = "RU"
    typeLine = "Creature — Lizard Wizard"
    power = 2
    toughness = 1
    oracleText = "When this creature dies, conjure a card named Ionize or a card named Electrolyze into your hand. (Your choice is not revealed to other players.)"

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Ionize", Effects.Conjure("Ionize")),
            EffectChoice("Electrolyze", Effects.Conjure("Electrolyze"))
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Michele Giorgi"
        flavorText = "\"The experiment went off without a hitch—only one casualty!\"\n—Zibens, Izzet record-keeper"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/310ff920-31a7-4534-a356-18ff1495de88.jpg?1793873790"
    }
}
