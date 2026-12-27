package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FirstSliversChosen = card("First Sliver's Chosen") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "Sliver creatures you control have exalted. (Whenever a creature you control attacks alone, it gets +1/+1 until end of turn for each instance of exalted among permanents you control.)"

    staticAbility {
        ability = GrantKeyword(Keyword.EXALTED, GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER).youControl()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Steven Belledin"
        flavorText = "The most tenacious members of the hive instinctually guard the First Sliver."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f5c4368-4f2e-4f5f-8944-8b0d49ab3e38.jpg?1783933163"
        ruling("2019-06-14", "Whenever a creature you control attacks alone, count the number of instances of exalted among permanents you control. After those abilities resolve, that’s how many times the creature will get +1/+1.")
        ruling("2019-06-14", "A creature attacks alone if it’s the only creature declared as an attacker during the declare attackers step (including creatures controlled by your teammates, if applicable). For example, exalted won’t trigger if you attack with multiple creatures and all but one of them are removed from combat.")
    }
}
