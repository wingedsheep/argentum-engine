package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless

val HammerheadShark = card("Hammerhead Shark") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shark"
    power = 2
    toughness = 3
    oracleText = "This creature can't attack unless defending player controls an Island."

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Stephen Daniele"
        flavorText = "Cross the eyes of a hammerhead and you'll dot its teeth."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/854627ab-38bd-4894-94d8-9ef51a57579c.jpg?1783946569"
    }
}
