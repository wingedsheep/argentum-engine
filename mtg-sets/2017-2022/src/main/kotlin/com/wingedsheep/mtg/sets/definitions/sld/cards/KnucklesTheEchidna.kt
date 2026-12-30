package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KnucklesTheEchidna = card("Knuckles the Echidna") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Echidna Warrior"
    power = 2
    toughness = 4
    oracleText = "Double strike, trample, haste\n" +
        "Whenever one or more creatures you control deal combat damage to a player, create a Treasure token.\n" +
        "Treasure Hunter — At the beginning of your upkeep, if you control thirty or more artifacts, you win the game."

    keywords(Keyword.DOUBLE_STRIKE, Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToAPlayer()
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControlAtLeast(30, GameObjectFilter.Artifact)
        effect = Effects.WinGame()
        description = "Treasure Hunter — At the beginning of your upkeep, if you control thirty or more artifacts, you win the game."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2082"
        artist = "Tyler Walpole"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54b65cca-7844-4d3e-9d7f-ed1f49f94425.jpg?1783906092"
    }
}
