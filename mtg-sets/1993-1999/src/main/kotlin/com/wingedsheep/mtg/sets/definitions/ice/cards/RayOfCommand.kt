package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RayOfCommand = card("Ray of Command") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Untap target creature an opponent controls and gain control of it until end of turn. That " +
        "creature gains haste until end of turn. When you lose control of the creature, tap it."

    spell {
        val creature = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Untap(creature) then
            Effects.GainControl(creature, Duration.EndOfTurn) then
            Effects.GrantKeyword(Keyword.HASTE, creature) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.controlChanges(ControlChangeDirection.LOST),
                watchedTarget = creature,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.Never,
                effect = Effects.Tap(EffectTarget.TriggeringEntity)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Harold McNeill"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/638abe5f-2a8a-42ca-bcdf-a52a3df66946.jpg?1783947510"
        ruling("2008-10-01", "You tap the creature when you lose control of it for any reason — because Ray of Command’s effect ends, or because a spell or ability causes another player to gain control of it.")
        ruling("2004-10-04", "You may target an untapped creature with Ray of Command.")
        ruling("2004-10-04", "The creature returns to the opponent when the “until end of turn” effect wears off during the cleanup step. It taps during the Cleanup step (if it is not already tapped), so any abilities triggered off it tapping happen at that time.")
    }
}
