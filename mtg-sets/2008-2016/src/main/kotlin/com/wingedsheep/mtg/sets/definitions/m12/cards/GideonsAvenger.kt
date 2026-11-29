package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gideon's Avenger
 * {1}{W}{W}
 * Creature — Human Soldier
 * 2 / 2
 *
 * Whenever a creature an opponent controls becomes tapped, put a +1/+1 counter on this creature.
 */
val GideonsAvenger = card("Gideon's Avenger") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Whenever a creature an opponent controls becomes tapped, put a +1/+1 counter on this creature."
    power = 2
    toughness = 2

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).becomesTapped()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        description = "Whenever a creature an opponent controls becomes tapped, put a +1/+1 counter on this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Randy Gallegos"
        flavorText = "\"The good don't sit and wait for the evil to act. They prepare to defend. They prepare to punish.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb0a0d33-8862-433b-a078-82472e5f9af0.jpg"
    }
}
