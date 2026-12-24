package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeroicSacrifice = card("Heroic Sacrifice") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose target creature you control. Until end of turn, all damage that would be dealt to you and " +
        "creatures you control is dealt to the chosen creature instead (if it's still on the battlefield). " +
        "When that creature dies this turn, put its counters on up to one target creature you control and " +
        "draw a card."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Controller),
            protectedFilter = GameObjectFilter.Creature.youControl(),
            redirectTo = t,
            scope = RedirectScope.CONTINUOUS
        ) then Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dies(),
            watchedTarget = t, fireOnce = true, expiry = DelayedTriggerExpiry.EndOfTurn
        ) {
            val recipient = target(TargetFilter.CreatureYouControl, optional = true)
            effect = Effects.If(
                Conditions.TargetMatchesFilter(GameObjectFilter.Creature, recipient),
                Effects.MoveAllLastKnownCounters(recipient)
            ) then Effects.DrawCards(1)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Lie Setiawan"
        flavorText = "\"We can win this, Cap! Don't try and stop me.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec7bd155-1dd6-4fc3-870f-e0905f8c6d42.jpg?1783903298"
    }
}
