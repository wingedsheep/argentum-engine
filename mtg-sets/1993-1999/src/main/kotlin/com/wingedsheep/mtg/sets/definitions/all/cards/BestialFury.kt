package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BestialFury = card("Bestial Fury") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, draw a card at the beginning of the next turn's upkeep.\n" +
        "Whenever enchanted creature becomes blocked, it gets +4/+0 and gains trample until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.becomesBlocked()
        effect = Effects.ModifyStats(4, 0, EffectTarget.TriggeringEntity) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67a"
        artist = "Mike Raabe"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/626225b9-2cfd-4cf5-b11c-89e5a231b09e.jpg?1783947179"
    }
}
