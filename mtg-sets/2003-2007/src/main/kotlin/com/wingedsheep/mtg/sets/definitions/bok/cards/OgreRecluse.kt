package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OgreRecluse = card("Ogre Recluse") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Warrior"
    power = 5
    toughness = 4
    oracleText = "Whenever a player casts a spell, tap this creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.Tap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "113"
        artist = "Jim Murray"
        flavorText = "\"Those ogres who did not embrace oni worship were cast out, cursed, and forced into hermitage, waiting for the day the oni would come for them.\"\n—*The History of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa425203-71fc-4d19-8014-871d16b11bfd.jpg?1783944187"
    }
}
