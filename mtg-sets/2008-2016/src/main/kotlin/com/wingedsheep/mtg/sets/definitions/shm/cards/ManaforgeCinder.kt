package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/**
 * Manaforge Cinder
 * {B/R}
 * Creature — Elemental Shaman
 * 1/1
 * {1}: Add {B} or {R}. Activate no more than three times each turn.
 *
 * One ability with a two-colour choice, not one ability per colour: the "three times each turn"
 * limit counts activations of this single ability, whichever colour each one makes.
 */
val ManaforgeCinder = card("Manaforge Cinder") {
    manaCost = "{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Elemental Shaman"
    oracleText = "{1}: Add {B} or {R}. Activate no more than three times each turn."
    power = 1
    toughness = 1

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.AddManaOfChoice(colorSet = ManaColorSet.Specific(setOf(Color.BLACK, Color.RED)))
        manaAbility = true
        timing = TimingRule.ManaAbility
        restrictions = listOf(ActivationRestriction.MaxPerTurn(3))
        description = "{1}: Add {B} or {R}. Activate no more than three times each turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "191"
        artist = "Izzy"
        flavorText = "Cinder mystics set traps for sluaghs and other spirits of flame, seeking to extract the secrets of the fire their own hearts have lost."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/812f4eb6-06bb-4bc9-83da-0141f7ee4730.jpg?1783942725"
    }
}
