package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Serpent of the Endless Sea
 * {4}{U}
 * Creature — Serpent
 * * / *
 * Serpent of the Endless Sea's power and toughness are each equal to the number of Islands you control.
 * This creature can't attack unless defending player controls an Island.
 */
val SerpentOfTheEndlessSea = card("Serpent of the Endless Sea") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    dynamicStats(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Island")).count()
    )
    oracleText = "Serpent of the Endless Sea's power and toughness are each equal to the number of Islands you control.\n" +
        "This creature can't attack unless defending player controls an Island."

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f525d734-7e19-4c1e-a5c2-097b718df7c4.jpg"
    }
}
