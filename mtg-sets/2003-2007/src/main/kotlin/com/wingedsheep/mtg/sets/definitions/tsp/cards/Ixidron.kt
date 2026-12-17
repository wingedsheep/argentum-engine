package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ixidron — Time Spiral #65
 * {3}{U}{U}
 * Creature — Illusion
 * * / *
 * As this creature enters, turn all other nontoken creatures face down. (They're 2/2 creatures.)
 * Ixidron's power and toughness are each equal to the number of face-down creatures on the
 * battlefield.
 *
 * The turn-down is an "as enters" replacement, so it happens before Ixidron is seen entering:
 * no "whenever another creature enters" ability sees the creatures face up. A creature turned
 * down that has morph (or disguise) can be turned back up for that cost; any other stays face
 * down until an effect turns it up.
 */
val Ixidron = card("Ixidron") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    oracleText = "As this creature enters, turn all other nontoken creatures face down. (They're 2/2 creatures.)\n" +
        "Ixidron's power and toughness are each equal to the number of face-down creatures on the battlefield."

    dynamicStats(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.faceDown()).count())

    replacementEffect(
        OnEnterRun(
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.nontoken()).other(),
                Effects.TurnFaceDown(EffectTarget.IterationEntity)
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2f5c613-80ad-487f-995a-6a869c137798.jpg?1783943244"
    }
}
