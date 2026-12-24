package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShowstoppingSurprise = card("Showstopping Surprise") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose target creature you control. Turn it face up if it's face down. Then it deals damage equal " +
        "to its power to each other creature."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.Any.faceDown(), t), Effects.TurnFaceUp(t)) then
            Effects.DealDamage(DynamicAmounts.powerOf(t), EffectTarget.GroupRef(GroupFilter(GameObjectFilter.Creature.otherThan(t))), damageSource = t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "David Palumbo"
        flavorText = "\"I prefer gasps and screams to polite applause.\"\n—Judith"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1ffdad45-0111-4c6a-bfb0-25aeee7aea1d.jpg?1783913043"
        ruling("2024-02-02", "If the target creature is a face-down creature that can’t be turned face up for any reason, it will remain face down on the battlefield and still deal damage equal to its power (which is very likely to be 2) to each other creature.")
    }
}
