package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crimson Mage
 * {1}{R}
 * Creature — Human Shaman
 * 2 / 1
 *
 * {R}: Target creature you control gains haste until end of turn. (It can attack and {T} this turn.)
 */
val CrimsonMage = card("Crimson Mage") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Shaman"
    oracleText = "{R}: Target creature you control gains haste until end of turn. (It can attack and {T} this turn.)"
    power = 2
    toughness = 1

    activatedAbility {
        cost = Costs.Mana("{R}")
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.HASTE, creature)
        description = "{R}: Target creature you control gains haste until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Izzy"
        flavorText = "\"We wield the fires of rage. War is our blood and destruction our birthright.\"\n—Crimson creed"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f69ccfc-e2a9-40af-b8ab-85bffe62c0f4.jpg"
    }
}
