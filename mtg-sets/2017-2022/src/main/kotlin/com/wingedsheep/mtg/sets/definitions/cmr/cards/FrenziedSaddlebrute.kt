package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackAsThoughHasty
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val FrenziedSaddlebrute = card("Frenzied Saddlebrute") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Warrior"
    power = 5
    toughness = 4
    oracleText = "Haste\n" +
        "All creatures can attack your opponents and planeswalkers your opponents control as though those " +
        "creatures had haste."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = CanAttackAsThoughHasty(GroupFilter.AllCreatures, defendingPlayers = Player.EachOpponent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "180"
        artist = "Wisnu Tan"
        flavorText = "The drumbeats of the horde echo in every heart."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d518fffb-542f-4752-be05-d0dbcf4dd6c2.jpg?1783928815"
        ruling("2020-11-10", "Frenzied Saddlebrute doesn't cause any creatures to gain haste. It just allows all creatures (including those you don't control) to attack as though they had haste if they're attacking your opponents or their planeswalkers.")
    }
}
