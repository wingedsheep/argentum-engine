package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SamitePilgrim = card("Samite Pilgrim") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Domain — {T}: Prevent the next X damage that would be dealt to target creature this turn, where X " +
        "is the number of basic land types among lands you control."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(DynamicAmounts.domain(), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "D. J. Cleland-Hura"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c12529e4-f4b1-45be-8252-28783badbec5.jpg?1783945627"
        ruling("2021-06-18", "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type.")
        ruling("2021-06-18", "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities.")
    }
}
