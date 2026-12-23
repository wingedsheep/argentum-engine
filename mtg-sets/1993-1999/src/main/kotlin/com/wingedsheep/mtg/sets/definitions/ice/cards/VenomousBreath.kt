package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VenomousBreath = card("Venomous Breath") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose target creature. At this turn's next end of combat, destroy all creatures that blocked or " +
        "were blocked by it this turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            timing = DelayedTriggerTiming.THIS_TURN_ONLY,
            watchedTarget = creature,
            effect = Effects.DestroyAll(GameObjectFilter.Creature.blockedOrWasBlockedByThisTurn(EffectTarget.TriggeringEntity))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "273"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8eeb9e02-1d26-4959-a878-2ef8db2358bc.jpg?1783947470"
        ruling("2004-10-04", "It affects creatures that had blocked the target when this spell resolves, even if they are no longer blocking the creature.")
    }
}
