package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SavageSwipe = card("Savage Swipe") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target creature you control gets +2/+2 until end of turn if its power is 2. Then it fights target creature you don't control. (Each deals damage equal to its power to the other.)"

    spell {
        val yours = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.Creature.youDontControl())
        effect = Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.powerOf(yours), ComparisonOperator.EQ, 2),
            Effects.ModifyStats(2, 2, yours)
        ) then Effects.Fight(yours, theirs)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "178"
        artist = "David Gaillet"
        flavorText = "Nine generations of metalworking skill are no match for nine hundred pounds of rage."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eea7e77c-ede5-41bd-b766-9a76ce691607.jpg?1783933093"
        ruling("2019-06-14", "The target creature you control gets +2/+2 only if its power is exactly 2 as Savage Swipe resolves. It’ll still fight if it doesn’t get +2/+2.")
        ruling("2019-06-14", "You can’t cast Savage Swipe unless you choose both a creature you control and a creature you don’t control as targets.")
        ruling("2019-06-14", "If the creature you control is an illegal target as Savage Swipe tries to resolve, no creature gets +2/+2. If that creature is a legal target but the creature you don’t control isn’t, it still gets +2/+2 until end of turn if its power is 2.")
        ruling("2019-06-14", "If either target is an illegal target as Savage Swipe tries to resolve, neither creature will deal or be dealt damage.")
    }
}
