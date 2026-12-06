package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Guul Draz Vampire
 * {B}
 * Creature — Vampire Rogue
 * 1/1
 * As long as an opponent has 10 or less life, this creature gets +2/+1 and has intimidate.
 */
val GuulDrazVampire = card("Guul Draz Vampire") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Rogue"
    power = 1
    toughness = 1
    oracleText = "As long as an opponent has 10 or less life, this creature gets +2/+1 and has intimidate. " +
        "(It can't be blocked except by artifact creatures and/or creatures that share a color with it.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(2, 1, GroupFilter.source()),
            condition = Conditions.AnOpponentLifeAtMost(10),
        )
    }
    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.INTIMIDATE, GroupFilter.source()),
            condition = Conditions.AnOpponentLifeAtMost(10),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Steve Argyle"
        flavorText = "\"A creature's bloodscent is a beacon that cannot be disguised.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3c92575-1c97-48bf-801b-22f34040cf9a.jpg?1783942153"
        ruling(
            "2009-10-01",
            "Intimidate looks at the current colors of a creature that has it. Normally, if Guul Draz Vampire has " +
                "intimidate, it can't be blocked except by artifact creatures and/or black creatures. If it's turned " +
                "white, then it can't be blocked except by artifact creatures and/or white creatures.",
        )
    }
}
