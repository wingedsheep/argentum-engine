package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val SceptreOfEternalGlory = card("Sceptre of Eternal Glory") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{T}: Add three mana of any one color. Activate only if you control three or more lands with the " +
        "same name."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(3)
        manaAbility = true
        timing = TimingRule.ManaAbility
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).largestSameNameGroup(), ComparisonOperator.GTE, 3)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166★"
        artist = "Michał Miłkowski"
        flavorText = "It burns with the very fire that doomed Szarekh's species, and channels it to devastate his foes."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b04abe51-babe-4c93-a42a-424337de3984.jpg?1783920812"
    }
}
