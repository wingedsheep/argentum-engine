package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaggotCarrier = card("Maggot Carrier") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, each player loses 1 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.Each, Effects.LoseLife(1, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Ron Spencer"
        flavorText = "\"The mere sight of our undead allies sickens me. What unholy bargain have you struck?\"\n—Grizzlegom, to Agnate"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab2c3dc4-bb49-4ec3-a6c8-4256d1939326.jpg?1783945621"
    }
}
