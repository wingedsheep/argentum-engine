package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Skywing Aven
 * {2}{U}
 * Creature — Bird Soldier
 * 2/1
 * Flying
 * Discard a card: Return this creature to its owner's hand.
 */
val SkywingAven = card("Skywing Aven") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Soldier"
    oracleText = "Flying\nDiscard a card: Return this creature to its owner's hand."
    power = 2
    toughness = 1
    keywords(Keyword.FLYING)
    activatedAbility {
        cost = Costs.DiscardCard
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Matt Cavotta"
        flavorText = "\"I am as the wind that bears me: harsh yet gentle, fleeting yet ever-present. Together we fly beyond imagination.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91a20b6b-43e6-4feb-9792-909332e1a846.jpg"
    }
}
