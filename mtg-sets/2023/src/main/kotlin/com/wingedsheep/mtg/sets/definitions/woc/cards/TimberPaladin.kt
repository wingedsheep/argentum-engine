package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TimberPaladin = card("Timber Paladin") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Artifact Creature — Knight"
    power = 1
    toughness = 1
    oracleText = "As long as this creature is enchanted by exactly one Aura, it has base power and toughness 3/3.\n" +
        "As long as this creature is enchanted by exactly two Auras, it has base power and toughness 5/5 " +
        "and vigilance.\n" +
        "As long as this creature is enchanted by three or more Auras, it has base power and toughness " +
        "10/10, vigilance, and trample."

    val auras = DynamicAmounts.aurasAttachedToSelf()

    staticAbility {
        ability = SetBasePowerToughnessStatic(3, 3, GroupFilter.source())
        condition = Conditions.CompareAmounts(auras, ComparisonOperator.EQ, 1)
    }

    staticAbility {
        ability = SetBasePowerToughnessStatic(5, 5, GroupFilter.source())
        condition = Conditions.CompareAmounts(auras, ComparisonOperator.EQ, 2)
    }

    staticAbility {
        ability = SetBasePowerToughnessStatic(10, 10, GroupFilter.source())
        condition = Conditions.CompareAmounts(auras, ComparisonOperator.GTE, 3)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.source())
        condition = Conditions.CompareAmounts(auras, ComparisonOperator.GTE, 2)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.source())
        condition = Conditions.CompareAmounts(auras, ComparisonOperator.GTE, 3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1edfd4d2-c492-4bec-9bb0-c5b7cb01818f.jpg?1783914984"
        ruling("2023-09-01", "Timber Paladin's abilities each overwrite any previous effects that set creatures' power and/or toughness to specific numbers. Any power- or toughness-setting effects that start to apply after Timber Paladin enters the battlefield will overwrite these effects, regardless of when Timber Paladin became enchanted by one, two, or three or more Auras.")
    }
}
