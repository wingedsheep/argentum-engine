package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SiegeBehemoth = card("Siege Behemoth") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 7
    toughness = 4
    oracleText = "Hexproof\n" +
        "As long as this creature is attacking, for each creature you control, you may have that creature " +
        "assign its combat damage as though it weren't blocked."

    keywords(Keyword.HEXPROOF)

    staticAbility {
        ability = ConditionalStaticAbility(
            condition = Conditions.SourceIsAttacking,
            ability = AssignCombatDamageAsUnblocked(filter = GroupFilter.AllCreaturesYouControl),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Jason A. Engle"
        flavorText = "\"Hold the line, hold the li—\"\n—General Srok, last words"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/918fb717-8ad3-4804-a62e-902baea58cfb.jpg?1783938864"
        ruling("2014-11-07", "You decide whether to assign a creature’s combat damage as though it weren’t blocked just before it assigns that damage. You may make a different choice for each creature you control—that is, you may have none, some, or all of those creatures assign combat damage as though they weren’t blocked.")
    }
}
